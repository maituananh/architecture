// Quy ước cho module CHẠY ĐƯỢC: n-layer và các module bootstrap.
plugins {
    id("shop.adapter")
    id("org.springframework.boot")
}

tasks.named("bootRun") {
    dependsOn(":dbUp")
}
