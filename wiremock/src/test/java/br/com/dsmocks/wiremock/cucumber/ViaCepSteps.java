package br.com.dsmocks.wiremock.cucumber;

import br.com.dsmocks.wiremock.ViaCepClient;
import br.com.dsmocks.wiremock.model.ViaCepResponse;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ViaCepSteps {

    private ViaCepClient client;
    private Optional<ViaCepResponse> lastResult;

    @Before
    public void setup() {
        String base = System.getProperty("viacep.base.url");
        if (base == null) {
            base = "http://localhost:8080"; // fallback
        }
        client = new ViaCepClient(base);
    }

    @Dado("que o serviço ViaCEP mock está disponível")
    public void que_o_servico_viacep_mock_esta_disponivel() {
        // precondição: o runner já inicia o docker-compose; aqui apenas garantimos cliente inicializado
        assertThat(client).isNotNull();
    }

    @Quando("eu consulto o CEP {string}")
    public void eu_consulto_o_cep(String cep) {
        lastResult = client.buscarEndereco(cep);
    }

    @Entao("devo receber a localidade {string} e UF {string}")
    public void devo_receber_localidade_e_uf(String localidade, String uf) {
        assertThat(lastResult).isPresent();
        ViaCepResponse r = lastResult.get();
        assertThat(r.getLocalidade()).isEqualTo(localidade);
        assertThat(r.getUf()).isEqualTo(uf);
    }

    @Entao("devo receber um resultado vazio")
    public void devo_receber_um_resultado_vazio() {
        assertThat(lastResult).isEmpty();
    }
}
