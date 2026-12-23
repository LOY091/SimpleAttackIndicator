plugins {
    // Applies the correct remapping/non-remapping Loom variant for this Minecraft version.
    id("dev.kikugie.loom-back-compat")
}

val modId = sc.properties["mod.id"]
val modVersion = sc.properties["mod.version"]
val javaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

group = sc.properties["mod.group"]
version = "$modVersion+mc${sc.current.version}"
base.archivesName = modId

repositories {
    maven("https://maven.shedaniel.me/") { name = "Shedaniel" }
    maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
    // Mod Menu's older releases depend on placeholder-api.
    maven("https://maven.nucleoid.xyz/") { name = "Nucleoid" }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Applies Mojang mappings only to obfuscated versions; 26.1+ is unobfuscated.
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    modImplementation("me.shedaniel.cloth:cloth-config-fabric:${sc.properties["deps.cloth_config"]}")

    // Mod Menu is optional: compile its integration and include it in dev runs only.
    modCompileOnly("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}")
    modLocalRuntime("com.terraformersmc:modmenu:${sc.properties["deps.mod_menu"]}")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

java {
    withSourcesJar()
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(javaVersion.majorVersion)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion.majorVersion.toInt()
}

tasks.processResources {
    val properties = mapOf(
        "id" to modId,
        "name" to sc.properties["mod.name"],
        "version" to modVersion,
        "description" to sc.properties["mod.description"],
        "author" to sc.properties["mod.author"],
        "license" to sc.properties["mod.license"],
        "minecraft" to sc.properties["mod.mc_compat"],
        "loader" to sc.properties["mod.loader_compat"],
        "java" to javaVersion.majorVersion,
    )
    inputs.properties(properties)

    val mixinCompatibility = "JAVA_${javaVersion.majorVersion}"
    filesMatching("fabric.mod.json") { expand(properties) }
    filesMatching("attackindicator.mixins.json") { expand("java" to mixinCompatibility) }
}

tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE")) {
        rename("LICENSE", "LICENSE_$modId")
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    description = "Builds this Minecraft version and copies its release jars to build/libs/${modVersion}."
    dependsOn("build")
    from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.dir("libs/$modVersion"))
}
tasks.processResources {
    dependsOn(":generateGlint")
    from(rootProject.layout.buildDirectory.dir("generated/glint"))
}

if (sc.current.parsed >= "1.20.5") {
    repositories {
        exclusiveContent {
            forRepository {
                maven("https://maven.neoforged.net/releases/") {
                    metadataSources { artifact() }
                }
            }
            filter {
                includeGroup("net.neoforged")
                includeGroup("net.neoforged.fancymodloader")
            }
        }
    }
    val neoApi by configurations.creating { isTransitive = false }
    dependencies {
        neoApi("net.neoforged:neoforge:${sc.properties["deps.neoforge"]}:universal@jar")
        neoApi("net.neoforged.fancymodloader:loader:${sc.properties["deps.fml"]}@jar")
        neoApi("net.neoforged:mergetool:2.0.7:api@jar")
        neoApi("net.neoforged:bus:8.0.5@jar")
        if (sc.current.version == "1.21.1") {
            neoApi("org.apache.maven:maven-artifact:3.9.9@jar")
        }
    }
    val neoSources = tasks.register<Sync>("neoForgeSources") {
        from(rootProject.file("src/neoforge/java"))
        into(layout.buildDirectory.dir("generated/neoForge"))
        rename { it.removeSuffix(".template") }
        expand(mapOf(
            "clientDist" to if (sc.current.version == "1.20.5") "" else ", dist = Dist.CLIENT",
            "clientGuard" to if (sc.current.version == "1.20.5") "if (net.neoforged.fml.loading.FMLEnvironment.dist != Dist.CLIENT) return;" else "",
            "hidden" to if (sc.current.parsed >= "26.2") "gui.hud.isHidden()" else "options.hideGui",
            "event" to if (sc.current.parsed >= "26.4") "RenderHudEvent" else "RenderGuiEvent",
            "screen" to if (sc.current.parsed >= "1.21.11") "AutoConfigClient" else "AutoConfig"
        ))
    }
    // Compile a separate package per Minecraft version so FML discovers only one @Mod.
    val packageName = "loy091.attackindicator.mc" + sc.current.version.replace('.', '_')
    val bundleSources = tasks.register<Sync>("neoBundleSources") {
        dependsOn("stonecutterGenerate")
        from(layout.buildDirectory.dir("generated/stonecutter/main/java")) {
            exclude("**/AttackIndicatorModMenu.java", "**/SimpleAttackIndicatorClient.java", "**/FabricHud.java", "**/mixin/**")
        }
        from(neoSources)
        inputs.property("packageName", packageName)
        filteringCharset = "UTF-8"
        filter { line: String ->
            if (line.startsWith("@Mod(")) "" else line.replace("loy091.attackindicator", packageName)
        }
        into(layout.buildDirectory.dir("generated/neoBundle"))
    }
    val bundleCompile = tasks.register<JavaCompile>("compileNeoBundle") {
        source(bundleSources)
        if (sc.current.version == "1.21.1") {
            source(rootProject.file("src/bundle/java"))
        }
        classpath = neoApi + sourceSets.main.get().compileClasspath
        destinationDirectory.set(layout.buildDirectory.dir("classes/neoBundle"))
        // Older FML versions scan every class with a Java 21 bytecode reader.
        options.release.set(21)
        options.compilerArgs.add("-proc:none")
    }
    tasks.register<Jar>("neoBundleClasses") {
        archiveClassifier = "neo-classes"
        destinationDirectory.set(rootProject.layout.buildDirectory.dir("neoBundle"))
        from(bundleCompile)
    }
    val neoCompile = tasks.register<JavaCompile>("compileNeoForge") {
        source(neoSources)
        classpath = neoApi + sourceSets.main.get().output + sourceSets.main.get().compileClasspath
        destinationDirectory.set(layout.buildDirectory.dir("classes/neoForge"))
        options.compilerArgs.add("-proc:none")
    }
    tasks.register<Jar>("neoForgeJar") {
        group = "build"
        archiveClassifier = "neoforge"
        destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs/$modVersion/neoforge"))
        from(neoCompile)
        from(sourceSets.main.get().output) {
            exclude("fabric.mod.json", "**/AttackIndicatorModMenu.class", "**/SimpleAttackIndicatorClient.class", "**/FabricHud.class")
        }
        from(rootProject.file("src/neoforge/resources")) {
            expand("version" to modVersion, "minecraft" to sc.current.version, "mixinConfig" to "attackindicator.mixins.json")
        }
    }
}
