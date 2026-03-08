# Tradeoffs: WireMock vs Mockoon vs json-server

> Guia de vantagens e desvantagens para escolher a ferramenta de mock certa para cada contexto.

---

## Visão Geral Rápida

| Critério | WireMock | Mockoon | json-server |
|---|---|---|---|
| **Curva de aprendizado** | Alta | Baixa | Muito baixa |
| **Interface visual** | ❌ (só via código/API) | ✅ GUI nativa | ❌ |
| **Configuração** | JSON / Java / DSL | GUI ou JSON | JSON puro |
| **Protocolo** | HTTP/HTTPS | HTTP/HTTPS | HTTP/HTTPS |
| **Stateful mocking** | ✅ Avançado | ✅ Básico | ✅ Básico (CRUD) |
| **Integração CI/CD** | ✅ Excelente | ⚠️ Limitada | ⚠️ Limitada |
| **Ecossistema** | Java / JVM | Multiplataforma | Node.js |
| **Licença** | Apache 2.0 | MIT | MIT |

---

## WireMock

### O que é
Ferramenta de mock de APIs HTTP/HTTPS amplamente usada em ambientes Java/JVM. Pode ser executada como servidor standalone ou embutida diretamente nos testes como biblioteca.

### ✅ Vantagens

- **Integração nativa com Java/JUnit** — pode ser instanciado como `@Rule` ou `@Extension` direto nos testes, sem subir processo externo
- **Matching poderoso** — suporta match por URL, headers, body (JSON path, XPath, regex), query params e muito mais
- **Stateful mocking com Scenarios** — permite simular fluxos com múltiplos estados (ex: primeira chamada retorna 200, segunda retorna 404)
- **Record & Playback** — consegue gravar respostas reais e reproduzi-las nos testes
- **Fault injection** — simula timeouts, conexões resetadas, respostas corrompidas — essencial para testar resiliência
- **Templating dinâmico** — usa Handlebars para gerar respostas dinâmicas baseadas na requisição recebida
- **Suporte a HTTPS** — configurável com certificados customizados
- **Ampla adoção corporativa** — grande comunidade, documentação madura, muitos exemplos

### ❌ Desvantagens

- **Curva de aprendizado elevada** — configuração via JSON/DSL/Java exige conhecimento técnico
- **Sem interface visual** — tudo é feito via código ou arquivos de mapeamento; não amigável para QAs não-técnicos
- **Verboso para casos simples** — para um mock básico de CRUD, a configuração pode ser excessiva
- **Ecossistema primariamente Java** — apesar de ter versão standalone, o melhor aproveitamento é em projetos JVM
- **Consumo de recursos** — mais pesado que alternativas simples para uso local/dev

### 🎯 Quando usar

- Testes de integração e contrato em projetos **Java, Kotlin ou Scala**
- Pipelines de **CI/CD** que precisam de mocks confiáveis e controlados programaticamente
- Quando há necessidade de **simular falhas**, timeouts ou comportamentos de resiliência
- Times com maturidade técnica alta e necessidade de **mocks complexos e stateful**
- Projetos que usam **Spring Boot** (integra nativamente via `spring-cloud-contract`)

---

## Mockoon

### O que é
Ferramenta desktop multiplataforma com interface gráfica para criar e gerenciar ambientes de mock de APIs REST. Também disponível como CLI para uso em pipelines.

### ✅ Vantagens

- **Interface gráfica intuitiva** — ideal para QAs, analistas e desenvolvedores que preferem não escrever código
- **Setup em minutos** — instala e já está funcionando; sem dependências externas
- **Múltiplos ambientes** — permite gerenciar vários mocks simultaneamente em portas diferentes
- **Templating com Faker.js** — gera dados dinâmicos e realistas (nomes, emails, UUIDs, datas) diretamente nas respostas
- **Exportação para OpenAPI** — consegue exportar os mocks definidos como spec OpenAPI
- **CLI disponível** — `mockoon-cli` permite rodar os ambientes em servidores ou pipelines sem GUI
- **Proxy reverso** — pode encaminhar requisições para a API real quando o mock não cobre o endpoint
- **Gratuito e open source** — sem limitações de uso para a versão core

### ❌ Desvantagens

- **Matching menos poderoso** — comparado ao WireMock, tem menos opções de matching condicional e stateful
- **Não é nativo para CI/CD** — a CLI existe, mas a experiência não é tão fluida quanto soluções code-first
- **Sem integração programática** — não dá para controlar o Mockoon de dentro dos testes de forma nativa
- **Persistência via arquivo JSON** — o arquivo de configuração pode crescer e se tornar difícil de versionar em equipes grandes
- **Escalabilidade limitada** — não é a escolha ideal para ambientes com dezenas de serviços mockados e regras complexas
- **Funcionalidades avançadas pagas** — alguns recursos como cloud sync e colaboração em equipe são pagos (Mockoon Cloud)

### 🎯 Quando usar

- **Desenvolvimento local** — ideal para devs e QAs que querem subir um mock rapidamente sem escrever código
- Times onde **não-desenvolvedores** precisam criar ou manter mocks (QAs, analistas de negócio)
- **Frontend desacoplado** — quando o backend ainda não está pronto e o time de frontend precisa avançar
- **Prototipagem e demos** — mostrar fluxos de uma API antes de implementá-la
- Projetos menores com **baixa complexidade de regras de mock**

---

## json-server

### O que é
Biblioteca Node.js minimalista que sobe uma REST API completa e funcional a partir de um único arquivo `db.json`, em menos de 30 segundos.

### ✅ Vantagens

- **Extremamente simples** — um arquivo JSON + um comando e a API está no ar
- **CRUD completo automático** — gera `GET`, `POST`, `PUT`, `PATCH`, `DELETE` automaticamente para cada recurso no JSON
- **Filtros, paginação e ordenação** — suporta `?_page=1&_limit=10`, `?_sort=name&_order=asc` e filtros por campo sem nenhuma configuração adicional
- **Relacionamentos** — suporta `_embed` e `_expand` para simular joins entre recursos
- **Customizável via middleware** — permite adicionar lógica customizada com Express
- **Levíssimo** — quase zero overhead; perfeito para desenvolvimento local e scripts rápidos
- **Sem lock-in** — os dados são um JSON simples, portanto fáceis de versionar e compartilhar

### ❌ Desvantagens

- **Sem matching condicional** — não dá para retornar respostas diferentes com base em headers, body específico ou cenários
- **Sem stateful complexo** — o "state" é o próprio `db.json`, que é mutado pelas requisições; não suporta cenários orquestrados
- **Sem simulação de falhas** — não tem suporte nativo para timeouts, erros HTTP configuráveis por rota ou fault injection
- **Limitado a REST simples** — não suporta GraphQL, gRPC ou respostas mais elaboradas
- **Sem autenticação** — qualquer um pode chamar qualquer endpoint; é preciso adicionar middleware manualmente
- **Não é adequado para CI/CD robusto** — pela falta de controle programático e matching avançado
- **Projeto com manutenção reduzida** — menor atividade de manutenção nos últimos anos comparado às outras ferramentas

### 🎯 Quando usar

- **Prototipagem ultrarrápida** — quando você precisa de dados em minutos para validar uma ideia
- **Hackathons e MVPs** — velocidade acima de tudo, sem necessidade de configuração
- **Ensino e tutoriais** — excelente para exemplos didáticos de consumo de APIs REST
- **Frontends simples** — quando o frontend precisa apenas de operações CRUD básicas durante o desenvolvimento
- **Scripts e automações** — quando você precisa de uma "API temporária" para um script específico

---

## Comparativo de Tradeoffs por Cenário

| Cenário | Recomendação | Justificativa |
|---|---|---|
| Testes de integração Java/CI | **WireMock** | Controle programático, stateful, fault injection |
| Dev frontend desacoplado | **Mockoon** | GUI rápida, múltiplos ambientes, sem código |
| Prototipagem em 5 minutos | **json-server** | Zero configuração, CRUD automático |
| QA sem perfil técnico criando mocks | **Mockoon** | Interface visual intuitiva |
| Simular timeout / circuit breaker | **WireMock** | Único com fault injection nativo |
| Mock com dados falsos realistas | **Mockoon** | Integração com Faker.js |
| Projeto Node.js pequeno | **json-server** | Ecossistema natural, levíssimo |
| Microsserviços com contratos complexos | **WireMock** | Maturidade e poder de matching |

---

## Conclusão

Nenhuma ferramenta é universalmente melhor — a escolha depende do contexto:

- **WireMock** é o mais poderoso e robusto, mas exige investimento técnico. É a escolha certa para qualidade de software séria em ambientes Java com pipelines de CI/CD.
- **Mockoon** equilibra usabilidade e funcionalidade. É o ponto de entrada ideal para times mistos ou para desenvolvimento local ágil.
- **json-server** brilha na simplicidade extrema. Use quando a velocidade de setup é mais importante do que o controle fino do comportamento do mock.

> 💡 **Dica prática:** em projetos maduros, é comum usar as três ferramentas em camadas diferentes — `json-server` na prototipagem, `Mockoon` no desenvolvimento local da equipe, e `WireMock` nos testes automatizados de integração.