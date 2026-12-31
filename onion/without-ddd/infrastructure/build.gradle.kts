// Vòng ngoài: database và cổng thanh toán. Hiện thực interface của các vòng trong.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":onion:without-ddd:application-service"))
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
}
