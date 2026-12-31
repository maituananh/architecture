// Lưu và đọc dữ liệu bằng JDBC. Mọi thứ của SQL dừng lại ở module này.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":hexagonal:without-ddd:application"))
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
}
