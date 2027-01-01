// Quy ước cho module CHẠY ĐƯỢC: module bootstrap.
plugins {
    id("app.adapter")
    id("org.springframework.boot")
}

tasks.named("bootRun") {
    dependsOn(":dbUp")
}
