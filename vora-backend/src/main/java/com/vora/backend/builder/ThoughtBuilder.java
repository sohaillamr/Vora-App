package com.vora.backend.builder;

import java.util.HashMap;
import java.util.Map;

// Formats objects (tasks/notes) for React Flow rendering
public class ThoughtBuilder {

    public static Map<String, Object> buildNode(String id, String type, String label, int x, int y) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("type", type);
        
        Map<String, Object> data = new HashMap<>();
        data.put("label", label);
        node.put("data", data);
        
        Map<String, Object> position = new HashMap<>();
        position.put("x", x);
        position.put("y", y);
        node.put("position", position);
        
        return node;
    }
}