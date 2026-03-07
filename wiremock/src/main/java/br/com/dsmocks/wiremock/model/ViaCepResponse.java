package br.com.dsmocks.wiremock.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa a resposta da API ViaCEP.
 *
 * <p>Campos mapeados conforme documentação em <a href="https://viacep.com.br">viacep.com.br</a>.
 * Campos desconhecidos são ignorados para tolerância a futuras alterações na API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ViaCepResponse {

    private String cep;
    private String logradouro;
    private String complemento;
    private String bairro;
    private String localidade;
    private String uf;
    private String ibge;
    private String gia;
    private String ddd;
    private String siafi;

    @JsonProperty("erro")
    private Boolean erro;

    public ViaCepResponse() {
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getLocalidade() {
        return localidade;
    }

    public void setLocalidade(String localidade) {
        this.localidade = localidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getIbge() {
        return ibge;
    }

    public void setIbge(String ibge) {
        this.ibge = ibge;
    }

    public String getGia() {
        return gia;
    }

    public void setGia(String gia) {
        this.gia = gia;
    }

    public String getDdd() {
        return ddd;
    }

    public void setDdd(String ddd) {
        this.ddd = ddd;
    }

    public String getSiafi() {
        return siafi;
    }

    public void setSiafi(String siafi) {
        this.siafi = siafi;
    }

    public Boolean getErro() {
        return erro;
    }

    public void setErro(Boolean erro) {
        this.erro = erro;
    }

    /** Retorna {@code true} se a ViaCEP indicou que o CEP não foi encontrado. */
    public boolean isErro() {
        return Boolean.TRUE.equals(erro);
    }

    @Override
    public String toString() {
        return "ViaCepResponse{"
                + "cep='" + cep + '\''
                + ", logradouro='" + logradouro + '\''
                + ", bairro='" + bairro + '\''
                + ", localidade='" + localidade + '\''
                + ", uf='" + uf + '\''
                + ", erro=" + erro
                + '}';
    }
}
