package io.will.webfluxdemo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReactiveContextControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testContextDemoEndpoint_givenValidRequest_whenCallContextDemo_thenReturnExpectedContextData() {
        webTestClient.get()
                .uri("/context-demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .value(response -> {
                    assertEquals("user-123", response.get("userId"));
                    assertEquals("req-456", response.get("requestId"));
                });
    }

    @Test
    void testThreadLocalDemoEndpoint_givenValidRequest_whenCallThreadLocalDemo_thenReturnOk() {
        webTestClient.get()
                .uri("/threadlocal-demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .value(value -> {
                    assertEquals("thread-user-789", value.get("userId"));
                    assertEquals("thread-req-012", value.get("requestId"));
                });
    }

    @Test
    void testSubscriptionFlowDemoEndpoint_givenValidRequest_whenCallSubscriptionFlowDemo_thenReturnExpectedMessage() {
        webTestClient.get()
                .uri("/subscription-flow-demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .value(response -> {
                    assertEquals("Subscription flows UP, data flows DOWN", response.get("message"));
                    assertEquals("subscribeOn() controls where subscription happens (upstream thread)", response.get("explanation"));
                });
    }
}