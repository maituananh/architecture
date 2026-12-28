// Gọi cổng thanh toán. Ở đây là cổng giả lập.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:with-ddd:application"))
    implementation(libs.spring.boot.starter)
}
