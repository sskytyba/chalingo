-include .env

# core and identity build in parallel. Test logs are in target/surefire-reports.
MVN := ./mvnw -B -ntp -T 2 -Dmaven.test.redirectTestOutputToFile=true
PNPM := corepack pnpm
# Independent parts run at the same time.
PARALLEL = @$(MAKE) --no-print-directory -j4

export NEXT_TELEMETRY_DISABLED := 1
export REDOCLY_TELEMETRY := off

# Testcontainers does not read the docker context, so the Rancher Desktop socket is set here.
# Your own values can go in .env, see .env.example.
RANCHER_SOCKET := $(wildcard $(HOME)/.rd/docker.sock)
ifneq ($(RANCHER_SOCKET),)
ifeq ($(strip $(DOCKER_HOST)),)
DOCKER_HOST := unix://$(RANCHER_SOCKET)
endif
ifeq ($(strip $(TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE)),)
TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE := /var/run/docker.sock
endif
endif

.PHONY: dev dev-infra dev-core dev-identity dev-web dev-mcp down \
	test test-unit test-integration test-java test-java-unit test-web test-mcp test-ios \
	lint lint-java lint-web lint-mcp lint-contracts ci

## Run. Ctrl+C stops the apps, `make down` stops the containers.

dev: dev-infra node_modules/.modules.yaml
	$(PARALLEL) dev-core dev-identity dev-web dev-mcp

dev-infra:
	@test -f .env || { echo "No .env. Run: cp .env.example .env and fill in POSTGRES_PASSWORD." >&2; exit 1; }
	docker compose up -d --wait

dev-core dev-identity: export POSTGRES_PASSWORD := $(POSTGRES_PASSWORD)
dev-core dev-identity: dev-%:
	./mvnw -q -pl services/$* spring-boot:run

dev-web dev-mcp: dev-%:
	$(PNPM) --filter $* dev

down:
	docker compose down

## Tests

# All tests except iOS: unit and integration.
test: node_modules/.modules.yaml
	$(PARALLEL) test-java test-web test-mcp

# Without Docker.
test-unit: node_modules/.modules.yaml
	$(PARALLEL) test-java-unit test-web test-mcp

test-java-unit:
	$(MVN) test

# Do not export an empty variable: Testcontainers would treat it as an address.
ifneq ($(strip $(DOCKER_HOST)),)
test-java test-integration: export DOCKER_HOST := $(DOCKER_HOST)
endif
ifneq ($(strip $(TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE)),)
test-java test-integration: export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE := $(TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE)
endif

test-java:
	$(MVN) verify -DexcludedGroups=

test-integration:
	$(MVN) test -Dgroups=integration -DexcludedGroups=

test-web test-mcp: test-%: node_modules/.modules.yaml
	$(PNPM) --filter $* test

# Not part of `make test`: needs Xcode and a simulator.
test-ios:
	apps/ios/test.sh

## Checks

lint: node_modules/.modules.yaml
	$(PARALLEL) lint-java lint-web lint-mcp lint-contracts

# Imports between contexts and layer direction.
lint-java:
	$(MVN) -q test -Dgroups=architecture

lint-web lint-mcp: lint-%: node_modules/.modules.yaml
	$(PNPM) --filter $* typecheck

lint-contracts: node_modules/.modules.yaml
	$(PNPM) --filter contracts lint

# Sequential: lint and test share the target and .next folders.
ci:
	@$(MAKE) --no-print-directory lint
	@$(MAKE) --no-print-directory test

node_modules/.modules.yaml: pnpm-lock.yaml pnpm-workspace.yaml package.json apps/web/package.json services/mcp/package.json contracts/package.json
	$(PNPM) install --frozen-lockfile
	@touch $@
