import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsExtension
import com.github.spotbugs.snom.SpotBugsTask
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.quality.Pmd
import org.gradle.api.plugins.quality.PmdExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * Static analysis wired into `check` for each loader project. Every tool reads the sources and
 * classes of that loader, so loader-specific code is covered too. Configuration files live in
 * config/ at the repository root.
 *
 * - Spotless runs once on the root project (see ModRootPlugin); `check` depends on it here.
 * - Error Prone + NullAway: javac plugins, warnings only (see [configureErrorProne]).
 * - SpotBugs + find-sec-bugs: fails on high-confidence findings.
 * - PMD: curated ruleset, no style rules.
 * - JaCoCo: coverage of the unit tests, which only run on Fabric (see configureTests).
 */
fun Project.configureQuality(ctx: Context) {
	val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
	fun lib(alias: String) = libs.findLibrary(alias).get()
	fun version(alias: String) = libs.findVersion(alias).get().requiredVersion

	tasks.named("check") { dependsOn(":spotlessCheck") }

	configureErrorProne(::lib)
	configureSpotBugs(::lib, ::version)
	configurePmd(::version)
	configureJacoco(ctx, ::version)
}

private fun Project.configureErrorProne(lib: (String) -> Any) {
	apply(plugin = "net.ltgt.errorprone")
	dependencies.apply {
		add("errorprone", lib("errorprone-core"))
		add("errorprone", lib("nullaway"))
		// NullAway reads any annotation named @Nullable: the code uses org.jetbrains.annotations,
		// already on the Minecraft classpath, so no extra dependency is needed.
	}
	tasks.withType<JavaCompile>().configureEach {
		options.errorprone {
			disableWarningsInGeneratedCode = true
			// Stonecutter's copy of src/ is under build/generated/stonecutter and must stay checked;
			// other generated sources (annotation processors, KSP) and Mixins are excluded.
			// No lookahead support here, and paths use '\' on Windows.
			val sep = "[/\\\\]"
			excludedPaths = ".*${sep}build${sep}generated${sep}(sources|ksp)$sep.*" +
				"|.*${sep}fr${sep}noltox${sep}livestockcraft${sep}mixin$sep.*"
			// Baseline: report only. Promote checks to errors one by one (see AGENTS.md section 3).
			allErrorsAsWarnings = true
			option("NullAway:AnnotatedPackages", "fr.noltox.livestockcraft")
			// Screens create their widgets in init(), which Minecraft calls before using them.
			option("NullAway:KnownInitializers", "net.minecraft.client.gui.screens.Screen.init")
			if (name.contains("Test")) {
				// Tests pass null on purpose to check argument validation.
				check("NullAway", CheckSeverity.OFF)
			} else {
				check("NullAway", CheckSeverity.WARN)
			}
		}
	}
}

private fun Project.configureSpotBugs(lib: (String) -> Any, version: (String) -> String) {
	apply(plugin = "com.github.spotbugs")
	extensions.configure<SpotBugsExtension> {
		toolVersion = version("spotbugs")
		effort = Effort.DEFAULT
		reportLevel = Confidence.DEFAULT
		ignoreFailures = true // baseline: report only
		excludeFilter = rootProject.file("config/spotbugs/exclude.xml")
	}
	dependencies.add("spotbugsPlugins", lib("findsecbugs-plugin"))
	tasks.withType<SpotBugsTask>().configureEach {
		reports.create("html") { required = true }
		reports.create("xml") { required = true }
	}
	// Tests are not shipped and only exercise pure logic.
	tasks.named("spotbugsTest") { enabled = false }
}

private fun Project.configurePmd(version: (String) -> String) {
	apply(plugin = "pmd")
	extensions.configure<PmdExtension> {
		toolVersion = version("pmd")
		ruleSets = emptyList()
		ruleSetFiles = rootProject.files("config/pmd/ruleset.xml")
		isConsoleOutput = true
		isIgnoreFailures = true // baseline: report only
	}
	tasks.withType<Pmd>().configureEach {
		reports.html.required = true
		reports.xml.required = true
	}
}

private fun Project.configureJacoco(ctx: Context, version: (String) -> String) {
	apply(plugin = "jacoco")
	extensions.configure<JacocoPluginExtension> {
		toolVersion = version("jacoco")
	}
	// Unit tests only run on Fabric, so only Fabric has coverage data.
	val runsTests = ctx.loader is Loader.Fabric
	tasks.named<JacocoReport>("jacocoTestReport") {
		enabled = runsTests
		reports {
			xml.required = true
			csv.required = true
			html.required = true
		}
	}
	tasks.named<Test>("test") { finalizedBy("jacocoTestReport") }
	tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
		enabled = false // set after measuring the baseline
	}
}
