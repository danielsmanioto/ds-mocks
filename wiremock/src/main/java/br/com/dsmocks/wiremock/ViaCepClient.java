package br.com.dsmocks.wiremock;

import br.com.dsmocks.wiremock.model.ViaCepResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

/**
 * Cliente HTTP para a API ViaCEP.
 *
 * <p>Consulta o endpoint {@code GET /ws/{cep}/json/} e retorna os dados de endereço
 * correspondentes ao CEP informado.
 *
 * <p>A URL base é configurável, permitindo apontar para um servidor mock durante os testes.
 */
public class ViaCepClient {

    private static final Logger log = LoggerFactory.getLogger(ViaCepClient.class);

    private static final String DEFAULT_BASE_URL = "https://viacep.com.br";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    /** Cria um cliente apontando para a URL de produção da ViaCEP. */
    public ViaCepClient() {
        this(DEFAULT_BASE_URL);
    }

    /**
     * Cria um cliente com URL base customizada.
     *
     * @param baseUrl URL base do servidor (ex.: {@code http://localhost:8080})
     */
    public ViaCepClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(DEFAULT_TIMEOUT)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Busca os dados de endereço para o CEP informado.
     *
     * @param cep CEP no formato {@code NNNNN-NNN} ou {@code NNNNNNNN}
     * @return {@link Optional} com os dados do endereço, ou {@link Optional#empty()} se o CEP
     *         não for encontrado
     * @throws RuntimeException se ocorrer erro de comunicação ou resposta inesperada da API
     */
    public Optional<ViaCepResponse> buscarEndereco(String cep) {
        String url = baseUrl + "/ws/" + cep + "/json/";
        log.info("Consultando ViaCEP: {}", url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(DEFAULT_TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("ViaCEP retornou status {}: {}", response.statusCode(), response.body());
                throw new RuntimeException("ViaCEP retornou status HTTP inesperado: " + response.statusCode());
            }

            ViaCepResponse viaCepResponse = objectMapper.readValue(response.body(), ViaCepResponse.class);

            if (viaCepResponse.isErro()) {
                log.warn("CEP {} não encontrado na base da ViaCEP", cep);
                return Optional.empty();
            }

            return Optional.of(viaCepResponse);

        } catch (IOException e) {
            throw new RuntimeException("Erro de I/O ao consultar ViaCEP para o CEP: " + cep, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Consulta à ViaCEP foi interrompida para o CEP: " + cep, e);
        }
    }
}
