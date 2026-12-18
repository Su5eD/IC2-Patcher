import fr.brouillard.oss.jgitver.GitVersionCalculator
import fr.brouillard.oss.jgitver.Strategies
import net.minecraftforge.gradle.common.util.RunConfig
import net.minecraftforge.gradle.patcher.tasks.GenerateBinPatches
import wtf.gofancy.fancygradle.script.extensions.deobf

buildscript {
    dependencies { 
        classpath(group = "fr.brouillard.oss", name = "jgitver", version = "0.14.0")
    }
}

plugins {
    `java-library`
    `maven-publish`
    idea
    id("net.minecraftforge.gradle") version "5.1.+"
    id("de.undercouch.download") version "4.1.1"
    id("wtf.gofancy.fancygradle") version "1.1.+"
}

java.toolchain.languageVersion.set(JavaLanguageVersion.of(8))

val versionMc = "1.12.2"
val mappingsChannel: String by project
val mappingsVersion: String by project

val versionForge: String by project
val versionJEI: String by project

val taskGroup: String by project
val baseArchiveName: String by project
val baseProjectName: String by project
val modPackage: String by project;

version = getGitVersion()
setProperty("archivesBaseName", baseArchiveName)
evaluationDependsOnChildren()

minecraft {
    mappings(mappingsChannel, mappingsVersion)

    runs {
        val config = Action<RunConfig> {
            properties(
                mapOf(
                    "forge.logging.markers" to "SCAN,REGISTRIES,REGISTRYDUMP,COREMODLOG",
                    "forge.logging.console.level" to "debug",
                    // Setup for Mixin required for LagGoggles (You need to compile dev version manually smh)
                    "mixin.debug.verbose" to "true",
                    "mixin.debug.export" to "true",
                    "mixin.env.disableRefMap" to "true"
                )
            )
            workingDirectory = project.file("run").canonicalPath
            source(sourceSets["main"])
        }

        create("client", config)
        create("server", config)
    }
}

fancyGradle {
    patches {
        asm
        codeChickenLib
        coremods
        resources
        mergetool
    }
}

repositories {
    maven {
        // JEI Repository
        name = "Progwml6 maven"
        url = uri("https://dvs1.progwml6.com/files/maven/")
    }
    maven {
        // Mirror Maven for JEI
        name = "ModMaven"
        url = uri("https://modmaven.dev")
    }
    maven {
        // Curse Maven
        url = uri("https://cursemaven.com")
    }
}

dependencies {
    minecraft(group = "net.minecraftforge", name = "forge", version = "1.12.2-${versionForge}")

    implementation(project(":$baseProjectName-Patched"))
    implementation(fg.deobf(group = "mezz.jei", name = "jei_1.12.2", version = versionJEI))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "thermal_expansions-69163", version = "2926431"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "thermal_foundation-222880", version = "2926428"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "thermal_dynamics-227443", version = "2920505"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "cofh_core-69162", version = "2920433"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "ccl-242818", version = "2779848"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "cofh_world-271384", version = "2920434"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "rf-270789", version = "2920436"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "ae2-223794", version = "2747063"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "flux_networks-248020", version = "3178199"))
    // #44 - Project Red ores incorrectly mined by the miner
    runtimeOnly(fg.deobf(group = "curse.maven", name = "project_red_base-228702", version = "2745545"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "project_red_world-229049", version = "2745551"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "forge_multipart_cbe-258426", version = "2755790"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "pmrjtpcore-229002", version = "2735197"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "pmrjtpcore-229002", version = "2735197"))
    runtimeOnly(fg.deobf(group = "curse.maven", name = "cclib-242818", version = "2779848"))
    // #36 - Universal Tweaks Fast Language Change breaks IC2.
//    runtimeOnly(fg.deobf(group = "curse.maven", name = "mixin-booter-419286", version = "7049694"))
//    runtimeOnly(fg.deobf(group = "curse.maven", name = "configanytime-870276", version = "5212709"))
//    runtimeOnly(fg.deobf(group = "curse.maven", name = "bdlib-70496", version = "4675629"))
//    runtimeOnly(fg.deobf(group = "curse.maven", name = "universaltweaks-705000", version = "7403701"))
    // Thaumcraft.
//    runtimeOnly(fg.deobf(group = "curse.maven", name = "thaumcraft-223628", version = "2629023"))
}

tasks {
    named<ProcessResources>("processResources") {
        val patched = project(":$baseProjectName-Patched")
        val binPatches = patched.tasks.getByName<GenerateBinPatches>("Generate Binary Patches ~ Patched")
        dependsOn(binPatches)
        mustRunAfter(binPatches)

        // this will ensure that this task is redone when the versions change.
        inputs.property("version", project.version)
        inputs.property("mcversion", versionMc)
    
        filesMatching("mcmod.info") {
            // replace version and mcversion
            expand(
                    "version" to project.version,
                    "mcversion" to versionMc
            )
        }
    }
    
    named("jar") {
        dependsOn("Development Jar ~ Patcher")
        enabled = false
    }

    register<Jar>("Development Jar ~ Patcher") {
        group = taskGroup;
        archiveClassifier.set("")

        val patched = project(":$baseProjectName-Patched")

        from(sourceSets.main.get().output)
        from(zipTree(patched.tasks.getByName("Build ~ Patched").outputs.files.singleFile)) {
            include {
                it.path.startsWith(modPackage.replace(".", "/"))
            }
        }

        manifest {
            attributes(
                "FMLCorePlugin" to "$modPackage.${baseProjectName.toLowerCase()}patcher.asm.IC2PatcherFMLPlugin",
                "FMLCorePluginContainsFMLMod" to true
            )
        }
    }

    register("Release Jar ~ Patcher") {
        group = taskGroup
        dependsOn("build")

        outputs.file(project.tasks.getByName("Development Jar ~ Patcher").outputs.files.singleFile)
    }

    register("Setup $baseProjectName Source") {
        group = taskGroup
        dependsOn(project(":$baseProjectName-Patched").tasks.getByName<Copy>("Setup Source ~ Patched"))
    }
}

reobf {
    create("jar") {
        dependsOn("Development Jar ~ Patcher")
    }
}

artifacts {
    archives(tasks.getByName("Release Jar ~ Patcher").outputs.files.singleFile)
}

sourceSets {
    main {
        resources {
            srcDir("src/main/generated")
        }
    }
}

/**
 * @author Su5eD
 */
fun getGitVersion(): String {
    val jgitver = GitVersionCalculator.location(rootDir)
            .setNonQualifierBranches("master")
            .setVersionPattern("\${M}\${<m}\${<meta.COMMIT_DISTANCE}\${-~meta.QUALIFIED_BRANCH_NAME}")
            .setStrategy(Strategies.PATTERN)
    return jgitver.version
}