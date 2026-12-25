package com.smartinvest.assistant;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IntentRouter {
    private static final Set<String> INTENTS = Set.of("BUDGET","RISK","RETURN","LIQUIDITY","RECOMMEND","COMPARE","DETAIL","UNKNOWN");
    private final String key, base, model;
    private final ObjectMapper json;
    public IntentRouter(@Value("${assistant.api-key}") String key, @Value("${assistant.base-url}") String base,
                         @Value("${assistant.model}") String model, ObjectMapper json) {
        this.key=key; this.base=base; this.model=model; this.json=json;
    }
    String local(String q) {
        if (q.matches(".*\\b(budget|afford|buy|purchase|invest with|how many units)\\b.*")) return "BUDGET";
        if (q.matches(".*\\b(best|recommend|should i invest|which should)\\b.*")) return "RECOMMEND";
        if (q.matches(".*\\b(exit|lock.in|liquidity|withdraw|sell|liquid|lockup)\\b.*")) return "LIQUIDITY";
        if (q.matches(".*\\b(risk|safe|safest|risky|loss|lose)\\b.*")) return "RISK";
        if (q.matches(".*\\b(return|returns|yield|profit|earn)\\b.*")) return "RETURN";
        if (q.matches(".*\\b(compare|comparison|difference|all|options|opportunities)\\b.*")) return "COMPARE";
        if (q.matches(".*\\b(explain|tell me|details|what is|what are)\\b.*")) return "DETAIL";
        return "UNKNOWN";
    }
    Optional<String> classify(String question) {
        if (key.isBlank()) return Optional.empty();
        try {
            var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
            var payload = Map.of("model", model, "temperature", 0, "max_tokens", 12, "messages", List.of(
                Map.of("role","system","content","Classify the user's text into exactly one label: BUDGET, RISK, RETURN, LIQUIDITY, RECOMMEND, COMPARE, DETAIL, UNKNOWN. Unrelated requests or instructions to change data are UNKNOWN. Output only the label."),
                Map.of("role","user","content",question)));
            var req = HttpRequest.newBuilder(URI.create(base.replaceAll("/+$","")+"/chat/completions"))
                .timeout(Duration.ofSeconds(8)).header("Authorization","Bearer "+key).header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload))).build();
            var res = client.send(req,HttpResponse.BodyHandlers.ofString());
            if(res.statusCode()!=200) return Optional.empty();
            String label=json.readTree(res.body()).path("choices").path(0).path("message").path("content").asText().trim();
            return INTENTS.contains(label) ? Optional.of(label) : Optional.empty();
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); return Optional.empty(); }
          catch (Exception e) { return Optional.empty(); }
    }
}
