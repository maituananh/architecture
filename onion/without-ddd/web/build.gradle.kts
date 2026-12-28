// Vòng ngoài: HTTP. Không thấy infrastructure.
plugins {
    id("shop.adapter")
}

dependencies {
    implementation(project(":onion:without-ddd:application-service"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)

    testImplementation(libs.spring.boot.starter.webmvc.test)
}
