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

include("hexagonal:without-ddd:domain")
include("hexagonal:without-ddd:application")
include("hexagonal:without-ddd:adapter-in-web")
include("hexagonal:without-ddd:adapter-out-persistence")
include("hexagonal:without-ddd:adapter-out-payment")
include("hexagonal:without-ddd:bootstrap")

include("hexagonal:with-ddd:domain")
include("hexagonal:with-ddd:application")
include("hexagonal:with-ddd:adapter-in-web")
include("hexagonal:with-ddd:adapter-in-event")
include("hexagonal:with-ddd:adapter-out-email")
include("hexagonal:with-ddd:adapter-out-persistence")
include("hexagonal:with-ddd:adapter-out-payment")
include("hexagonal:with-ddd:bootstrap")

include("onion:without-ddd:domain-model")
include("onion:without-ddd:domain-service")
include("onion:without-ddd:application-service")
include("onion:without-ddd:infrastructure")
include("onion:without-ddd:web")
include("onion:without-ddd:bootstrap")
include("onion:with-ddd:domain-model")
include("onion:with-ddd:domain-service")
include("onion:with-ddd:application-service")
include("onion:with-ddd:infrastructure")
include("onion:with-ddd:web")
include("onion:with-ddd:bootstrap")

include("clean:without-ddd:entities")
include("clean:without-ddd:use-cases")
include("clean:without-ddd:interface-adapters")
include("clean:without-ddd:bootstrap")
include("clean:with-ddd:entities")
include("clean:with-ddd:use-cases")
include("clean:with-ddd:interface-adapters")
include("clean:with-ddd:bootstrap")

// Bài mẫu và bài tập của sách (chương 24, 25), tách khỏi bảy project.
include("exercises:bike-rental")
include("exercises:clinic")
// Code mô phỏng của cuốn thứ hai, sách bài tập DDD: một module, mỗi bài một package.
include("exercises:ddd-workbook")
