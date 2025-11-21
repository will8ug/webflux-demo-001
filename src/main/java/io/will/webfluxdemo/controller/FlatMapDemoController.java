package io.will.webfluxdemo.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Controller demonstrating Flux.flatMap() usage patterns.
 * 
 * flatMap() is one of the most important operators in reactive programming:
 * - Input: A function that transforms each element into a Publisher (Flux/Mono)
 * - Output: A flattened Flux containing all elements from all inner Publishers
 * - Key Effect: Merges multiple Publishers into a single stream, maintaining order is NOT guaranteed
 */
@RestController
@RequestMapping("/flatmap")
public class FlatMapDemoController {

    /**
     * EXAMPLE 1: Expanding one-to-many relationships
     * 
     * Use Case: You have a list of categories, and each category has multiple items.
     * You want to get all items from all categories in a single stream.
     * 
     * Input:  Flux<String> = ["Electronics", "Books", "Clothing"]
     * 
     * flatMap transformation:
     *   "Electronics" -> Flux<String> = ["Laptop", "Phone", "Tablet"]
     *   "Books"       -> Flux<String> = ["Novel", "Textbook"]
     *   "Clothing"    -> Flux<String> = ["Shirt", "Pants"]
     * 
     * Output: Flux<String> = ["Laptop", "Phone", "Tablet", "Novel", "Textbook", "Shirt", "Pants"]
     *         (order may vary as flatMap merges concurrently)
     * 
     * Key Effect: Flattens nested Fluxes into a single stream
     */
    @GetMapping(value = "/example1/expand", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> example1Expand() {
        // Simulate categories
        Flux<String> categories = Flux.just("Electronics", "Books", "Clothing");
        
        return categories
            .flatMap(category -> {
                // Simulate fetching items for each category (returns a Flux)
                return getItemsForCategory(category);
            })
            .doOnNext(item -> System.out.println("Item: " + item));
    }

    /**
     * EXAMPLE 2: Parallel async operations with concurrency control
     * 
     * Use Case: You have a list of user IDs and need to fetch user details from a database/API.
     * You want to process multiple requests in parallel, but limit concurrency to avoid overload.
     * 
     * Input:  Flux<Integer> = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
     * 
     * flatMap with concurrency=3:
     *   - Processes up to 3 items concurrently
     *   - Each ID -> Mono<User> (async fetch)
     *   - Results are merged as they complete
     * 
     * Output: Flux<User> = [User1, User2, User3, ...] (order may vary based on completion time)
     * 
     * Key Effect: Enables parallel processing while controlling resource usage
     */
    @GetMapping(value = "/example2/parallel", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<CustomResponse> example2Parallel(
            @RequestParam(defaultValue = "10") int count,
            @RequestParam(defaultValue = "3") int concurrency) {
        
        // Simulate a stream of user IDs
        Flux<Integer> userIds = Flux.range(1, count);

        return userIds
                .flatMap(
                        userId -> fetchUserDetails(userId),  // Transform each ID to async Mono
                        concurrency  // Limit concurrent operations
                )
                .doOnNext(user -> System.out.println("Fetched: " + user))
                .map(CustomResponse::new);
    }

    /**
     * EXAMPLE 3: Chaining multiple async operations
     * 
     * Use Case: You need to fetch orders, then for each order fetch its items,
     * then for each item fetch its details. This creates a chain of async operations.
     * 
     * Input:  Flux<Integer> = [Order1, Order2, Order3]
     * 
     * flatMap chain:
     *   Order1 -> Flux<Item> = [Item1, Item2]
     *            -> Item1 -> Mono<Detail> = Detail1
     *            -> Item2 -> Mono<Detail> = Detail2
     *   Order2 -> Flux<Item> = [Item3]
     *            -> Item3 -> Mono<Detail> = Detail3
     * 
     * Output: Flux<String> = [Detail1, Detail2, Detail3, ...]
     * 
     * Key Effect: Enables complex async workflows by chaining flatMap operations
     */
    @GetMapping(value = "/example3/chain", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> example3Chain() {
        // Simulate a stream of order IDs
        Flux<Integer> orderIds = Flux.just(1, 2, 3);
        
        return orderIds
            // First flatMap: Get items for each order
            .flatMap(orderId -> getItemsForOrder(orderId))
            // Second flatMap: Get details for each item
            .flatMap(itemId -> getItemDetails(itemId))
            .doOnNext(detail -> System.out.println("Detail: " + detail));
    }

    public record CustomResponse(String content) {}

    // Helper methods to simulate async operations

    private Flux<String> getItemsForCategory(String category) {
        Flux<String> items = switch (category) {
            case "Electronics" -> Flux.just("Laptop", "Phone", "Tablet");
            case "Books" -> Flux.just("Novel", "Textbook");
            case "Clothing" -> Flux.just("Shirt", "Pants");
            default -> Flux.empty();
        };
        return items.delayElements(Duration.ofMillis(100)); // Simulate async delay
    }

    private Mono<String> fetchUserDetails(Integer userId) {
        // Simulate async database/API call
        return Mono.just("User-" + userId)
            .delayElement(Duration.ofMillis(200 + (userId % 3) * 50)); // Variable delay
    }

    private Flux<Integer> getItemsForOrder(Integer orderId) {
        // Simulate fetching items for an order
        int itemCount = (orderId % 3) + 1; // 1-3 items per order
        return Flux.range(1, itemCount)
            .map(i -> orderId * 10 + i) // Generate item IDs
            .delayElements(Duration.ofMillis(50));
    }

    private Mono<String> getItemDetails(Integer itemId) {
        // Simulate fetching item details
        return Mono.just("Detail-for-Item-" + itemId)
            .delayElement(Duration.ofMillis(100));
    }
}

