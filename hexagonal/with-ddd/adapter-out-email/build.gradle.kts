// Gửi email, ở đây là giả lập. Không thấy adapter nào khác.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:with-ddd:application"))
    implementation(libs.spring.boot.starter)
}
