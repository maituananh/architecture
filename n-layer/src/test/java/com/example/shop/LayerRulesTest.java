package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Giữ chiều gọi controller → service → repository.
 *
 * <p>Cả project là một module nên compiler cho phép gọi tắt. Test này là hàng rào duy nhất.
 */
@AnalyzeClasses(
        packages = "com.example.shop",
        importOptions = {
            ImportOption.DoNotIncludeTests.class,
            ImportOption.DoNotIncludeJars.class
        })
class LayerRulesTest {

    @ArchTest
    static final ArchRule controllers_do_not_use_repositories =
            noClasses()
                    .that()
                    .resideInAPackage("..controller..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..")
                    .because("gọi tắt xuống repository là bỏ qua mọi quy tắc nằm trong service");

    @ArchTest
    static final ArchRule services_do_not_know_http =
            noClasses()
                    .that()
                    .resideInAPackage("..service..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "..controller..",
                            "org.springframework.http..",
                            "org.springframework.web..",
                            "jakarta.servlet..")
                    .because("quy tắc nghiệp vụ không nên đổi khi cách gọi vào ứng dụng đổi");

    @ArchTest
    static final ArchRule services_do_not_use_the_fake_gateway =
            noClasses()
                    .that()
                    .resideInAPackage("..service..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleName("FakePaymentClient")
                    .because("service chỉ cần biết cổng thanh toán làm được gì, không cần biết cổng nào");

    @ArchTest
    static final ArchRule confirmation_does_not_use_repositories =
            noClasses()
                    .that()
                    .haveSimpleName("ConfirmOrderService")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("..repository..")
                    .because("muốn thử việc xác nhận đơn mà không cần database");
}
