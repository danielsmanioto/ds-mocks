Feature: Consulta ViaCEP mockada via WireMock em Docker Compose

  Scenario: Buscar endereço válido (São Paulo)
    Given que o serviço ViaCEP mock está disponível
    When eu consulto o CEP "01001-000"
    Then devo receber a localidade "São Paulo" e UF "SP"

  Scenario: Buscar endereço válido (Rio)
    Given que o serviço ViaCEP mock está disponível
    When eu consulto o CEP "20040-020"
    Then devo receber a localidade "Rio de Janeiro" e UF "RJ"

  Scenario: CEP não encontrado
    Given que o serviço ViaCEP mock está disponível
    When eu consulto o CEP "00000-000"
    Then devo receber um resultado vazio
