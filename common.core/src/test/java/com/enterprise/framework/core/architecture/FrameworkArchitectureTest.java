package com.enterprise.framework.core.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;

/**
 * ArchUnit rules enforcing enterprise framework core module boundaries.
 */
class FrameworkArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter().importPackages("com.enterprise.framework.core");

    @Test
    void coreMustNotDependOnTransportModules() {
        ArchRuleDefinition.noClasses()
                .that().resideInAPackage("com.enterprise.framework.core..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.enterprise.framework.rest..",
                        "com.enterprise.framework.soap.."
                )
                .check(classes);
    }

    @Test
    void exceptionsResideInExceptionPackage() {
        ArchRuleDefinition.classes()
                .that().haveSimpleNameEndingWith("Exception")
                .should().resideInAPackage("..exception..")
                .check(classes);
    }
}
