package br.com.senac.ouvidoria.service;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

class GeminiClassificationServiceTest {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    @Test
    void returnsValidatedSuggestionAndSendsOnlyReportFields() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GeminiClassificationService service = new GeminiClassificationService(
                builder.build(), new ObjectMapper(), "test-api-key", "gemini-3.5-flash-lite");

        server.expect(requestTo(API_URL))
                .andExpect(method(POST))
                .andExpect(header("x-goog-api-key", "test-api-key"))
                .andExpect(content().string(containsString("Projetor sem energia")))
                .andExpect(content().string(containsString("Bloco B, sala 12")))
                .andExpect(content().string(not(containsString("reclamante@example.com"))))
                .andRespond(withSuccess("""
                        {
                          "candidates": [{
                            "content": {
                              "parts": [{
                                "text": "{\\"type\\":\\"Elétrico\\",\\"priority\\":\\"Alta\\"}"
                              }]
                            }
                          }]
                        }
                        """, APPLICATION_JSON));

        Optional<GeminiClassificationService.Suggestion> suggestion = service.suggest(
                "Projetor sem energia",
                "O projetor da sala não liga.",
                "Bloco B, sala 12");

        assertEquals(
                Optional.of(new GeminiClassificationService.Suggestion("Elétrico", "Alta")),
                suggestion);
        server.verify();
    }

    @Test
    void skipsGeminiRequestWhenApiKeyIsMissing() {
        GeminiClassificationService service = new GeminiClassificationService(
                RestClient.builder().build(), new ObjectMapper(), "", "gemini-2.5-flash");

        assertTrue(service.suggest("Título", "Descrição", "Local").isEmpty());
    }

    @Test
    void returnsNoSuggestionWhenGeminiIsUnavailable() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GeminiClassificationService service = new GeminiClassificationService(
                builder.build(), new ObjectMapper(), "test-api-key", "gemini-3.5-flash-lite");

        server.expect(requestTo(API_URL))
                .andRespond(withServerError());

        assertTrue(service.suggest("Título", "Descrição", "Local").isEmpty());
        server.verify();
    }

    @Test
    void rejectsSuggestionOutsideConfiguredValues() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GeminiClassificationService service = new GeminiClassificationService(
                builder.build(), new ObjectMapper(), "test-api-key", "gemini-3.5-flash-lite");

        server.expect(requestTo(API_URL))
                .andRespond(withSuccess("""
                        {
                          "candidates": [{
                            "content": {
                              "parts": [{
                                "text": "{\\"type\\":\\"Inventado\\",\\"priority\\":\\"Alta\\"}"
                              }]
                            }
                          }]
                        }
                        """, APPLICATION_JSON));

        assertTrue(service.suggest("Título", "Descrição", "Local").isEmpty());
        server.verify();
    }
}
