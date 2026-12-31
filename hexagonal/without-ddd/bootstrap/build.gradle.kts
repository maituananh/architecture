// Nơi duy nhất thấy mọi module: lắp chúng lại thành một ứng dụng chạy được.
plugins {
    id("shop.application")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation(project(":hexagonal:without-ddd:adapter-in-web"))
    implementation(project(":hexagonal:without-ddd:adapter-out-persistence"))
    implementation(project(":hexagonal:without-ddd:adapter-out-payment"))
    implementation(project(":hexagonal:without-ddd:adapter-in-cli"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)

    testImplementation(project(":contract-tests"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
