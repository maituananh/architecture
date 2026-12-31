// Nơi duy nhất thấy mọi module: lắp chúng lại thành một ứng dụng chạy được.
plugins {
    id("shop.application")
}

dependencies {
    implementation(project(":onion:without-ddd:application-service"))
    implementation(project(":onion:without-ddd:web"))
    implementation(project(":onion:without-ddd:infrastructure"))
    implementation(project(":onion:without-ddd:cli"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)

    testImplementation(project(":contract-tests"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
