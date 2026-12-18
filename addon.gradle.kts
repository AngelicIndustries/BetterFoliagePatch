tasks.withType<Test>().configureEach { useJUnit() }

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runServer")) {
        doFirst("stripClientOnlyMods") {
            // Declared inside the action so the configuration cache can serialize it
            val clientOnlyModIds = listOf(
                "angelica", "ModularUI2", "catalogue", "VintageResourcify", "vrap", "better-foliage"
            )
            classpath = classpath.filter { file ->
                clientOnlyModIds.none { file.name.contains(it, ignoreCase = true) }
            }
        }
    }
}
