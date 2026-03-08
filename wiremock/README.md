# 🔵 WireMock — Mock da API ViaCEP

> Sub-projeto utilizando **WireMock** para simular a API ViaCEP em testes Java (JUnit 5).

---

## O que é o WireMock?

[WireMock](https://wiremock.org) é uma ferramenta Java para stubbing e mocking de serviços HTTP.  
É amplamente utilizada em testes de integração onde é necessário isolar dependências externas.

---

## Estrutura

```
wiremock/
├── README.md
├── pom.xml
└── src/
    ├── main/
    │   └── java/br/com/dsmocks/wiremock/
    │       ├── ViaCepClient.java          ← cliente HTTP da API ViaCEP
    │       └── model/
    │           └── ViaCepResponse.java    ← POJO da resposta
    └── test/
        └── java/br/com/dsmocks/wiremock/
            └── ViaCepClientTest.java      ← testes com WireMock
```

---

## Pré-requisitos

- Java 17+
- Maven 3.8+

---

## Executando os Testes

```bash
# A partir do diretório wiremock/
mvn test
```

---

## O que é Testado

| Teste | Cenário | Resultado Esperado |
|-------|---------|-------------------|
| `deveBuscarEnderecoPorCepValido` | CEP `01001-000` | Objeto com dados de São Paulo |
| `deveBuscarEnderecoPorCepValidoRio` | CEP `20040-020` | Objeto com dados do Rio de Janeiro |
| `deveRetornarVazioParaCepInvalido` | CEP `00000-000` | `Optional.empty()` |
| `deveLancarExcecaoQuandoServicoRetornar503` | Status 503 | `RuntimeException` |
| `deveVerificarQueRequisicaoFoiFeita` | CEP `01001-000` | Verifica chamada HTTP |

---

## Como o WireMock Funciona

O WireMock sobe um **servidor HTTP embutido** durante os testes (`WireMockServer`).  
O cliente (`ViaCepClient`) é configurado para apontar para `localhost:porta_do_wiremock`  
em vez da URL real da ViaCEP.

```java
// Configura o stub para retornar uma resposta simulada
stubFor(get(urlEqualTo("/ws/01001-000/json/"))
    .willReturn(aResponse()
        .withStatus(200)
        .withHeader("Content-Type", "application/json")
        .withBody(RESPONSE_SP)));

// Executa o código sob teste
Optional<ViaCepResponse> result = client.buscarEndereco("01001-000");

// Verifica a resposta
assertThat(result).isPresent();
assertThat(result.get().getLocalidade()).isEqualTo("São Paulo");
```

---

## Usando WireMock como Servidor Standalone

```bash
# Baixar o JAR standalone
curl -o wiremock-standalone.jar \
  https://repo1.maven.org/maven2/org/wiremock/wiremock-standalone/3.10.0/wiremock-standalone-3.10.0.jar

# Iniciar o servidor na porta 3003
java -jar wiremock-standalone.jar --port 3003

# Criar stub via API REST do WireMock
curl -X POST http://localhost:3003/__admin/mappings \
  -H "Content-Type: application/json" \
  -d '{
    "request": { "method": "GET", "url": "/ws/01001-000/json/" },
    "response": {
      "status": 200,
      "headers": { "Content-Type": "application/json" },
      "jsonBody": {
        "cep": "01001-000",
        "logradouro": "Praça da Sé",
        "localidade": "São Paulo",
        "uf": "SP"
      }
    }
  }'
```

## Execução com Docker Compose + Testcontainers + Cucumber

Este subprojeto fornece um único `docker-compose.yml` que sobe um container do WireMock
com os stubs (mappings) já preparados em `wiremock-config/`.

- Para subir manualmente (útil para desenvolvimento):

```bash
cd wiremock
docker compose up -d
# o WireMock ficará disponível em http://localhost:8080
```

- Para executar os testes integrados (o teste `RunCucumberWithCompose` inicia o
  `docker-compose.yml` via Testcontainers e executa as features Cucumber):

```bash
cd wiremock
mvn -DskipTests=false test -DtrimStackTrace=false
```

Observações:
- Se desejar controlar manualmente a URL base usada pelo cliente nos testes,
  exporte `VIACEP_BASE_URL` ou passe `-Dviacep.base.url=http://host:porta`.
- O teste já mapeia as features em `src/test/resources/features` e usa as step
  definitions em `src/test/java/.../cucumber`.


---

## Referências

- [Documentação WireMock](https://wiremock.org/docs/)
- [WireMock com JUnit 5](https://wiremock.org/docs/junit-jupiter/)
- [ViaCEP API](https://viacep.com.br)
