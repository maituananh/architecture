// Vòng thứ hai: mỗi use case một interactor, cùng các boundary và gateway của nó.
plugins {
    id("shop.core")
}

dependencies {
    // "api" vì gateway nhận và trả về entity.
    api(project(":clean:without-ddd:entities"))
}
