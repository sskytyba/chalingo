package com.chalingo.core.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.chalingo.core.CoreApplication;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.modulith.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

/** Boundaries of the real core modules. Run by `make lint`. */
@Tag("architecture")
class ModuleBoundariesTest {

    private static final String CORE = "com.chalingo.core";

    /** Allowed dependencies from docs/architecture-map.md. */
    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "challenges", Set.of("shared"),
            "participation", Set.of("shared", "challenges::api"),
            "judging", Set.of("shared"),
            "rewards", Set.of("shared"),
            "notifications", Set.of("shared"),
            "moderation", Set.of("shared"),
            "billing", Set.of("shared"),
            "shared", Set.of());

    private final ApplicationModules modules = ApplicationModules.of(CoreApplication.class);
    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(CORE);

    @Test
    void modulesDoNotViolateBoundaries() {
        modules.verify();
    }

    @Test
    void everyModuleDeclaresExactlyTheAllowedDependencies() throws ClassNotFoundException {
        assertThat(modules.stream().map(module -> module.getIdentifier().toString()))
                .containsExactlyInAnyOrderElementsOf(ALLOWED.keySet());

        for (var entry : ALLOWED.entrySet()) {
            var annotation = Class.forName(CORE + "." + entry.getKey() + ".package-info")
                    .getAnnotation(ApplicationModule.class);
            assertThat(annotation).as(entry.getKey()).isNotNull();
            assertThat(annotation.allowedDependencies())
                    .as(entry.getKey())
                    .containsExactlyInAnyOrderElementsOf(entry.getValue());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"participation", "judging"})
    void cleanModulesDependOnlyInwards(String module) {
        LayerRules.clean(CORE + "." + module).forEach(rule -> rule.check(classes));
    }

    @ParameterizedTest
    @ValueSource(strings = {"challenges", "rewards", "notifications", "moderation", "billing"})
    void layeredModulesDependOnlyDownwards(String module) {
        LayerRules.layered(CORE + "." + module).forEach(rule -> rule.check(classes));
    }
}
