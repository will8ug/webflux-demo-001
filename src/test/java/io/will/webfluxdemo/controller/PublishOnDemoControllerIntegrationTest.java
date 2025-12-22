package io.will.webfluxdemo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PublishOnDemoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void givenValidRequest_whenCallPublishOnDemo_thenReturnExpectedResponse() {
        webTestClient.get()
                .uri("/publish-on-demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .value(response -> {
                    assertEquals("publishOn() affects downstream operations", response.get("message"));
                    assertEquals("initial-data", response.get("originalData"));
                    assertEquals("processed-initial-data", response.get("processedData"));
                    assertEquals("Operations before publishOn run on original thread, operations after run on new thread", 
                            response.get("explanation"));
                });
    }

    @Test
    void givenValidRequest_whenCallSubscribePublishParticipantsDemo_thenReturnExpectedResponse() {
        webTestClient.get()
                .uri("/subscribe-publish-participants-demo")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Map.class)
                .value(response -> {
                    assertEquals("Mono.just() - the data source that emits data", response.get("publisher"));
                    assertEquals("Spring WebFlux (or whoever calls .subscribe()) - the consumer", response.get("subscriber"));
                    assertEquals("The connection created when Subscriber subscribes to Publisher", response.get("subscription"));
                    assertEquals("The actual values (String, Map, etc.) flowing through the chain", response.get("data"));
                    assertEquals("Schedulers.boundedElastic() - provides threads for execution", response.get("scheduler"));
                    assertEquals("Controls WHERE Subscriber subscribes (which thread subscribes to Publisher)", 
                            response.get("subscribeOnExplanation"));
                    assertEquals("Controls WHERE Publisher publishes (which thread receives published data)", 
                            response.get("publishOnExplanation"));
                    assertEquals("Spring WebFlux (Subscriber) subscribes to your Mono (Publisher) to get data (Map)", 
                            response.get("example"));
                });
    }
}

