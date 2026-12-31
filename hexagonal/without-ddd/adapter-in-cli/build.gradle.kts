// Adapter dòng lệnh, ngang hàng với adapter web.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation(libs.spring.boot.starter)
}
