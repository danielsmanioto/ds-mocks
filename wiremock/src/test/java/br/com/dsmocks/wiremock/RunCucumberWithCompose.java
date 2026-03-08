package br.com.dsmocks.wiremock;

import java.io.File;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.MountableFile;

public class RunCucumberWithCompose {

    @Test
    void runCucumberFeaturesWithCompose() throws Exception {
        File composeFile = new File("docker-compose.yml");
        try (DockerComposeContainer<?> compose = new DockerComposeContainer<>(composeFile)
                .withExposedService("wiremock", 8080, Wait.forListeningPort())) {

            compose.start();

            Integer port = compose.getServicePort("wiremock", 8080);
            String baseUrl = "http://localhost:" + port;
            System.setProperty("viacep.base.url", baseUrl);

            // Executa o Cucumber (features em src/test/resources/features). Retorna exit code.
            String[] argv = new String[] {"-g", "br.com.dsmocks.wiremock.cucumber", "src/test/resources/features"};
            int res = io.cucumber.core.cli.Main.run(argv, Thread.currentThread().getContextClassLoader());

            Assertions.assertEquals(0, res, "Cucumber tests failed (exit code != 0)");
        }
    }
}
