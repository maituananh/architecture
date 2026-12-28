pluginManagement {
    // build-logic chứa các convention plugin "shop.*": quy ước build dùng chung cho mọi module.
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    // Tự tải JDK 25 nếu máy chưa có, nên người học không phải cài thêm gì.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

rootProject.name = "architecture"

include("contract-tests")
include("n-layer")
