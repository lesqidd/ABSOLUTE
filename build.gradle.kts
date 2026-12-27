import java.util.Base64
plugins { java }
version = "0.34.0-rehearsal"
java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}
dependencies {
    val paperLibs = providers.gradleProperty("paperLibs").orNull
    if (paperLibs != null) compileOnly(fileTree(paperLibs) { include("**/*.jar") })
    else compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}
tasks.register<JavaExec>("checkMechanics") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("dev.absolute.MechanicsTest")
}
tasks.check { dependsOn("checkMechanics") }
val packTools = sourceSets.create("pack")
val generateAxiom = tasks.register<JavaExec>("generateAxiom") {
    dependsOn(packTools.classesTaskName)
    classpath = packTools.runtimeClasspath
    mainClass.set("AxiomPack")
    jvmArgs("-Djava.awt.headless=true")
    args(layout.buildDirectory.dir("axiom").get().asFile, layout.buildDirectory.file("Axiom-States.png").get().asFile)
    outputs.dir(layout.buildDirectory.dir("axiom"))
    outputs.file(layout.buildDirectory.file("Axiom-States.png"))
}
val audioDir = layout.buildDirectory.dir("audio/assets/absolute")
val decodeCues = tasks.register("decodeCues") {
    inputs.dir("src/pack/audio")
    outputs.dir(audioDir)
    doLast {
        val dest = audioDir.get().asFile
        val sounds = dest.resolve("sounds").apply { mkdirs() }
        file("src/pack/audio/sounds.json").copyTo(dest.resolve("sounds.json"), overwrite = true)
        for (cue in listOf("heartbeat", "pulse", "refusal", "converge", "zero", "relic", "energy", "gravity", "matter", "space", "time", "dimensions", "causality", "seam", "hollow")) {
            val bytes = Base64.getMimeDecoder().decode(file("src/pack/audio/$cue.b64").readText())
            check(String(bytes, 0, 4) == "OggS")
            sounds.resolve("$cue.ogg").writeBytes(bytes)
        }
    }
}
tasks.register<Zip>("shardPack") {
    dependsOn(decodeCues)
    from(layout.buildDirectory.dir("audio"))
    dependsOn(generateAxiom)
    from(layout.buildDirectory.dir("axiom"))
    from("pack")
    archiveFileName.set("Absolute-Shards.zip")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
}
tasks.assemble { dependsOn("shardPack") }
