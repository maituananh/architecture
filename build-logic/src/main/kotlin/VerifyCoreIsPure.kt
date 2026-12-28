import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

/**
 * Giữ cho module lõi chỉ phụ thuộc JDK và các module lõi khác.
 *
 * Vì sao cần: "lõi không biết Spring" chỉ là lời hứa nếu không có gì kiểm tra. Task này biến lời hứa
 * thành lỗi build, nên không ai vô tình phá được.
 */
abstract class VerifyCoreIsPure : DefaultTask() {

    @get:Input
    abstract val moduleName: Property<String>

    @get:Input
    abstract val externalLibraries: SetProperty<String>

    @TaskAction
    fun verify() {
        val found = externalLibraries.get().sorted()
        if (found.isNotEmpty()) {
            throw GradleException(
                "Module lõi ${moduleName.get()} chỉ được phụ thuộc JDK, nhưng đang kéo theo:\n" +
                    found.joinToString("\n") { "  - $it" } +
                    "\nHãy định nghĩa interface trong lõi và để module bên ngoài hiện thực."
            )
        }
    }
}
