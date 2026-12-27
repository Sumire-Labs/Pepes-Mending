import com.gtnewhorizons.retrofuturagradle.modutils.ModUtils

buildscript {
    // Make the project's plugin types available to this applied Kotlin script.
    dependencies {
        classpath(files(rootProject.buildscript.configurations.getByName("classpath")))
    }
}

val modUtils = extensions.getByType<ModUtils>()

repositories {
    // build.gradle.kts adds CleanroomMC and Maven Central. RFG adds Forge and Mojang.
    exclusiveContent {
        forRepository { maven("https://curse.cleanroommc.com") { name = "CleanroomCurseMaven" } }
        filter { includeGroup("curse.maven") }
    }
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
    if (providers.gradleProperty("enable_maven_local").orElse("false").get().toBoolean()) mavenLocal()
}

dependencies {
    // SRG Mod (deobfuscated by RFG): add("implementation", modUtils.deobfuscate("curse.maven:had-enough-items-557549:4543375"))
    // Local SRG Mod: add("compileOnly", modUtils.deobfuscate(files("libs/other-mod.jar")))
    // MCP development jar: add("implementation", "group:artifact:version:dev")
    // Ordinary library: add("implementation", "group:artifact:version")
    // Only in runClient/runServer and tests, not published: add("runtimeOnlyNonPublishable", "group:artifact:version:dev")
    // Same, and on the compile classpath too: add("devOnlyNonPublishable", modUtils.deobfuscate("curse.maven:..."))
    // Shaded library (enable_shadow=true): add("shade", "group:artifact:version")
    // Relocation rules go in extra.gradle.kts.

    // Patched mods, and mods those patches call. Only needed to compile: patches for a missing mod are never applied.
    listOf(
        "ae2-extended-life-570458:6302098", // 0.56.7
        "ae2uel-wireless-universal-terminal-1196988:9097796", // 1.2.11
        "agricraft-refitted-1459246:8174029", // 2.18.0
        "arcane-archives-legacy-1555749:8230996", // 0.2.2-beta
        "ars-magica-2-rekindled-1430906:9135086", // 1.6.6
        "autoreglib-250363:2746011", // 1.3-32
        "betternether-rotn-edition-468526:3655246", // 0.1.9.4
        "blood-magic-224791:2822288", // 2.4.3-105
        "botania-ceu-1179448:9249272", // r1.10-377
        "botanic-additions-310637:2939405", // 12.2.6
        "buildcraft-lib-311410:6376382", // 8.0.0, the full jar has a duplicate entry that RFG cannot read
        "carry-on-274259:10561339", // 1.12.8
        "codechicken-lib-cre-1328922:9293424", // 3.3.10
        "cofh-core-69162:2920433", // 4.6.6.1
        "cyclic-239286:4075832", // 1.20.14
        "dynamic-raw-ores-1056043:8802950", // 1.0.5a
        "expanded-events-1396395:10252153", // 1.3.5
        "extra-utilities-225561:2678374", // 1.9.9
        "had-enough-items-557549:10161990", // 4.39.0
        "ice-and-fire-rotn-edition-457668:9640412", // 2.1.0
        "industrial-craft-242638:3838713", // 2.8.222-ex112
        "inventory-bogosorter-632327:8231600", // 1.6.4
        "journeymap-32274:10140765", // 6.0.12
        "malisiscore-223896:2680892", // 6.5.1
        "malisisdoors-223891:2526674", // 7.3.0
        "mcjtylib-233105:2745846", // 3.5.4
        "mekanism-ce-unofficial-840735:9339590", // 10.0.5.222
        "mekanismceu-ae-upgrade-1606943:9130826", // 1.5.0
        "modularui-624243:7929464", // 3.1.6
        "more-planets-gc-addon-261990:7163195", // 2.4.1
        "mystcraft-224599:2958490", // 0.13.7.06
        "ocean-api-1553824:8521103", // 1.0.1
        "oceanic-expanse-840576:9534566", // 1.2.3
        "opencomputers-rescaled-1015826:8579406", // 1.9.1-beta
        "planar-artifice-reflected-1549278:9729987", // 2.0.6
        "quantum-things-1387363:9394738", // 1.3.1
        "quark-rotn-edition-417392:9801951", // r1.6-194
        "railcraft-51195:3853491", // 12.1.0-beta-8
        "rftools-224641:2861573", // 7.73
        "riftlibrary-1391725:10223996", // 2.4.0
        "slashblade-241596:3039993", // r33
        "sound-physics-remixin-951159:9117712", // 1.3.2-beta
        "techguns-ce-1417575:8818505", // 2.2.0.1
        "tofucraftreload-317469:3115668", // 0.1.0.9
        "wandering-traders-backport-1257940:7743810" // 1.0.2
    ).forEach { add("compileOnly", modUtils.deobfuscate("curse.maven:$it")) }
}
