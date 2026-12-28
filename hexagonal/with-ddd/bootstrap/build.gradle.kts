// Nơi duy nhất thấy mọi module: lắp chúng lại thành một ứng dụng chạy được.
plugins {
    id("shop.application")
}

dependencies {
    implementation(project(":hexagonal:with-ddd:application"))
    implementation(project(":hexagonal:with-ddd:adapter-in-web"))
    implementation(project(":hexagonal:with-ddd:adapter-in-event"))
    implementation(project(":hexagonal:with-ddd:adapter-out-email"))
    implementation(project(":hexagonal:with-ddd:adapter-out-persistence"))
    implementation(project(":hexagonal:with-ddd:adapter-out-payment"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)

    testImplementation(project(":contract-tests"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc) // RestClient cho test HTTP
    testImplementation(libs.spring.boot.starter.data.jpa) // đếm câu truy vấn của báo cáo
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
