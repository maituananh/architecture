// Quy ước cho module BÊN NGOÀI: được dùng Spring, JPA... với version do Spring Boot quản lý.
plugins {
    id("shop.java-base")
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    implementation(platform(libs.findLibrary("spring-boot-bom").get()))
}
