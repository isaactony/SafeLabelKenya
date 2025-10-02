package com.safelabel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safelabel.ai.OpenAiClient;
import com.safelabel.dto.response.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final OpenAiClient openAiClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping(value = "/regulation/parse", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> parseRegulation(@RequestBody Map<String, Object> body) throws Exception {
        String text = (String) body.getOrDefault("text", "");
        String model = (String) body.getOrDefault("model", "gpt-4o-mini");
        String prompt = "Extract labeling rules from the following text and output concise JSON objects (rule, applies_to, field_required, source).";

        String payload = mapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a Kenyan food labeling compliance expert."),
                        Map.of("role", "user", "content", prompt + "\n\n" + text)
                )
        ));

        String result = openAiClient.chat(model, payload);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping(value = "/assistant/qa", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> assistantQa(@RequestBody Map<String, Object> body) throws Exception {
        String question = (String) body.getOrDefault("question", "");
        String context = (String) body.getOrDefault("context", "");
        String model = (String) body.getOrDefault("model", "gpt-4o-mini");
        String payload = mapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a Kenyan food labeling compliance expert. Cite rules succinctly."),
                        Map.of("role", "user", "content", context + "\nQuestion: " + question)
                )
        ));
        try {
            String result = openAiClient.chat(model, payload);
            var root = mapper.readTree(result);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isEmpty()) {
                content = root.path("choices").path(0).path("text").asText("");
                if (content.isEmpty()) {
                    content = root.path("error").path("message").asText("No content returned");
                }
            }
            return ResponseEntity.ok(ApiResponse.success(content));
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "OpenAI request failed";
            return ResponseEntity.status(502).body(ApiResponse.error(msg));
        }
    }

    @PostMapping(value = "/generator/text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> generateText(@RequestBody Map<String, Object> body) throws Exception {
        String instruction = (String) body.getOrDefault("instruction", "Generate a compliant ingredient list for bread.");
        String model = (String) body.getOrDefault("model", "gpt-4o-mini");
        String payload = mapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "You generate compliant label copy for Kenya/EAC."),
                        Map.of("role", "user", "content", instruction)
                )
        ));
        String result = openAiClient.chat(model, payload);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping(value = "/compare/jurisdictions", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> compareJurisdictions(@RequestBody Map<String, Object> body) throws Exception {
        String topic = (String) body.getOrDefault("topic", "Bread labeling requirements");
        String model = (String) body.getOrDefault("model", "gpt-4o-mini");
        String payload = mapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "Summarize differences across KE/EAC rules accurately and concisely."),
                        Map.of("role", "user", "content", "Compare Kenya vs EAC for: " + topic)
                )
        ));
        String result = openAiClient.chat(model, payload);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping(value = "/claims/explain", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<String>> explainClaim(@RequestBody Map<String, Object> body) throws Exception {
        String claim = (String) body.getOrDefault("claim", "low sugar");
        String facts = mapper.writeValueAsString(body.getOrDefault("nutritional_info", Map.of()));
        String model = (String) body.getOrDefault("model", "gpt-4o-mini");
        String payload = mapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "Explain if claims are compliant in Kenya; cite rule and threshold."),
                        Map.of("role", "user", "content", "Claim: " + claim + "\nFacts: " + facts)
                )
        ));
        String result = openAiClient.chat(model, payload);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}


