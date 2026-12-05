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