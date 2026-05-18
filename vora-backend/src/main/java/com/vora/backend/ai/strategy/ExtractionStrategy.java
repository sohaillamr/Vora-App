package com.vora.backend.ai.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vora.backend.ai.GroqClientManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ExtractionStrategy implements ProcessingStrategy<String, Map<String, List<String>>> {
    private static final Logger log = LoggerFactory.getLogger(ExtractionStrategy.class);

    private static final List<String> WORK_TERMS = List.of(
        "meeting", "meet", "call", "client", "project", "deadline", "email", "presentation", "report", "office", "work",
        "\u0627\u062c\u062a\u0645\u0627\u0639", "\u0645\u0642\u0627\u0628\u0644\u0629", "\u0645\u0643\u0627\u0644\u0645\u0629", "\u0627\u062a\u0635\u0627\u0644",
        "\u0639\u0645\u064a\u0644", "\u0645\u0634\u0631\u0648\u0639", "\u0645\u0648\u0639\u062f \u062a\u0633\u0644\u064a\u0645", "\u0627\u064a\u0645\u064a\u0644",
        "\u0625\u064a\u0645\u064a\u0644", "\u0628\u0631\u064a\u062f", "\u0639\u0631\u0636", "\u062a\u0642\u0631\u064a\u0631", "\u0634\u063a\u0644", "\u0639\u0645\u0644"
    );
    private static final List<String> URGENT_TERMS = List.of(
        "urgent", "asap", "immediately", "today", "tonight", "now", "deadline", "critical", "important",
        "\u0639\u0627\u062c\u0644", "\u0641\u0648\u0631\u0627", "\u0641\u0648\u0631\u0627\u064b", "\u062f\u0644\u0648\u0642\u062a\u064a",
        "\u0627\u0644\u0646\u0647\u0627\u0631\u062f\u0629", "\u0627\u0644\u064a\u0648\u0645", "\u0645\u0647\u0645", "\u0636\u0631\u0648\u0631\u064a",
        "\u062d\u0627\u0644\u0627\u064b", "\u062d\u0627\u0644\u0627"
    );
    private static final List<String> PERSONAL_TERMS = List.of(
        "family", "friend", "home", "health", "doctor", "gym", "birthday", "buy", "shopping", "personal",
        "\u0639\u0627\u0626\u0644\u0629", "\u0627\u0647\u0644", "\u0623\u0647\u0644", "\u0635\u062f\u064a\u0642", "\u0628\u064a\u062a",
        "\u0635\u062d\u0629", "\u062f\u0643\u062a\u0648\u0631", "\u0637\u0628\u064a\u0628", "\u062c\u064a\u0645", "\u0639\u064a\u062f \u0645\u064a\u0644\u0627\u062f",
        "\u0627\u0634\u062a\u0631\u064a", "\u0634\u0631\u0627\u0621", "\u0634\u062e\u0635\u064a"
    );

    @Override
    public Map<String, List<String>> process(String text) {
        GroqClientManager client = GroqClientManager.getInstance();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(client.getMindApiKey());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("model", client.getMindModel());
        body.put("temperature", 0);
        body.put("messages", List.of(
            Map.of("role", "system", "content", "You extract tasks from natural speech without rewriting the user's words. Return compact JSON only."),
            Map.of("role", "user", "content", buildPrompt(text))
        ));

        Map<String, List<String>> result = emptyResult();

        try {
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = client.getRestTemplate().postForEntity(
                "https://api.groq.com/openai/v1/chat/completions",
                entity,
                String.class
            );
            parseResponse(response.getBody(), result, text);
        } catch (Exception e) {
            log.warn("Extraction failed", e);
            addFallbackNotes(text, result);
        }

        return result;
    }

    private String buildPrompt(String text) {
        return """
            Extract actionable tasks and notes from this Arabic, Egyptian Arabic, or English speech transcript.
            Return only valid compact JSON with this exact shape:
            {"tasks":["..."],"notes":[{"category":"Work|Urgent|Personal|Insight","description":"..."}]}
            Preserve the user's wording as much as possible.
            Do not summarize aggressively.
            Do not translate Arabic to English or English to Arabic.
            Keep Egyptian Arabic dialect words exactly as spoken.
            Preserve time words and scheduling phrases in both tasks and notes, including بكرة, النهاردة, الساعة, بعدين, دلوقتي, tomorrow, today, and exact times.
            Notes should keep the same temporal context as the task instead of removing it.
            A task should be the shortest exact span that still keeps the full meaning, usually 5 to 25 words.
            If the user says one task in a long sentence, extract that task in the user's own words instead of inventing a polished version.
            Do not create duplicate tasks or duplicate notes.
            Categorization rules:
            - Work: meetings, calls, clients, projects, emails, reports, presentations, deadlines, office/business study/work items.
            - Urgent: anything that must happen now/today/asap, critical, important, or explicitly urgent.
            - Personal: family, friends, home, health, shopping, habits, appointments, personal life.
            - Insight: ideas, observations, reflections, lessons, plans that are not direct tasks.

            Text:
            """ + text;
    }

    private Map<String, List<String>> emptyResult() {
        Map<String, List<String>> result = new HashMap<>();
        result.put("tasks", new ArrayList<>());
        result.put("notes", new ArrayList<>());
        return result;
    }

    private void parseResponse(String body, Map<String, List<String>> result, String sourceText) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(body);
        String content = root.path("choices").get(0).path("message").path("content").asText();
        JsonNode extraction = mapper.readTree(stripMarkdownFence(content));

        extraction.path("tasks").forEach(task -> {
            String description = task.asText("").trim();
            if (!description.isEmpty()) {
                result.get("tasks").add(description);
            }
        });

        extraction.path("notes").forEach(note -> {
            String description = note.path("description").asText("").trim();
            if (!description.isEmpty()) {
                String category = normalizeCategory(note.path("category").asText(), description);
                result.get("notes").add("[" + category + "] " + description);
            }
        });

        if (result.get("tasks").isEmpty() && result.get("notes").isEmpty() && sourceText != null && !sourceText.isBlank()) {
            result.get("notes").add("[" + categorize(sourceText) + "] " + sourceText.trim());
        }
    }

    private void addFallbackNotes(String text, Map<String, List<String>> result) {
        if (text == null || text.isBlank()) {
            return;
        }

        for (String sentence : text.split("[\\n.!\u061F?]+")) {
            String clean = sentence.trim();
            if (!clean.isEmpty()) {
                result.get("notes").add("[" + categorize(clean) + "] " + clean);
            }
        }
    }

    private String stripMarkdownFence(String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.startsWith("```")) {
            clean = clean.replaceFirst("^```(?:json)?", "").replaceFirst("```$", "").trim();
        }
        return clean;
    }

    private String normalizeCategory(String category, String description) {
        if (category == null) {
            return categorize(description);
        }
        return switch (category.trim().toLowerCase()) {
            case "work" -> "Work";
            case "urgent" -> "Urgent";
            case "personal" -> "Personal";
            case "insight" -> "Insight";
            default -> categorize(description);
        };
    }

    private String categorize(String text) {
        String lower = text == null ? "" : text.toLowerCase();
        if (containsAny(lower, URGENT_TERMS)) {
            return "Urgent";
        }
        if (containsAny(lower, WORK_TERMS)) {
            return "Work";
        }
        if (containsAny(lower, PERSONAL_TERMS)) {
            return "Personal";
        }
        return "Insight";
    }

    private boolean containsAny(String text, List<String> terms) {
        return terms.stream().anyMatch(text::contains);
    }
}
