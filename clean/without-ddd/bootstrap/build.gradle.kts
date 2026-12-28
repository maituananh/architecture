// Nơi duy nhất thấy mọi module: lắp chúng lại thành một ứng dụng chạy được.
plugins {
    id("shop.application")
}

dependencies {
    implementation(project(":clean:without-ddd:use-cases"))
    implementation(project(":clean:without-ddd:interface-adapters"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)

    testImplementation(project(":contract-tests"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
