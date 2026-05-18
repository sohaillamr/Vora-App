package com.vora.backend.builder;

import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class ThoughtBuilder {

    public static Map<String, Object> buildNode(String id, String type, String label, String category, int x, int y) {
        return buildNode(id, type, label, category, null, x, y);
    }

    public static Map<String, Object> buildNode(String id, String type, String label, String category, Instant createdAt, int x, int y) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("type", type);
        
        Map<String, Object> data = new HashMap<>();
        data.put("rawText", label);
        data.put("category", category);
        data.put("createdAt", createdAt);
        node.put("data", data);

        Map<String, Object> position = new HashMap<>();
        position.put("x", x);
        position.put("y", y);
        node.put("position", position);

        return node;
    }
}
