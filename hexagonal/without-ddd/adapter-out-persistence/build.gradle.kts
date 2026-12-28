// Lưu và đọc dữ liệu bằng JPA. Mọi thứ của JPA dừng lại ở module này.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
}
