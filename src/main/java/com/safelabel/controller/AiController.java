package com.safelabel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safelabel.ai.OpenAiClient;
import com.safelabel.dto.response.ApiResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping(value = "/vision/label-assess", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> analyzeLabelImage(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "context", required = false) String context,
            @RequestPart(value = "model", required = false) String model
    ) throws Exception {
        String useModel = (model == null || model.isBlank()) ? "gpt-4o" : model;
        String hint = (context == null ? "" : context);

        // Encode image as data URL
        String mime = file.getContentType() == null ? "image/png" : file.getContentType();
        String b64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());
        String dataUrl = "data:" + mime + ";base64," + b64;

        String system = "You are a Kenyan food labeling compliance expert. " +
                "Analyze the uploaded label image: perform OCR and layout inspection, " +
                "list missing mandatory elements (e.g., net weight, batch, storage), ingredient order issues, allergen declaration, FoP warning need, and any claim risks. " +
                "Cite Kenya/EAC standards succinctly (e.g., DEAS 38:2024, DEAS 1247:2024) when helpful. " +
                "Return a concise assessment with bullet points and a short final verdict.";

        var payload = Map.of(
                "model", useModel,
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of(
                                "role", "user",
                                "content", List.of(
                                        Map.of("type", "text", "text", (hint.isBlank() ? "Label image for assessment (Kenya)." : ("Context: " + hint))),
                                        Map.of("type", "image_url", "image_url", Map.of("url", dataUrl))
                                )
                        )
                )
        );

        try {
            String result = openAiClient.chat(useModel, mapper.writeValueAsString(payload));
            var root = mapper.readTree(result);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isEmpty()) {
                content = root.path("choices").path(0).path("text").asText("No content returned");
            }
            return ResponseEntity.ok(ApiResponse.success(content));
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "OpenAI request failed";
            String errorBody = msg.contains(" - ") ? msg.substring(msg.indexOf(" - ") + 3) : msg;
            var resp = ApiResponse.<String>builder()
                    .success(false)
                    .message("OpenAI error")
                    .data(errorBody)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();
            return ResponseEntity.status(502).body(resp);
        }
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
            String errorBody = msg.contains(" - ") ? msg.substring(msg.indexOf(" - ") + 3) : msg;
            var resp = ApiResponse.<String>builder()
                    .success(false)
                    .message("OpenAI error")
                    .data(errorBody)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();
            return ResponseEntity.status(502).body(resp);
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


