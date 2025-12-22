package io.will.webfluxdemo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Map;

@RestController
public class PublishOnDemoController {

    private static final Logger logger = LoggerFactory.getLogger(PublishOnDemoController.class);

    /**
     * Demonstrates basic usage of publishOn()
     * 
     * Key concepts:
     * 1. publishOn() affects DOWNSTREAM operations (unlike subscribeOn which affects UPSTREAM)
     * 2. Operations BEFORE publishOn() run on the original thread
     * 3. Operations AFTER publishOn() run on the new thread specified by publishOn()
     * 
     * Execution flow:
     * - Mono.just() executes on original thread (upstream of publishOn)
     * - publishOn() switches to a new thread (boundedElastic)
     * - map() executes on the new thread (downstream of publishOn)
     * - flatMap() executes on the new thread (downstream of publishOn)
     */
    @GetMapping("/publish-on-demo")
    public Mono<Map<String, String>> publishOnDemo() {
        logger.info("Controller method invoked");
        
        return Mono.just("initial-data")
                .doOnNext(data -> {
                    logger.info("UPSTREAM: doOnNext() before publishOn");
                })
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(data -> {
                    logger.info("DOWNSTREAM: doOnNext() after publishOn");
                })
                .map(data -> {
                    logger.info("DOWNSTREAM: map() after publishOn");
                    return "processed-" + data;
                })
                .flatMap(data -> {
                    logger.info("DOWNSTREAM: flatMap() after publishOn");
                    return Mono.just(Map.of(
                            "message", "publishOn() affects downstream operations",
                            "originalData", "initial-data",
                            "processedData", data,
                            "explanation", "Operations before publishOn run on original thread, operations after run on new thread"
                    ));
                });
    }

    /**
     * Explains the participants in subscribe/publish operations
     * 
     * Participants in Reactive Programming:
     * 
     * 1. PUBLISHER (Mono/Flux) - The data source that can emit data
     *    Example: Mono.just("data") is a Publisher
     * 
     * 2. SUBSCRIBER - The consumer that requests and receives data
     *    Example: Spring WebFlux subscribes to your Mono when handling HTTP request
     * 
     * 3. SUBSCRIPTION - The connection/contract between Publisher and Subscriber
     *    Example: When .subscribe() is called, a Subscription is created
     * 
     * 4. DATA/EVENTS - What gets published and subscribed to
     *    Example: The String "data" or Map objects flowing through the chain
     * 
     * 5. SCHEDULER/THREAD - Where the operations execute
     *    Example: Schedulers.boundedElastic() provides threads for execution
     * 
     * subscribeOn() controls: WHERE the Subscriber subscribes to the Publisher (which thread)
     * publishOn() controls: WHERE the Publisher publishes data to downstream operators (which thread)
     */
    @GetMapping("/subscribe-publish-participants-demo")
    public Mono<Map<String, String>> subscribePublishParticipantsDemo() {
        logger.info("=== Building the reactive chain (Publisher) ===");
        
        // The Publisher: Mono.just() creates a Publisher that can emit data
        Mono<String> publisher = Mono.just("Hello from Publisher");
        
        return publisher
                .doOnSubscribe(subscription -> {
                    // Subscription: The connection between Subscriber and Publisher
                    logger.info(">>> Subscription created - Subscriber connected to Publisher");
                })
                .doOnNext(data -> {
                    // Data: What flows through the chain
                    logger.info(">>> Data flowing: {}", data);
                })
                .publishOn(Schedulers.boundedElastic())
                .map(data -> {
                    // This runs on the thread specified by publishOn (where Publisher publishes)
                    logger.info(">>> Processing data on publishOn thread");
                    return Map.of(
                            "publisher", "Mono.just() - the data source that emits data",
                            "subscriber", "Spring WebFlux (or whoever calls .subscribe()) - the consumer",
                            "subscription", "The connection created when Subscriber subscribes to Publisher",
                            "data", "The actual values (String, Map, etc.) flowing through the chain",
                            "scheduler", "Schedulers.boundedElastic() - provides threads for execution",
                            "subscribeOnExplanation", "Controls WHERE Subscriber subscribes (which thread subscribes to Publisher)",
                            "publishOnExplanation", "Controls WHERE Publisher publishes (which thread receives published data)",
                            "example", "Spring WebFlux (Subscriber) subscribes to your Mono (Publisher) to get data (Map)"
                    );
                });
        
        // When this endpoint is called:
        // 1. Spring WebFlux (Subscriber) calls .subscribe() on your Mono (Publisher)
        // 2. A Subscription is created connecting them
        // 3. Publisher emits data (Map) to Subscriber
        // 4. publishOn() controls which thread receives the published data
    }
}

