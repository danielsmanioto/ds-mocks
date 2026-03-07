package br.com.dsmocks.wiremock;

import br.com.dsmocks.wiremock.model.ViaCepResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes de integração do {@link ViaCepClient} utilizando WireMock para simular a API ViaCEP.
 *
 * <p>O WireMock sobe um servidor HTTP embutido em uma porta aleatória para cada execução,
 * garantindo isolamento e sem conflito de portas em ambientes de CI/CD.
 */
@DisplayName("ViaCepClient — Testes com WireMock")
class ViaCepClientTest {

    private static final String CEP_SAO_PAULO = "01001-000";
    private static final String CEP_RIO = "20040-020";
    private static final String CEP_INVALIDO = "00000-000";

    private static final String RESPONSE_SAO_PAULO = """
            {
              "cep": "01001-000",
              "logradouro": "Praça da Sé",
              "complemento": "lado ímpar",
              "bairro": "Sé",
              "localidade": "São Paulo",
              "uf": "SP",
              "ibge": "3550308",
              "gia": "1004",
              "ddd": "11",
              "siafi": "7107"
            }
            """;

    private static final String RESPONSE_RIO = """
            {
              "cep": "20040-020",
              "logradouro": "Avenida Rio Branco",
              "complemento": "",
              "bairro": "Centro",
              "localidade": "Rio de Janeiro",
              "uf": "RJ",
              "ibge": "3304557",
              "gia": "",
              "ddd": "21",
              "siafi": "6001"
            }
            """;

    private static final String RESPONSE_ERRO = """
            {
              "erro": true
            }
            """;

    private WireMockServer wireMockServer;
    private ViaCepClient client;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());

        client = new ViaCepClient("http://localhost:" + wireMockServer.port());
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    @DisplayName("Deve retornar endereço de São Paulo para o CEP 01001-000")
    void deveBuscarEnderecoPorCepValido() {
        stubFor(get(urlEqualTo("/ws/" + CEP_SAO_PAULO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(RESPONSE_SAO_PAULO)));

        Optional<ViaCepResponse> result = client.buscarEndereco(CEP_SAO_PAULO);

        assertThat(result).isPresent();
        assertThat(result.get().getCep()).isEqualTo("01001-000");
        assertThat(result.get().getLogradouro()).isEqualTo("Praça da Sé");
        assertThat(result.get().getLocalidade()).isEqualTo("São Paulo");
        assertThat(result.get().getUf()).isEqualTo("SP");
        assertThat(result.get().getDdd()).isEqualTo("11");
        assertThat(result.get().isErro()).isFalse();
    }

    @Test
    @DisplayName("Deve retornar endereço do Rio de Janeiro para o CEP 20040-020")
    void deveBuscarEnderecoPorCepValidoRio() {
        stubFor(get(urlEqualTo("/ws/" + CEP_RIO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(RESPONSE_RIO)));

        Optional<ViaCepResponse> result = client.buscarEndereco(CEP_RIO);

        assertThat(result).isPresent();
        assertThat(result.get().getCep()).isEqualTo("20040-020");
        assertThat(result.get().getLocalidade()).isEqualTo("Rio de Janeiro");
        assertThat(result.get().getUf()).isEqualTo("RJ");
        assertThat(result.get().getDdd()).isEqualTo("21");
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando o CEP não for encontrado")
    void deveRetornarVazioParaCepInvalido() {
        stubFor(get(urlEqualTo("/ws/" + CEP_INVALIDO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(RESPONSE_ERRO)));

        Optional<ViaCepResponse> result = client.buscarEndereco(CEP_INVALIDO);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve lançar RuntimeException quando o serviço retornar 503")
    void deveLancarExcecaoQuandoServicoRetornar503() {
        stubFor(get(urlEqualTo("/ws/" + CEP_SAO_PAULO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(503)
                        .withBody("Service Unavailable")));

        assertThatThrownBy(() -> client.buscarEndereco(CEP_SAO_PAULO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("503");
    }

    @Test
    @DisplayName("Deve verificar que a requisição foi feita exatamente uma vez")
    void deveVerificarQueRequisicaoFoiFeita() {
        stubFor(get(urlEqualTo("/ws/" + CEP_SAO_PAULO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(RESPONSE_SAO_PAULO)));

        client.buscarEndereco(CEP_SAO_PAULO);

        verify(exactly(1), getRequestedFor(urlEqualTo("/ws/" + CEP_SAO_PAULO + "/json/")));
    }

    @Test
    @DisplayName("Deve simular latência de rede e ainda retornar resposta válida")
    void deveSimularLatencia() {
        stubFor(get(urlEqualTo("/ws/" + CEP_SAO_PAULO + "/json/"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(RESPONSE_SAO_PAULO)
                        .withFixedDelay(200)));

        long inicio = System.currentTimeMillis();
        Optional<ViaCepResponse> result = client.buscarEndereco(CEP_SAO_PAULO);
        long duracao = System.currentTimeMillis() - inicio;

        assertThat(result).isPresent();
        assertThat(duracao).isGreaterThanOrEqualTo(200L);
    }
}
