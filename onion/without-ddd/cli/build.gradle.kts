// Cửa vào dòng lệnh, cùng vòng ngoài với web.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":onion:without-ddd:application-service"))
    implementation(libs.spring.boot.starter)
}
