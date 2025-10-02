package com.safelabel.ai;

import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OpenAiClient {

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.base.url:https://api.openai.com/v1}")
    private String baseUrl;

    private final OkHttpClient httpClient = new OkHttpClient();

    public String chat(String model, String payloadJson) throws IOException {
        RequestBody body = RequestBody.create(payloadJson, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(body)
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("OpenAI error: " + response.code() + " - " + (response.body() != null ? response.body().string() : ""));
            }
            return response.body() != null ? response.body().string() : "";
        }
    }
}


