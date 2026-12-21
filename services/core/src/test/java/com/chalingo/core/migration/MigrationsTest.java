package com.chalingo.core.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Every migration in db/migration has a down file with the same name in db/down (test resources). */
@Tag("integration")
@Testcontainers
class MigrationsTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.6-alpine");

    private final DriverManagerDataSource dataSource = new DriverManagerDataSource(
            POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    private final JdbcClient jdbc = JdbcClient.create(dataSource);
    private final Flyway flyway = Flyway.configure().dataSource(dataSource).load();

    @Test
    void migrationsApplyOnceAndRollBackCompletely() {
        assertThat(flyway.migrate().migrationsExecuted).isPositive();
        assertThat(schemas()).containsExactly("billing", "challenges", "judging", "moderation", "notifications", "participation", "rewards");
        assertThat(tables()).contains("public.event_publication");

        assertThat(flyway.migrate().migrationsExecuted).isZero();

        for (MigrationInfo migration : List.of(flyway.info().applied()).reversed()) {
            new ResourceDatabasePopulator(new ClassPathResource("db/down/" + migration.getScript()))
                    .execute(dataSource);
        }
        assertThat(schemas()).isEmpty();
        assertThat(tables()).containsExactly("public.flyway_schema_history");
    }

    private List<String> schemas() {
        return jdbc.sql("""
                        SELECT schema_name FROM information_schema.schemata
                        WHERE schema_name NOT IN ('public', 'information_schema') AND schema_name NOT LIKE 'pg\\_%'
                        ORDER BY schema_name""")
                .query(String.class).list();
    }

    private List<String> tables() {
        return jdbc.sql("""
                        SELECT table_schema || '.' || table_name FROM information_schema.tables
                        WHERE table_schema NOT IN ('pg_catalog', 'information_schema')
                        ORDER BY 1""")
                .query(String.class).list();
    }
}
