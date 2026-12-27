plugins { java }
version = "0.10.0-rehearsal"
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
tasks.register<Zip>("shardPack") {
    from("pack")
    archiveFileName.set("Absolute-Shards.zip")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
}
tasks.assemble { dependsOn("shardPack") }
