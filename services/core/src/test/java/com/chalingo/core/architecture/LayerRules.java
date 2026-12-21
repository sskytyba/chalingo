package com.chalingo.core.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;
import java.util.List;

/** Dependency direction inside a context, ADR 0009. */
final class LayerRules {

    private LayerRules() {}

    /** infra → app → domain, domain does not know about Spring. */
    static List<ArchRule> clean(String module) {
        return List.of(
                forbid(module, "domain", module + ".app..", module + ".infra..", "org.springframework.."),
                forbid(module, "app", module + ".infra.."));
    }

    /** handler → service → repo, no skipping a layer. */
    static List<ArchRule> layered(String module) {
        return List.of(
                forbid(module, "handler", module + ".repo.."),
                forbid(module, "service", module + ".handler.."),
                forbid(module, "repo", module + ".service..", module + ".handler.."));
    }

    private static ArchRule forbid(String module, String layer, String... targets) {
        return noClasses()
                .that().resideInAPackage(module + "." + layer + "..")
                .should().dependOnClassesThat().resideInAnyPackage(targets)
                // The skeleton is empty: layer classes arrive with the first feature.
                .allowEmptyShould(true);
    }
}
