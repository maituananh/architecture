// Đổi sự kiện trong ứng dụng thành lời gọi vào lõi. Không thấy adapter nào khác.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:with-ddd:application"))
    implementation(libs.spring.boot.starter)
    implementation(libs.spring.tx)
}
