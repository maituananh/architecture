package com.example.workbook;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Người đọc mở đúng một thư mục là hiểu cả bài, nên bài nào cần Money thì tự có Money của mình. */
@AnalyzeClasses(packages = "com.example.workbook", importOptions = DoNotIncludeTests.class)
class ExercisesStandAloneTest {

    @ArchTest
    static final ArchRule exercises_do_not_use_each_other =
            slices().matching("com.example.workbook.(*)..").should().notDependOnEachOther()
                    .as("Mỗi bài đứng một mình: package của bài này không dùng class của bài khác");
}
