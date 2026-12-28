// Vòng thứ hai: nghiệp vụ cần lưu và tìm những gì. Bản without-ddd gần như chỉ có interface.
plugins {
    id("shop.core")
}

dependencies {
    api(project(":onion:without-ddd:domain-model"))
}
