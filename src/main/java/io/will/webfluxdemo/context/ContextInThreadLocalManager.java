package io.will.webfluxdemo.context;

import org.springframework.lang.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ContextInThreadLocalManager {

    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    public static void setQuery(String key, Object value) {
        Map<String, Object> context = THREAD_LOCAL.get();
        if (context == null) {
            context = new HashMap<>();
            THREAD_LOCAL.set(context);
        }
        context.put(key, value);
    }

    @Nullable
    public static <T> T getQuery(String key) {
        Map<String, Object> context = THREAD_LOCAL.get();
        if (context != null) {
            return (T) context.get(key);
        }
        return null;
    }

    public static void clearQuery() {
        THREAD_LOCAL.remove();
    }
}
