.PHONY: help dev-up dev-down up down run test verify db-shell

DB_CONTAINER ?= ms-fiapx-video-api-local-db

psql = set -a && . ./.env && set +a && \
	docker exec -it $(DB_CONTAINER) psql -U "$$POSTGRES_USER" -d "$$POSTGRES_DB"

help:
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F':.*## ' '{printf "  %-22s %s\n", $$1, $$2}'

dev-up: ## Sobe o Postgres (compose.db.yaml)
	@docker compose -f compose.db.yaml up -d --wait

dev-down: ## Derruba o ambiente local
	@docker compose -f compose.db.yaml down

up: ## Sobe o ambiente completo (Postgres + aplicação) via compose.yaml
	@docker compose up -d --build --wait

down: ## Derruba o ambiente completo
	@docker compose down

run: ## Roda a aplicação localmente
	@./mvnw spring-boot:run

test: ## Roda os testes unitários
	@./mvnw test

verify: ## Roda os testes e o gate de cobertura
	@./mvnw verify

db-shell: ## Abre o psql no banco local
	@$(psql)
