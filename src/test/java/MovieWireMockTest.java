import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

    @Test
    @DisplayName("GET /movies/101 - State Verification: проверка статуса 200 и данных фильма")
    void testGetMovieById_101_StateVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/101";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            assertEquals(200, response.code(), "Статус ответа должен быть 200");
            assertNotNull(response.header("Content-Type"));
            assertTrue(response.header("Content-Type").contains("application/json"));
            String responseBody = response.body().string();
            assertNotNull(responseBody, "Тело ответа не должно быть null");
            assertTrue(responseBody.contains("\"id\":101"), "Ответ должен содержать id=101");
            assertTrue(responseBody.contains("\"title\":\"The Matrix\""), "Ответ должен содержать title=\"The Matrix\"");
            assertTrue(responseBody.contains("\"genre\":\"Sci-Fi\""), "Ответ должен содержать genre=\"Sci-Fi\"");
        }
    }

    @Test
    @DisplayName("GET /movies/101 - Behavior Verification: проверка отправки запроса через verify()")
    void testGetMovieById_101_BehaviorVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/101";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        httpClient.newCall(request).execute().close();
        wireMockServer.verify(getRequestedFor(urlEqualTo("/movies/101")));
    }

    @Test
    @DisplayName("GET /movies/404 - State Verification: проверка статуса 404 и сообщения об ошибке")
    void testGetMovieById_404_StateVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/404";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            assertEquals(404, response.code(), "Статус ответа должен быть 404");
            assertNotNull(response.header("Content-Type"));
            assertTrue(response.header("Content-Type").contains("application/json"));
            String responseBody = response.body().string();
            assertNotNull(responseBody, "Тело ответа не должно быть null");
            assertTrue(responseBody.contains("\"error\":\"Movie not found\""), 
                    "Ответ должен содержать error=\"Movie not found\"");
            assertTrue(responseBody.contains("\"message\":\"Фильм не найден\""), 
                    "Ответ должен содержать message=\"Фильм не найден\"");
        }
    }

    @Test
    @DisplayName("GET /movies/404 - Behavior Verification: проверка отправки запроса через verify()")
    void testGetMovieById_404_BehaviorVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/404";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        httpClient.newCall(request).execute().close();
        wireMockServer.verify(getRequestedFor(urlEqualTo("/movies/404")));
    }

    @Test
    @DisplayName("GET /movies/101 - Complete Verification: State + Behavior verification")
    void testGetMovieById_101_CompleteVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/101";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            assertEquals(200, response.code());
            String responseBody = response.body().string();
            assertTrue(responseBody.contains("\"id\":101"));
            assertTrue(responseBody.contains("\"title\":\"The Matrix\""));
            assertTrue(responseBody.contains("\"genre\":\"Sci-Fi\""));
        }
        wireMockServer.verify(getRequestedFor(urlEqualTo("/movies/101")));
    }

    @Test
    @DisplayName("GET /movies/404 - Complete Verification: State + Behavior verification")
    void testGetMovieById_404_CompleteVerification() throws IOException {
        String url = "http://localhost:" + port + "/movies/404";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            assertEquals(404, response.code());
            String responseBody = response.body().string();
            assertTrue(responseBody.contains("\"error\":\"Movie not found\""));
            assertTrue(responseBody.contains("\"message\":\"Фильм не найден\""));
        }
        wireMockServer.verify(getRequestedFor(urlEqualTo("/movies/404")));
    }
}

