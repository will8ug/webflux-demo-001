package io.will.webfluxdemo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FlatMapDemoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testExample1Expand_givenValidRequest_whenCallEndpoint_thenReturnFlattenedItems() {
        webTestClient.get()
                .uri("/flatmap/example1/expand")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(String.class)
                .hasSize(7) // 3 + 2 + 2 items
                .consumeWith(result -> {
                    List<String> items = result.getResponseBody();
                    assertNotNull(items);
                    // Verify all expected items are present (order may vary)
                    assertTrue(items.contains("Laptop"));
                    assertTrue(items.contains("Phone"));
                    assertTrue(items.contains("Tablet"));
                    assertTrue(items.contains("Novel"));
                    assertTrue(items.contains("Textbook"));
                    assertTrue(items.contains("Shirt"));
                    assertTrue(items.contains("Pants"));
                });
    }

    @Test
    void testExample2Parallel_givenValidRequest_whenCallEndpoint_thenReturnUserDetails() {
        webTestClient.get()
                .uri("/flatmap/example2/parallel?count=5&concurrency=2")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(FlatMapDemoController.CustomResponse.class)
                .hasSize(5) // 5 users
                .consumeWith(result -> {
                    List<FlatMapDemoController.CustomResponse> users = result.getResponseBody();
                    assertNotNull(users);
                    // Verify all users are present
                    for (var u : users) {
                        assertTrue(u.content().contains("User-"));
                    }
                });
    }

    @Test
    void testExample3Chain_givenValidRequest_whenCallEndpoint_thenReturnItemDetails() {
        webTestClient.get()
                .uri("/flatmap/example3/chain")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(String.class)
                .consumeWith(result -> {
                    List<String> details = result.getResponseBody();
                    assertNotNull(details);
                    // Verify we get details (exact count depends on items per order)
                    assertFalse(details.isEmpty());
                    // All should be detail strings
                    details.forEach(detail -> assertTrue(detail.startsWith("Detail-for-Item-")));
                });
    }
}

