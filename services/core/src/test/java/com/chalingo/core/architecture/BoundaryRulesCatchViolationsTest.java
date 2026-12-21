package com.chalingo.core.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Proves on deliberate violations in `com.chalingo.fixtures` that the rules actually fire. */
@Tag("architecture")
class BoundaryRulesCatchViolationsTest {

    private static final String FIXTURES = "com.chalingo.fixtures";

    private final JavaClasses classes = new ClassFileImporter().importPackages(FIXTURES);

    @Test
    void importOfAnotherContextIsCaught() {
        ImportOption everything = location -> true;
        var violations = ApplicationModules.of(FIXTURES, everything).detectViolations();

        assertThat(violations.getMessages())
                .anySatisfy(message -> assertThat(message).contains("rewards").contains("participation"));
    }

    @Test
    void domainDependingOnInfraIsCaught() {
        assertThat(violations(LayerRules.clean(FIXTURES + ".participation")))
                .anySatisfy(message -> assertThat(message).contains("DomainUsesInfra").contains("InfraType"));
    }

    @Test
    void repoDependingOnHandlerIsCaught() {
        assertThat(violations(LayerRules.layered(FIXTURES + ".rewards")))
                .anySatisfy(message -> assertThat(message).contains("RepoUsesHandler").contains("HandlerType"));
    }

    private List<String> violations(List<ArchRule> rules) {
        return rules.stream()
                .flatMap(rule -> rule.evaluate(classes).getFailureReport().getDetails().stream())
                .toList();
    }
}
