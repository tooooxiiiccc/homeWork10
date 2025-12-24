import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class MovieWireMockTest {

    private WireMockServer wireMockServer;
    private OkHttpClient httpClient;
    private int port;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMockServer.start();
        port = wireMockServer.port();
        httpClient = new OkHttpClient();
        setupMockEndpoints();
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    private void setupMockEndpoints() {
        wireMockServer.stubFor(get(urlEqualTo("/movies/101"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"id\":101,\"title\":\"The Matrix\",\"genre\":\"Sci-Fi\"}")));
        wireMockServer.stubFor(get(urlEqualTo("/movies/404"))
            .willReturn(aResponse()
                .withStatus(404)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"error\":\"Movie not found\",\"message\":\"Фильм не найден\"}")));
    }
}

