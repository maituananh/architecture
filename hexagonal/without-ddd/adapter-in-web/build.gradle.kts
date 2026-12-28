// Đổi HTTP thành lời gọi vào lõi. Không thấy adapter nào khác.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)

    testImplementation(libs.spring.boot.starter.webmvc.test)
}
