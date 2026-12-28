// Vòng thứ ba: controller, presenter, gateway JPA và thanh toán. Đổi dữ liệu giữa lõi và bên ngoài.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":clean:without-ddd:use-cases"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.testcontainers.postgresql)
}
