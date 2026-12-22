plugins {
	id("mod-platform")
	id("net.neoforged.moddev")
}

platform {
	loader = "neoforge"
	dependencies {
		required("minecraft") {
			// Brackets make it a hard requirement: a bare version is only a recommendation.
			forgeLikeVersionRange = "[${prop("deps.minecraft")}]"
		}
		required("neoforge") {
			// deps.neoforge is the oldest supported build, so modpacks on older 21.1.x releases still load the mod.
			forgeLikeVersionRange.set("[${prop("deps.neoforge")},21.2)")
		}
		required("geckolib") {
			slug("geckolib")
			// GeckoLib 4.x only: 5.x targets newer Minecraft versions with a different API.
			forgeLikeVersionRange.set("[${prop("deps.geckolib")},5)")
		}
		optional("jade") {
			slug("jade")
			forgeLikeVersionRange.set("[15,)")
		}
	}
}

neoForge {
	version = prop("deps.neoforge")
	accessTransformers.from(rootProject.file("src/main/resources/aw/${stonecutter.current.version}.cfg"))
	validateAccessTransformers = true

	if (sc.properties.contains("deps.parchment")) parchment {
		val (mc, ver) = prop("deps.parchment").split(':')
		mappingsVersion = ver
		minecraftVersion = mc
	}

	runs {
		val devJvmArgs = propsList("mod", "dev_jvm_args") +
			propsList("mod", "dev_jvm_args_mixin_debug")
		register("client") {
			client()
			gameDirectory = file("run/")
			ideName = "NeoForge Client (${stonecutter.current.version})"
			programArgument("--username=Dev")
			jvmArguments.addAll(devJvmArgs)
		}
		register("server") {
			server()
			gameDirectory = file("run/")
			ideName = "NeoForge Server (${stonecutter.current.version})"
			jvmArguments.addAll(devJvmArgs)
		}
	}

	mods {
		register(prop("mod.id")) {
			sourceSet(sourceSets["main"])
		}
	}
	sourceSets["main"].resources.srcDir("${rootDir}/versions/datagen/${sc.current.version}/src/main/generated")
}

repositories {
	mavenCentral()
	strictMaven("https://api.modrinth.com/maven", "maven.modrinth") { name = "Modrinth" }
	strictMaven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/", "software.bernie.geckolib") { name = "GeckoLib" }
}

// Dev-only runtime mods, as in the NeoForge MDK: never part of the published dependencies.
val localRuntime: Configuration = configurations.create("localRuntime")
configurations.runtimeClasspath { extendsFrom(localRuntime) }

dependencies {
	// Jade shows the Milk Can contents when it is installed; it stays optional at runtime.
	compileOnly("maven.modrinth:jade:${prop("deps.jade")}")
	localRuntime("maven.modrinth:jade:${prop("deps.jade")}")
	// Advanced Loot Info describes our loot conditions when it is installed; its API needs Advanced Core Info.
	compileOnly("maven.modrinth:advanced-loot-info:${prop("deps.ali")}")
	compileOnly("maven.modrinth:advanced-core-info:${prop("deps.aci")}")
	implementation("software.bernie.geckolib:geckolib-neoforge-${prop("deps.minecraft")}:${prop("deps.geckolib")}")
	// implementation(libs.moulberry.mixinconstraints)
	// jarJar(libs.moulberry.mixinconstraints)
}

tasks.named("createMinecraftArtifacts") {
	dependsOn(tasks.named("stonecutterGenerate"))
}
