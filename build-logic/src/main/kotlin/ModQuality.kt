import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsExtension
import com.github.spotbugs.snom.SpotBugsTask
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone
import org.gradle.api.GradleException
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
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Static analysis wired into `check` for each loader project. Every tool reads the sources and
 * classes of that loader, so loader-specific code is covered too. Configuration files live in
 * config/ at the repository root.
 *
 * - Spotless runs once on the root project (see ModRootPlugin); `check` depends on it here.
 * - Error Prone: its ERROR-level checks fail the build; other checks and NullAway only warn.
 * - SpotBugs + find-sec-bugs: reports medium and high confidence, fails on high confidence only.
 * - PMD: curated ruleset (config/pmd/ruleset.xml), no style rules; fails on any violation.
 * - JaCoCo: coverage of the unit tests, which only run on Fabric (see configureTests), with a
 *   minimum for the domestication package.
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
			// Error Prone's ERROR-level checks are high-confidence bugs: they fail the build.
			// WARNING-level checks (and NullAway, below) are reported only; promote them one by one
			// with check("Name", CheckSeverity.ERROR) once the code is clean.
			allErrorsAsWarnings = false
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
		// Medium-confidence findings stay in the report; the check below fails on high confidence.
		ignoreFailures = true
		excludeFilter = rootProject.file("config/spotbugs/exclude.xml")
	}
	dependencies.add("spotbugsPlugins", lib("findsecbugs-plugin"))
	tasks.withType<SpotBugsTask>().configureEach {
		reports.create("html") { required = true }
		val xmlReport = reports.create("xml") { required = true }.outputLocation
		doLast("failOnHighConfidenceBugs") {
			val report = xmlReport.get().asFile
			val bugs = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report)
				.getElementsByTagName("BugInstance")
			val high = (0 until bugs.length).map { bugs.item(it) as Element }
				.filter { it.getAttribute("priority") == "1" }
				.map { bug ->
					val line = (bug.getElementsByTagName("SourceLine").item(0) as Element?)
						?.let { "${it.getAttribute("sourcepath")}:${it.getAttribute("start")}" } ?: "?"
					"${bug.getAttribute("type")} at $line"
				}
			if (high.isNotEmpty()) {
				throw GradleException(
					"SpotBugs found ${high.size} high-confidence issue(s), see ${report.parentFile}:\n" +
						high.joinToString("\n") { "  - $it" }
				)
			}
		}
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
		isIgnoreFailures = false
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
	// Baseline when added: 96.6 % of lines and 96.8 % of branches. Raise it as tests are added.
	tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
		enabled = runsTests
		violationRules {
			rule {
				element = "PACKAGE"
				includes = listOf("fr.noltox.livestockcraft.domestication", "fr.noltox.livestockcraft.domestication.*")
				limit {
					counter = "LINE"
					minimum = "0.90".toBigDecimal()
				}
				limit {
					counter = "BRANCH"
					minimum = "0.90".toBigDecimal()
				}
			}
		}
	}
	tasks.named("check") { dependsOn("jacocoTestCoverageVerification") }
}
