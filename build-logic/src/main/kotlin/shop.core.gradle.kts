import org.gradle.api.artifacts.component.ModuleComponentIdentifier

// Quy ước cho module LÕI: domain, application, entities, use-cases...
plugins {
    id("shop.java-base")
}

fun externalLibrariesOf(classpath: String): Provider<List<String>> =
    configurations.named(classpath).flatMap { configuration ->
        configuration.incoming.artifacts.resolvedArtifacts.map { artifacts ->
            artifacts.map { it.id.componentIdentifier }
                .filterIsInstance<ModuleComponentIdentifier>()
                .map { it.displayName }
        }
    }

val verifyCoreIsPure = tasks.register<VerifyCoreIsPure>("verifyCoreIsPure") {
    group = "verification"
    description = "Báo lỗi nếu module lõi phụ thuộc thư viện ngoài JDK."
    moduleName = project.path
    // Kiểm tra cả lúc biên dịch, vì compileOnly cũng đủ để đưa annotation của Spring vào lõi.
    externalLibraries.addAll(externalLibrariesOf("compileClasspath"))
    externalLibraries.addAll(externalLibrariesOf("runtimeClasspath"))
}

tasks.named("check") {
    dependsOn(verifyCoreIsPure)
}
