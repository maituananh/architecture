// Báo tin ra bên ngoài. Bản mẫu chỉ ghi log; đây là chỗ của email, tin nhắn, hệ thống khác.
plugins {
    id("app.adapter")
}

dependencies {
    implementation(project(":application"))
    implementation(libs.spring.boot.starter)
}
