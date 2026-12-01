
package com.nexusai.nexusai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OpenAIService {

    @Value("${openai.api.key}")
    private String apiKey;

    private final RestClient restClient;

    public OpenAIService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .build();
    }

    public String perguntar(String pergunta, String contexto) {

        Map<String, Object> corpo = Map.of(
                "model", "gpt-4.1-mini",
                "instructions",
                "Você é o NexusAI. Responda em português, usando somente as informações dos documentos fornecidos. "
                        + "Se a resposta não estiver nos documentos, informe claramente que não encontrou essa informação.",
                "input", "CONTEXTO DOS DOCUMENTOS:\n"
                        + contexto
                        + "\n\nPERGUNTA DO USUÁRIO:\n"
                        + pergunta
        );

        Map resposta = restClient.post()
                .uri("/responses")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpo)
                .retrieve()
                .body(Map.class);

        if (resposta == null) {
            throw new IllegalStateException("A OpenAI não retornou uma resposta.");
        }

        var output = (java.util.List<Map<String, Object>>) resposta.get("output");

        if (output == null) {
            throw new IllegalStateException("A resposta da OpenAI não contém resultado.");
        }

        for (Map<String, Object> item : output) {
            if ("message".equals(item.get("type"))) {
                var conteudos = (java.util.List<Map<String, Object>>) item.get("content");

                if (conteudos != null) {
                    for (Map<String, Object> conteudo : conteudos) {
                        if ("output_text".equals(conteudo.get("type"))) {
                            return (String) conteudo.get("text");
                        }
                    }
                }
            }
        }

        throw new IllegalStateException("Não foi possível extrair a resposta da OpenAI.");
    }
}
