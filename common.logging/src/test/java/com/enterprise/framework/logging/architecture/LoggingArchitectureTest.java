package com.enterprise.framework.logging.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

/**
 * ArchUnit rules enforcing logging module boundaries.
 */
@AnalyzeClasses(packages = "com.enterprise.framework.logging", importOptions = ImportOption.DoNotIncludeTests.class)
class LoggingArchitectureTest {

    @ArchTest
    static final ArchRule CONFIG_CLASSES_RESIDE_IN_CONFIG_PACKAGE =
            classes().that().haveSimpleNameEndingWith("AutoConfiguration")
                    .should().resideInAPackage("..config..");
}
