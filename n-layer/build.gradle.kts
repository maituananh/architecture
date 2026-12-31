// N-Layer: tất cả nằm trong MỘT module, nên chỉ có quy ước giữ các lớp tách nhau, compiler không giúp.
plugins {
    id("shop.application")
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    // Chỉ để giữ kiểu Page, Pageable mà service và PageResponse đang dùng.
    implementation("org.springframework.data:spring-data-commons")
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(project(":contract-tests"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.archunit.junit)
}
