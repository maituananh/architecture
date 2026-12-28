package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Dependency Rule của Clean: mã nguồn chỉ được phụ thuộc vào vòng trong.
 *
 * <p>Ranh giới module đã chặn phần lớn. Các luật ở đây chặn nốt những gì nằm chung một module.
 */
@AnalyzeClasses(
        packages = "com.example.shop",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule entities_depend_on_no_outer_ring =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.entities..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.usecases..", "com.example.shop.adapters..");

    @ArchTest
    static final ArchRule use_cases_do_not_know_adapters =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.usecases..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.adapters..", "com.example.shop.bootstrap..");

    @ArchTest
    static final ArchRule core_does_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage(
                            "com.example.shop.entities..", "com.example.shop.usecases..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    /** Controller chỉ đi qua input boundary, không gọi thẳng gateway. */
    @ArchTest
    static final ArchRule controllers_do_not_call_gateways =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.adapters.web..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleNameEndingWith("Gateway");

    @ArchTest
    static final ArchRule web_and_persistence_do_not_see_each_other =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.adapters.web..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.adapters.persistence..",
                            "com.example.shop.adapters.payment..");

    @ArchTest
    static final ArchRule jpa_entities_stay_in_persistence =
            classes()
                    .that()
                    .areAnnotatedWith("jakarta.persistence.Entity")
                    .or()
                    .areAnnotatedWith("jakarta.persistence.Embeddable")
                    .should()
                    .resideInAPackage("com.example.shop.adapters.persistence..")
                    .andShould()
                    .bePackagePrivate();
}
