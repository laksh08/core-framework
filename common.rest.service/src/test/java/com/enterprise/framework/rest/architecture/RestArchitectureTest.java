package com.enterprise.framework.rest.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit rules enforcing REST module boundaries.
 */
@AnalyzeClasses(packages = "com.enterprise.framework.rest", importOptions = ImportOption.DoNotIncludeTests.class)
class RestArchitectureTest {

    @ArchTest
    static final ArchRule REST_MUST_NOT_DEPEND_ON_SOAP =
            noClasses().that().resideInAPackage("..rest..")
                    .should().dependOnClassesThat().resideInAPackage("..soap..");
}
