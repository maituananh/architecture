package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Những gì ranh giới module không tự chặn được.
 *
 * <p>Bootstrap thấy mọi module, nên đặt test ở đây. Các module khác được nạp dưới dạng jar, vì vậy
 * không được loại jar khỏi việc phân tích.
 */
@AnalyzeClasses(
        packages = "com.example.shop",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule core_does_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage("com.example.shop.domain..", "com.example.shop.application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    @ArchTest
    static final ArchRule core_does_not_know_adapters =
            noClasses()
                    .that()
                    .resideInAnyPackage("com.example.shop.domain..", "com.example.shop.application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.adapter..", "com.example.shop.bootstrap..");

    @ArchTest
    static final ArchRule web_adapter_stands_alone =
            noClasses()
                    .that()
                    .resideInAPackage("..adapter.web..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..adapter.persistence..", "..adapter.payment..");

    @ArchTest
    static final ArchRule persistence_adapter_stands_alone =
            noClasses()
                    .that()
                    .resideInAPackage("..adapter.persistence..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..adapter.web..", "..adapter.payment..");

    @ArchTest
    static final ArchRule payment_adapter_stands_alone =
            noClasses()
                    .that()
                    .resideInAPackage("..adapter.payment..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..adapter.web..", "..adapter.persistence..");

    @ArchTest
    static final ArchRule jpa_entities_stay_in_persistence =
            classes()
                    .that()
                    .areAnnotatedWith("jakarta.persistence.Entity")
                    .or()
                    .areAnnotatedWith("jakarta.persistence.Embeddable")
                    .should()
                    .resideInAPackage("..adapter.persistence..")
                    .andShould()
                    .bePackagePrivate();
}
