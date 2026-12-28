// Bộ test API dùng chung. Code test nằm ở src/main để project khác dùng lại được.
plugins {
    id("shop.java-base")
}

dependencies {
    api(platform(libs.spring.boot.bom))
    api(libs.junit.jupiter)
    api(libs.assertj.core)
    implementation(libs.jackson.databind)
}
