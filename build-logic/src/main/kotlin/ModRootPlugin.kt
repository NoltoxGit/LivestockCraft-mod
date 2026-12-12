import com.diffplug.gradle.spotless.SpotlessExtension
import com.diffplug.gradle.spotless.SpotlessExtensionImpl
import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import me.modmuss50.mpp.ModPublishExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Delete
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register

class ModRootPlugin : Plugin<Project> {
	override fun apply(project: Project) {
		with(project) {
			val stonecutter = extensions.getByType<StonecutterControllerExtension>()
			val properties = stonecutter.properties
			val modVersion = properties.getAs<String>("mod.version")
			val channelTag = properties.getAs<String>("mod.channel_tag")
			val changelogText = releaseChangelog()
			val githubToken = providers.environmentVariable("GITHUB_TOKEN")

			extensions.configure<ModPublishExtension>("publishMods") {
				dryRun = envTrue("PUB_DRY_RUN") || !envTrue("PUB_GITHUB_ENABLE")
				version = modVersion
				changelog.set(changelogText)
				type = releaseTypeFromChannelTag(channelTag)
				if (envTrue("PUB_GITHUB_ENABLE")) {
					github {
						accessToken = githubToken
						repository = providers.environmentVariable("GITHUB_REPOSITORY")
						commitish = providers.environmentVariable("GITHUB_SHA").orElse("main")
						tagName = providers.environmentVariable("GITHUB_REF_NAME")
						allowEmptyFiles = true
					}
				}
			}

			stonecutter.tasks {
				order("publishModrinth")
				order("publishCurseforge")
			}

			tasks.register("runActiveClient") {
				group = "stonecutter"
				description = "Run client of the active Stonecutter version"
				dependsOn(stonecutter.active!!.project + ":runClient")
			}
			tasks.register("runActiveServer") {
				group = "stonecutter"
				description = "Run server of the active Stonecutter version"
				dependsOn(stonecutter.active!!.project + ":runServer")
			}

			for (version in stonecutter.versions.map { it.version }.distinct()) tasks.register("publish$version") {
				group = "publishing"
				dependsOn(stonecutter.tasks.names("publishMods") { metadata.version == version })
			}

			configureSpotless()
		}
	}

	/**
	 * Formatting of the shared sources. Registered once, on the root project, so it checks the real
	 * files in src/ and never the per-loader copies Stonecutter generates.
	 *
	 * SpotlessPlugin is intentionally not applied: it unconditionally applies `base`, turning the
	 * Stonecutter branch root into a buildable project. The extension is registered directly with
	 * `isEnforceCheck = false` (each loader's `check` depends on `:spotlessCheck` instead, see
	 * ModQuality.kt), alongside a standalone `:clean` task that Spotless's tasks reference via
	 * `mustRunAfter("clean")` and that also cleans `build/libs` from `buildAndCollect`.
	 *
	 * Light rule set only, matching .editorconfig (tabs, LF, final newline): google-java-format
	 * uses spaces and a full formatter would also reflow Stonecutter's comment blocks.
	 */
	private fun Project.configureSpotless() {
		tasks.register<Delete>("clean") {
			group = "build"
			description = "Deletes the root build directory."
			delete(layout.buildDirectory)
		}
		// Spotless downloads its formatter steps (google-java-format for removeUnusedImports).
		repositories.mavenCentral()
		extensions.create(SpotlessExtension::class.java, "spotless", SpotlessExtensionImpl::class.java, this).apply {
			isEnforceCheck = false
			java {
				target("src/main/java/**/*.java", "src/test/java/**/*.java")
				removeUnusedImports()
				leadingSpacesToTabs(4)
				trimTrailingWhitespace()
				endWithNewline()
			}
		}
	}
}
