package com.example.shop;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Những gì ranh giới module không tự chặn được.
 *
 * <p>Ở đây có hai cách chia chồng lên nhau: theo vòng của Onion, và theo bounded context của DDD.
 *
 * <p>Mỗi luật dưới đây giữ cho COUPLING (độ dính giữa các phần) thấp và đi một chiều. COHESION (những thứ
 * thay đổi cùng nhau thì ở cùng chỗ) đến từ việc chia package theo context trước, theo lớp sau: đó là
 * SEPARATION OF CONCERNS.
 */
@AnalyzeClasses(
        packages = "com.example.shop",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    private static final String[] CORE = {
        "com.example.shop.sharedkernel..",
        "com.example.shop.ordering..",
        "com.example.shop.inventory..",
        "com.example.shop.domainservice..",
        "com.example.shop.application.."
    };

    // ----- Theo vòng của Onion -----

    @ArchTest
    static final ArchRule dependencies_point_inwards =
            onionArchitecture()
                    .domainModels(
                            "com.example.shop.sharedkernel..",
                            "com.example.shop.ordering.domain..",
                            "com.example.shop.inventory.domain..")
                    .domainServices(
                            "com.example.shop.domainservice..",
                            "com.example.shop.ordering.domainservice..",
                            "com.example.shop.inventory.domainservice..")
                    .applicationServices(
                            "com.example.shop.application..",
                            "com.example.shop.ordering.application..",
                            "com.example.shop.inventory.application..",
                            "com.example.shop.inventory.api..")
                    .adapter("web", "com.example.shop.web..")
                    .adapter("infrastructure", "com.example.shop.infrastructure..")
                    // Bootstrap lắp ráp mọi vòng, nên nó không thuộc vòng nào.
                    .ignoreDependency(resideInAPackage("com.example.shop.bootstrap.."), alwaysTrue());

    @ArchTest
    static final ArchRule core_does_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage(CORE)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    // ----- Theo bounded context (case D4) -----

    @ArchTest
    static final ArchRule ordering_uses_inventory_only_through_its_api =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.ordering..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.inventory.domain..",
                            "com.example.shop.inventory.domainservice..",
                            "com.example.shop.inventory.application..");

    @ArchTest
    static final ArchRule inventory_does_not_know_ordering =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.inventory..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.example.shop.ordering..");

    @ArchTest
    static final ArchRule shared_kernel_depends_on_no_context =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.sharedkernel..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.ordering..", "com.example.shop.inventory..");

    // ----- Domain không có setter: chỉ có hành động nghiệp vụ (case D1) -----

    @ArchTest
    static final ArchRule domain_has_no_setters =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.sharedkernel..",
                            "com.example.shop.ordering.domain..",
                            "com.example.shop.inventory.domain..")
                    .should()
                    .haveNameStartingWith("set");

    /** Onion cho phép vòng ngoài thấy mọi vòng trong. Dự án này chặt hơn ở một điểm. */
    @ArchTest
    static final ArchRule web_does_not_call_repositories =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.web..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleNameEndingWith("Repository");

    @ArchTest
    static final ArchRule jpa_entities_stay_in_persistence =
            classes()
                    .that()
                    .areAnnotatedWith("jakarta.persistence.Entity")
                    .or()
                    .areAnnotatedWith("jakarta.persistence.Embeddable")
                    .should()
                    .resideInAPackage("com.example.shop.infrastructure.persistence..")
                    .andShould()
                    .bePackagePrivate();
}
