package com.example.shop;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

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

    private static final String[] CORE = {
        "com.example.shop.domain..", "com.example.shop.application.."
    };

    /** Bốn vòng: phụ thuộc chỉ đi từ ngoài vào trong. */
    @ArchTest
    static final ArchRule dependencies_point_inwards =
            onionArchitecture()
                    .domainModels("com.example.shop.domain.model..")
                    .domainServices("com.example.shop.domain.service..")
                    .applicationServices("com.example.shop.application..")
                    .adapter("web", "com.example.shop.web..")
                    .adapter("cli", "com.example.shop.cli..")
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
