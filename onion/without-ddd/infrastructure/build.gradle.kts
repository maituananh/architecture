// Vòng ngoài: database và cổng thanh toán. Hiện thực interface của các vòng trong.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":onion:without-ddd:application-service"))
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.testcontainers.postgresql)
}
