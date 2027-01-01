// Đổi HTTP thành lời gọi vào lõi. Không thấy adapter nào khác.
plugins {
    id("app.adapter")
}

dependencies {
    implementation(project(":application"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
}
