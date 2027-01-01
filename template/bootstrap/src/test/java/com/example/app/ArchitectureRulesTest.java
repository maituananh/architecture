package com.example.app;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Luật kiến trúc. Phạm luật thì build dừng. */
@AnalyzeClasses(
        packages = "com.example.app",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule core_does_not_use_frameworks =
            noClasses()
                    .that()
                    .resideInAnyPackage("com.example.app.domain..", "com.example.app.application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..");

    @ArchTest
    static final ArchRule core_does_not_know_adapters =
            noClasses()
                    .that()
                    .resideInAnyPackage("com.example.app.domain..", "com.example.app.application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.app.adapter..", "com.example.app.bootstrap..");

    @ArchTest
    static final ArchRule adapters_do_not_see_each_other =
            slices().matching("com.example.app.adapter.(*)..").should().notDependOnEachOther();

    /** Controller chỉ được gọi cửa vào, không đi tắt xuống cửa ra. */
    @ArchTest
    static final ArchRule web_uses_only_the_input_ports =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.app.adapter.web..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.example.app.application.port.out..");

    @ArchTest
    static final ArchRule jpa_entities_stay_in_persistence =
            classes()
                    .that()
                    .areAnnotatedWith("jakarta.persistence.Entity")
                    .should()
                    .resideInAPackage("..adapter.persistence..")
                    .andShould()
                    .bePackagePrivate();
}
