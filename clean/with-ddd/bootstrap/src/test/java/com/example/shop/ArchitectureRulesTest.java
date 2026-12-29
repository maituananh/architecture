package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Những gì ranh giới module không tự chặn được.
 *
 * <p>Ở đây có hai cách chia chồng lên nhau: theo vòng của Clean, và theo bounded context của DDD.
 *
 * <p>Mỗi luật dưới đây giữ cho COUPLING (độ dính giữa các phần) thấp và đi một chiều. COHESION (những thứ
 * thay đổi cùng nhau thì ở cùng chỗ) đến từ việc chia package theo context trước, theo lớp sau: đó là
 * SEPARATION OF CONCERNS.
 */
@AnalyzeClasses(
        packages = "com.example.shop",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    private static final String[] ENTITIES = {
        "com.example.shop.sharedkernel..",
        "com.example.shop.ordering.domain..",
        "com.example.shop.inventory.domain.."
    };

    private static final String[] USE_CASES = {
        "com.example.shop.application..",
        "com.example.shop.ordering.application..",
        "com.example.shop.inventory.application..",
        "com.example.shop.inventory.api.."
    };

    private static final String[] OUTER_RINGS = {
        "com.example.shop.adapters..", "com.example.shop.bootstrap.."
    };

    // ----- Theo vòng của Clean -----

    @ArchTest
    static final ArchRule entities_know_no_outer_ring =
            noClasses()
                    .that()
                    .resideInAnyPackage(ENTITIES)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(USE_CASES)
                    .orShould()
                    .dependOnClassesThat()
                    .resideInAnyPackage(OUTER_RINGS);

    @ArchTest
    static final ArchRule use_cases_know_no_outer_ring =
            noClasses()
                    .that()
                    .resideInAnyPackage(USE_CASES)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(OUTER_RINGS);

    @ArchTest
    static final ArchRule entities_do_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage(ENTITIES)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    @ArchTest
    static final ArchRule use_cases_do_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage(USE_CASES)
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

    // ----- Entity không có setter: chỉ có hành động nghiệp vụ (case D1) -----

    @ArchTest
    static final ArchRule entities_have_no_setters =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAnyPackage(ENTITIES)
                    .should()
                    .haveNameStartingWith("set");

    // ----- Phần web -----

    @ArchTest
    static final ArchRule web_does_not_call_gateways =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.adapters.web..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleNameEndingWith("Gateway");

    @ArchTest
    static final ArchRule web_does_not_know_other_adapters =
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
