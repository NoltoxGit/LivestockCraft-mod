import org.gradle.api.Project

/**
 * Quality checks wired into `check` for each loader project.
 *
 * - Spotless runs once on the root project (see ModRootPlugin); `check` depends on it here.
 */
fun Project.configureQuality(ctx: Context) {
	tasks.named("check") { dependsOn(":spotlessCheck") }
}
