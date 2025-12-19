package io.will.webfluxdemo.controller;

import io.will.webfluxdemo.context.ContextInThreadLocalManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.context.Context;

import java.util.Map;

@RestController
public class ReactiveContextController {

    private static final Logger logger = LoggerFactory.getLogger(ReactiveContextController.class);

    /**
     * Demonstrates a scenario where deferContextual() is called before contextWrite() but can still correctly access Context
     * This endpoint shows:
     * 1. Using deferContextual() to defer Context access until subscription time
     * 2. Using contextWrite() in subsequent operations to add Context data
     * 3. Even though the order seems reversed, Context data can still be correctly accessed
     */
    @GetMapping("/context-demo")
    public Mono<Map<String, String>> contextDemo() {
        logger.info("Controller method invoked");

        // 1. First use deferContextual() to defer Context access until subscription time
        return Mono.deferContextual(contextView -> {
            logger.info("Inside deferContextual - trying to access context");

            String userId = contextView.getOrEmpty("USER_ID").map(Object::toString).orElse("UNKNOWN");
            String requestId = contextView.getOrEmpty("REQUEST_ID").map(Object::toString).orElse("NONE");

            logger.info("Inside deferContextual - retrieved userId: {}, requestId: {}", userId, requestId);

            return Mono.just(Map.of("userId", userId, "requestId", requestId));
        })
        // 2. Then use subscribeOn to switch threads
        .subscribeOn(Schedulers.boundedElastic())
        // 3. Finally use contextWrite() to add Context data
        .contextWrite(context -> {
            logger.info("Inside contextWrite - adding values to context");
            return Context.of("USER_ID", "user-123", "REQUEST_ID", "req-456");
        });
    }

    /**
     * Demonstrates the integration of ContextInThreadLocalManager with ThreadLocal
     * This endpoint shows how to propagate Context to ThreadLocal in a reactive chain
     * 
     * Key understanding:
     * 1. SUBSCRIPTION = The act of subscribing to the reactive stream (when Spring WebFlux calls .subscribe())
     * 2. SUBSCRIPTION FLOW = Goes from DOWNSTREAM to UPSTREAM (contextWrite -> flatMap -> subscribeOn -> deferContextual)
     * 3. DATA FLOW = Goes from UPSTREAM to DOWNSTREAM (deferContextual -> subscribeOn -> flatMap -> contextWrite)
     * 
     * When subscription happens:
     * - contextWrite() executes on original thread (during subscription setup, creates Context object)
     * - subscribeOn() switches subscription to a new thread (Thread-2)
     * - deferContextual() executes on Thread-2 (UPSTREAM, during subscription), sets ThreadLocal to Thread-2
     * - flatMap() executes on Thread-2 (DOWNSTREAM, receives data from upstream), reads from Thread-2's ThreadLocal
     * 
     * Important: deferContextual and flatMap both execute on the same thread (Thread-2)!
     * This is why ThreadLocal works - they are all on the same thread.
     */
    @GetMapping("/threadlocal-demo")
    public Mono<Map<String, String>> threadLocalDemo() {
        // 1. Read from Context and set to ThreadLocal
        return Mono.deferContextual(contextView -> {
            String userId = contextView.getOrEmpty("USER_ID").map(Object::toString).orElse("UNKNOWN");
            String requestId = contextView.getOrEmpty("REQUEST_ID").map(Object::toString).orElse("NONE");
            
            logger.info("Setting ThreadLocal from Context: userId={}, requestId={}", userId, requestId);
            
            // Set to ThreadLocal (on current thread, i.e., the thread specified by subscribeOn)
            ContextInThreadLocalManager.setQuery("USER_ID", userId);
            ContextInThreadLocalManager.setQuery("REQUEST_ID", requestId);
            
            return Mono.just("context-set");
        })
        // 2. subscribeOn switches thread - affects all upstream operations (including deferContextual above)
        .subscribeOn(Schedulers.boundedElastic())
        // 3. Read from ThreadLocal (on the same thread, because subscribeOn affects the entire upstream)
        .flatMap(ignored -> {
            String userId = ContextInThreadLocalManager.getQuery("USER_ID");
            String requestId = ContextInThreadLocalManager.getQuery("REQUEST_ID");
            
            logger.info("From ThreadLocal: userId={}, requestId={}", userId, requestId);
            
            // Handle null values to avoid NullPointerException
            String safeUserId = userId != null ? userId : "UNKNOWN";
            String safeRequestId = requestId != null ? requestId : "NONE";
            
            return Mono.just(Map.of("userId", safeUserId, "requestId", safeRequestId));
        })
        // 4. Create Context data (at the bottom of the chain, but will execute first during subscription)
        .contextWrite(context -> {
            logger.info("Inside contextWrite - creating context");
            return Context.of("USER_ID", "thread-user-789", "REQUEST_ID", "thread-req-012");
        })
        // 5. Clean up ThreadLocal
        .doFinally(signalType -> {
            logger.info("ThreadLocal demo completed, cleaning up");
            ContextInThreadLocalManager.clearQuery();
        });
    }

    /**
     * Demonstrates the difference between "subscription flow" and "data flow"
     * 
     * Key concepts:
     * 1. SUBSCRIPTION = The act of subscribing to a reactive stream (when .subscribe() is called)
     * 2. SUBSCRIPTION FLOW = Goes from DOWNSTREAM to UPSTREAM (bottom to top of chain)
     * 3. DATA FLOW = Goes from UPSTREAM to DOWNSTREAM (top to bottom of chain)
     * 
     * When you call .subscribe() or Spring WebFlux subscribes to your Mono:
     * - The subscription signal travels UP the chain (from bottom to top)
     * - Once it reaches the source, data starts flowing DOWN the chain (from top to bottom)
     * 
     * subscribeOn() affects WHERE the subscription happens (which thread),
     * which determines where UPSTREAM operators execute.
     */
    @GetMapping("/subscription-flow-demo")
    public Mono<Map<String, String>> subscriptionFlowDemo() {
        logger.info("=== Building the chain (happens on controller thread) ===");
        
        // When this method returns, the chain is BUILT but NOT YET SUBSCRIBED
        // Subscription happens later when Spring WebFlux calls .subscribe() on this Mono
        
        return Mono.deferContextual(contextView -> {
            String userId = contextView.getOrEmpty("USER_ID").map(Object::toString).orElse("UNKNOWN");
            logger.info(">>> UPSTREAM: deferContextual() - This executes when SUBSCRIBED, userId={}", userId);
            return Mono.just("data-from-upstream");
        })
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSubscribe(subscription -> {
            logger.info(">>> doOnSubscribe() - Called when subscription starts");
        })
        .flatMap(data -> {
            logger.info(">>> DOWNSTREAM: flatMap() - Receives data flowing DOWN. data={}", data);
            return Mono.just(Map.of(
                "message", "Subscription flows UP, data flows DOWN",
                "explanation", "subscribeOn() controls where subscription happens (upstream thread)"
            ));
        })
        .contextWrite(context -> {
            logger.info(">>> DOWNSTREAM: contextWrite() - Executes during subscription setup");
            return Context.of("USER_ID", "demo-user");
        });
        
        // When Spring WebFlux subscribes to this Mono:
        // 1. Subscription signal flows UP: contextWrite -> flatMap -> subscribeOn -> deferContextual
        // 2. subscribeOn() switches to new thread
        // 3. deferContextual() executes on new thread (UPSTREAM)
        // 4. Data flows DOWN: deferContextual -> subscribeOn -> flatMap -> contextWrite
        // 5. flatMap() executes on same thread (receives data from upstream) with deferContextual()
    }
}
