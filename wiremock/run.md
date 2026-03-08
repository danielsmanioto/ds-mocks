# Como executar o subprojeto `wiremock`

Este documento reúne comandos rápidos para subir o WireMock localmente (via Docker Compose)
e para executar os testes de integração que usam Testcontainers + Cucumber.

Pré-requisitos
- Docker (daemon em execução) e `docker compose` disponível
- Java 17+
- Maven

1) Subir o WireMock localmente (modo desenvolvimento)

```bash
cd wiremock
docker compose up -d
docker compose ps
# testar health
curl http://localhost:8080/__admin/health
# testar um mapping
curl http://localhost:8080/ws/01001-000/json/
```

Parar e remover:

```bash
cd wiremock
docker compose down
```

2) Executar a suíte de testes (inclui unit e integration)

```bash
cd wiremock
mvn test
```

3) Executar apenas o runner que sobe o `docker-compose.yml` via Testcontainers
   e executa as features Cucumber (classe: `RunCucumberWithCompose`)

```bash
cd wiremock
mvn -Dtest=RunCucumberWithCompose test
```

Notas e dicas
- O teste `RunCucumberWithCompose` usa `DockerComposeContainer` do Testcontainers
  para garantir que o compose suba durante a execução dos testes e para obter a
  porta real do serviço.
- Se quiser apontar o cliente para outra URL nos testes, passe:

```bash
mvn test -Dviacep.base.url=http://host:porta
```

- Logs do WireMock (quando iniciado manualmente):

```bash
cd wiremock
docker compose logs -f wiremock
```

- Se houver falha ao subir via Testcontainers, verifique se o Docker está ativo e
  se `docker compose` funciona manualmente.

Arquivos relevantes
- [docker-compose.yml](docker-compose.yml)
- [wiremock-config/mappings](wiremock-config/mappings) — stubs montados no container
- [src/test/java/br/com/dsmocks/wiremock/RunCucumberWithCompose.java](src/test/java/br/com/dsmocks/wiremock/RunCucumberWithCompose.java)
- [src/test/resources/features](src/test/resources/features)

Se quiser, eu posso executar `mvn -Dtest=RunCucumberWithCompose test` aqui e trazer o log/resultados dos testes.
