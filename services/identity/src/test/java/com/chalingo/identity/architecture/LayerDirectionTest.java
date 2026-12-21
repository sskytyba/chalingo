package com.chalingo.identity.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** handler → service → repo, ADR 0009. Run by `make lint`. */
@Tag("architecture")
class LayerDirectionTest {

    private static final String IDENTITY = "com.chalingo.identity";

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(IDENTITY);

    @Test
    void handlerDoesNotSkipService() {
        forbid("handler", "repo");
    }

    @Test
    void serviceDoesNotDependOnHandler() {
        forbid("service", "handler");
    }

    @Test
    void repoDependsOnNoUpperLayer() {
        forbid("repo", "service");
        forbid("repo", "handler");
    }

    private void forbid(String layer, String target) {
        noClasses()
                .that().resideInAPackage(IDENTITY + "." + layer + "..")
                .should().dependOnClassesThat().resideInAPackage(IDENTITY + "." + target + "..")
                // The skeleton is empty: layer classes arrive with the first feature.
                .allowEmptyShould(true)
                .check(classes);
    }
}
