// Vòng thứ ba: các use case, gom theo nhóm thành application service.
plugins {
    id("shop.core")
}

dependencies {
    // "api" vì service nhận và trả về class của hai vòng trong.
    api(project(":onion:without-ddd:domain-service"))
}
