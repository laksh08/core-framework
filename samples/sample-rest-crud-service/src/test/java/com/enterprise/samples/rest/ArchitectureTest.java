package com.enterprise.samples.rest;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;

/**
 * Architecture tests for the sample REST CRUD service.
 */
class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter().importPackages("com.enterprise.samples.rest");

    @Test
    void controllersResideInApiPackage() {
        ArchRuleDefinition.classes()
                .that().areAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .should().resideInAPackage("..api..")
                .check(classes);
    }

    @Test
    void servicesResideInServicePackage() {
        ArchRuleDefinition.classes()
                .that().haveSimpleNameEndingWith("Service")
                .should().resideInAPackage("..service..")
                .check(classes);
    }
}
