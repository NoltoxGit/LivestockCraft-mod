plugins {
	id("mod-platform")
	id("dev.kikugie.loom-back-compat")
}

platform {
	loader = "fabric"
	dependencies {
		required("minecraft") {
			fabricLikeVersionRange = prop("deps.minecraft")
		}
		required("fabric-api") {
			slug("fabric-api")
			fabricLikeVersionRange = ">=${prop("deps.fabric-api")}"
		}
		required("fabricloader") {
			fabricLikeVersionRange = ">=${prop("deps.fabric-loader")}"
		}
		required("geckolib") {
			slug("geckolib")
			// GeckoLib 4.x only: 5.x targets newer Minecraft versions with a different API.
			fabricLikeVersionRange = ">=${prop("deps.geckolib")} <5"
		}
		optional("modmenu") {}
		optional("jade") {
			slug("jade")
		}
	}
}

loom {
	accessWidenerPath = rootProject.file("src/main/resources/aw/${sc.current.version}.accesswidener")
	val devJvmArgs = propsList("mod", "dev_jvm_args") +
		propsList("mod", "dev_jvm_args_mixin_debug")
	runs.named("client") {
		client()
		generateRunConfig.set(true)
		runDirectory.set(layout.projectDirectory.dir("run"))
		programArguments.add("--username=Dev")
		jvmArguments.addAll(devJvmArgs)
		displayName.set("Fabric Client")
	}
	runs.named("server") {
		server()
		generateRunConfig.set(true)
		runDirectory.set(layout.projectDirectory.dir("run"))
		jvmArguments.addAll(devJvmArgs)
		displayName.set("Fabric Server")
	}
}

fabricApi {
	configureDataGeneration {
		outputDirectory = file("${rootDir}/versions/datagen/${sc.current.version}/src/main/generated")
		client = true
	}
}

repositories {
	mavenCentral()
	strictMaven("https://maven.terraformersmc.com/", "com.terraformersmc") { name = "TerraformersMC" }
	strictMaven("https://api.modrinth.com/maven", "maven.modrinth") { name = "Modrinth" }
	strictMaven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/", "software.bernie.geckolib") { name = "GeckoLib" }
}

configurations.configureEach {
	resolutionStrategy {
		force("net.fabricmc:fabric-loader:${prop("deps.fabric-loader")}")
		// GeckoLib's Maven dependency otherwise raises the dev runtime above our advertised minimum.
		force("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
	mappings(loom.layered {
		officialMojangMappings()
		if (sc.properties.contains("deps.parchment"))
			parchment("org.parchmentmc.data:parchment-${prop("deps.parchment")}@zip")
	})
	modImplementation("net.fabricmc:fabric-loader:${prop("deps.fabric-loader")}")
	// implementation(libs.moulberry.mixinconstraints)
	// include(libs.moulberry.mixinconstraints)
	modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
	// Compile against the Mod Menu API for the config screen; it stays an optional dependency at runtime.
	modCompileOnly("com.terraformersmc:modmenu:${prop("deps.modmenu")}")
	modLocalRuntime("com.terraformersmc:modmenu:${prop("deps.modmenu")}")
	// Jade shows the Milk Can contents when it is installed; it stays optional at runtime.
	modCompileOnly("maven.modrinth:jade:${prop("deps.jade")}")
	modLocalRuntime("maven.modrinth:jade:${prop("deps.jade")}")
	// Advanced Loot Info describes our loot conditions when it is installed; its API needs Advanced Core Info.
	modCompileOnly("maven.modrinth:advanced-loot-info:${prop("deps.ali")}")
	modCompileOnly("maven.modrinth:advanced-core-info:${prop("deps.aci")}")
	modImplementation("software.bernie.geckolib:geckolib-fabric-${prop("deps.minecraft")}:${prop("deps.geckolib")}")
}
