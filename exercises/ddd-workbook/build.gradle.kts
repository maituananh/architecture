// Code mô phỏng của sách bài tập DDD. Java thuần, mỗi bài một package, không bài nào gọi bài nào.
plugins {
    id("shop.core")
}

dependencies {
    testImplementation(libs.archunit.junit)
}

// Chạy câu chuyện của một bài: ./gradlew -q :exercises:ddd-workbook:demo -Pbai=wallet
tasks.register<JavaExec>("demo") {
    group = "application"
    description = "Chạy Demo của một bài, ví dụ -Pbai=wallet"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = providers.gradleProperty("bai").map { "com.example.workbook.$it.Demo" }
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
}
