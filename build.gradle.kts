plugins { `java-library`; `maven-publish` }
val jitpackBuild = System.getenv("JITPACK") == "true"
group = if (jitpackBuild) System.getenv("GROUP") else "megalodonte"
version = if (jitpackBuild) System.getenv("VERSION") else "1.0.0-beta"
repositories {
    mavenLocal()
    mavenCentral()
    if (jitpackBuild) maven { url = uri("https://jitpack.io") }
}
java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
    withSourcesJar()
}
tasks.withType<JavaCompile>().configureEach { options.release.set(17) }
val sourceRoot = file("../megalodonte-reactivity-desktop/src/main/java")
val portablePaths = listOf(
    "megalodonte/ComputedState.java", "megalodonte/ListenerManager.java",
    "megalodonte/ForEachState.java", "megalodonte/v2/ListState.java"
)
val portableSources = tasks.register<Sync>("preparePortableSources") {
    doFirst {
        val missing = portablePaths.filterNot { sourceRoot.resolve(it).isFile }
        if (missing.isNotEmpty()) {
            throw GradleException("Missing portable reactivity sources in $sourceRoot: ${missing.joinToString()}")
        }
    }
    from("../megalodonte-reactivity-desktop/src/main/java") {
        include(portablePaths)
    }
    into(layout.buildDirectory.dir("generated/sources/portable"))
}
sourceSets.main { java.srcDir(portableSources) }
dependencies {
    api(if (jitpackBuild) "com.github.eliezer-dev-software-enginner:megalodonte-core:0.0.0"
        else "megalodonte:megalodonte-core:1.0.0-beta")
}
tasks.register<JavaExec>("portableTest") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("megalodonte.PortableStateTest")
}
tasks.test {
    dependsOn("portableTest")
    javaClass.methods.firstOrNull {
        it.name == "getFailOnNoDiscoveredTests" && it.parameterCount == 0
    }?.invoke(this)?.let { property ->
        @Suppress("UNCHECKED_CAST")
        (property as org.gradle.api.provider.Property<Boolean>).set(false)
    }
}
tasks.check { dependsOn("portableTest") }
publishing { publications { create<MavenPublication>("mavenJava") { from(components["java"]) } } }
