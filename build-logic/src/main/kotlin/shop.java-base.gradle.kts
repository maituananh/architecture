import org.gradle.api.tasks.testing.logging.TestExceptionFormat

// Quy ước chung cho MỌI module Java: cùng phiên bản Java, cùng cách chạy test.
plugins {
    `java-library`
}

val libs = the<VersionCatalogsExtension>().named("libs")

group = "com.example.shop"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.findVersion("java").get().requiredVersion)
    }
}

dependencies {
    // Chỉ đưa BOM vào phần test, để module lõi không dính Spring dưới bất kỳ hình thức nào.
    testImplementation(platform(libs.findLibrary("spring-boot-bom").get()))
    testImplementation(libs.findLibrary("junit-jupiter").get())
    testImplementation(libs.findLibrary("assertj-core").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    // Giữ tên tham số trong file class, để Spring đọc được tên biến của @PathVariable, @RequestParam.
    options.compilerArgs.add("-parameters")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = TestExceptionFormat.FULL
    }
}
