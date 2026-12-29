package com.example.shop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Những gì ranh giới module không tự chặn được.
 *
 * <p>Bootstrap thấy mọi module, nên đặt test ở đây. Các module khác được nạp dưới dạng jar, vì vậy
 * không được loại jar khỏi việc phân tích.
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
        "com.example.shop.loyalty..",
        "com.example.shop.notification..",
        "com.example.shop.reporting..",
        "com.example.shop.application.."
    };

    // ----- Ranh giới giữa các bounded context (case D4) -----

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

    // ----- Domain không có setter: chỉ có hành động nghiệp vụ (case D1) -----

    @ArchTest
    static final ArchRule domain_has_no_setters =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.sharedkernel..",
                            "com.example.shop.ordering.domain..",
                            "com.example.shop.inventory.domain..",
                            "com.example.shop.loyalty.domain..")
                    .should()
                    .haveNameStartingWith("set");

    @ArchTest
    static final ArchRule shared_kernel_depends_on_no_context =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.sharedkernel..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.ordering..",
                            "com.example.shop.inventory..",
                            "com.example.shop.loyalty..");

    @ArchTest
    static final ArchRule core_does_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage(CORE)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    @ArchTest
    static final ArchRule core_does_not_know_adapters =
            noClasses()
                    .that()
                    .resideInAnyPackage(CORE)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.adapter..", "com.example.shop.bootstrap..");

    @ArchTest
    static final ArchRule adapters_do_not_see_each_other =
            slices().matching("com.example.shop.adapter.(*)..").should().notDependOnEachOther();

    // ----- Gửi email chỉ biết bản công khai của sự kiện (case D26) -----

    @ArchTest
    static final ArchRule ordering_does_not_know_who_listens =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.ordering..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.notification..", "com.example.shop.loyalty..");

    // ----- Điểm thưởng nghe Ordering, không nhìn vào bên trong (case D28) -----

    @ArchTest
    static final ArchRule loyalty_knows_ordering_only_through_its_notices =
            noClasses()
                    .that()
                    .resideInAnyPackage(
                            "com.example.shop.loyalty..",
                            "com.example.shop.adapter.persistence.loyalty..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.ordering.domain..",
                            "com.example.shop.ordering.application..",
                            "com.example.shop.inventory..");

    @ArchTest
    static final ArchRule email_side_does_not_see_the_ordering_model =
            noClasses()
                    .that()
                    .resideInAnyPackage(
                            "com.example.shop.notification..",
                            "com.example.shop.adapter.event..",
                            "com.example.shop.adapter.email..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.ordering.domain..",
                            "com.example.shop.ordering.application..");

    @ArchTest
    static final ArchRule integration_events_carry_only_plain_values =
            classes()
                    .that()
                    .resideInAPackage("com.example.shop.ordering.api..")
                    .should()
                    .onlyDependOnClassesThat()
                    .resideInAnyPackage("java..", "com.example.shop.ordering.api..");

    // ----- Lớp chống nhiễm (case D18) và đường đọc riêng (case D19) -----

    @ArchTest
    static final ArchRule legacy_pay_words_stay_in_their_package =
            classes()
                    .that()
                    .resideInAPackage("com.example.shop.adapter.payment.legacy..")
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAPackage("com.example.shop.adapter.payment.legacy..");

    @ArchTest
    static final ArchRule reporting_uses_no_domain_model =
            noClasses()
                    .that()
                    .resideInAnyPackage(
                            "com.example.shop.reporting..",
                            "com.example.shop.adapter.persistence.reporting..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.ordering..", "com.example.shop.inventory..");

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
