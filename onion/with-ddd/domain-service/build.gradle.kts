// Vòng thứ hai: nghiệp vụ cần lưu và tìm những gì. Ở đây là interface repository của từng aggregate.
plugins {
    id("shop.core")
}

dependencies {
    api(project(":onion:with-ddd:domain-model"))
}
