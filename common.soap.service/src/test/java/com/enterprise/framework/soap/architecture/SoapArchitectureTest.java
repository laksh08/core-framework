package com.enterprise.framework.soap.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * ArchUnit rules enforcing SOAP module boundaries.
 */
@AnalyzeClasses(packages = "com.enterprise.framework.soap", importOptions = ImportOption.DoNotIncludeTests.class)
class SoapArchitectureTest {

    @ArchTest
    static final ArchRule SOAP_MUST_NOT_DEPEND_ON_REST =
            noClasses().that().resideInAPackage("..soap..")
                    .should().dependOnClassesThat().resideInAPackage("..rest..");
}
