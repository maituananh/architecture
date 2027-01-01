// Nơi duy nhất thấy mọi module: lắp chúng lại thành một ứng dụng chạy được.
plugins {
    id("app.application")
}

dependencies {
    implementation(project(":application"))
    implementation(project(":adapter-in-web"))
    implementation(project(":adapter-out-persistence"))
    implementation(project(":adapter-out-notification"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
