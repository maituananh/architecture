pluginManagement {
    // build-logic chứa các convention plugin "app.*": quy ước build dùng chung cho mọi module.
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    // Tự tải JDK 25 nếu máy chưa có.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()
    }
}

// Đổi tên này thành tên dự án của bạn.
rootProject.name = "app"

include("domain")
include("application")
include("adapter-in-web")
include("adapter-out-persistence")
include("adapter-out-notification")
include("bootstrap")
