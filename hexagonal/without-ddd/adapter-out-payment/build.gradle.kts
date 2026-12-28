// Gọi cổng thanh toán. Ở đây là cổng giả lập.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation(libs.spring.boot.starter)
}
