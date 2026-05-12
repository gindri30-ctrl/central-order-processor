package br.com.centralpedidos.service;

import br.com.centralpedidos.dto.AiPedidoResponse;
import br.com.centralpedidos.exception.AiNotConfiguredException;
import br.com.centralpedidos.exception.AiServiceUnavailableException;
import br.com.centralpedidos.exception.InvalidAiResponseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class GroqPedidoParser {

    private static final Logger log = LoggerFactory.getLogger(GroqPedidoParser.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    private final String url;

    public GroqPedidoParser(
            ObjectMapper objectMapper,
            @Value("${groq.api.key:}") String apiKey,
            @Value("${groq.model:llama-3.3-70b-versatile}") String model,
            @Value("${groq.url:https://api.groq.com/openai/v1/chat/completions}") String url
    ) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.model = model;
        this.url = url;
    }

    public AiPedidoResponse interpretar(String texto) {
        if (!StringUtils.hasText(apiKey)) {
            throw new AiNotConfiguredException();
        }

        try {
            String prompt = criarPrompt(texto);
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "temperature", 0,
                    "response_format", Map.of("type", "json_object"),
                    "messages", List.of(
                            Map.of("role", "system", "content", "Voce retorna apenas JSON valido, sem markdown."),
                            Map.of("role", "user", "content", prompt)
                    )
            );

            String response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            String content = extrairConteudo(response);
            return converterResposta(content);
        } catch (RestClientResponseException exception) {
            log.error("Erro da Groq: status={}, body={}", exception.getStatusCode(), exception.getResponseBodyAsString());
            throw new AiServiceUnavailableException("Nao foi possivel consultar a IA. Verifique a chave da Groq e tente novamente.", exception);
        } catch (JsonProcessingException exception) {
            log.error("Erro ao interpretar resposta da IA", exception);
            throw new InvalidAiResponseException("A IA retornou uma resposta fora do formato esperado.", exception);
        } catch (InvalidAiResponseException exception) {
            log.error("Erro ao interpretar resposta da IA", exception);
            throw exception;
        } catch (Exception exception) {
            log.error("Erro ao interpretar resposta da IA", exception);
            throw new InvalidAiResponseException("Nao foi possivel converter a resposta da IA em pedido estruturado", exception);
        }
    }

    private AiPedidoResponse converterResposta(String content) throws JsonProcessingException {
        return objectMapper.readValue(content, AiPedidoResponse.class);
    }

    private String extrairConteudo(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        JsonNode content = root.path("choices").path(0).path("message").path("content");

        if (content.isMissingNode() || content.asText().isBlank()) {
            throw new InvalidAiResponseException("Resposta da Groq nao contem conteudo");
        }

        return limparJson(content.asText());
    }

    private String limparJson(String content) {
        return content
                .replace("```json", "")
                .replace("```", "")
                .trim();
    }

    private String criarPrompt(String texto) {
        // O prompt define o contrato JSON para que o backend possa validar antes de salvar.
        return """
                Voce e um assistente que transforma pedidos em texto livre em JSON estruturado.
                Retorne somente JSON valido, sem markdown e sem explicacoes.

                Data atual: %s

                Formato obrigatorio:
                {
                  "success": true,
                  "cliente": "string",
                  "itens": [
                    {
                      "produto": "string",
                      "quantidade": number,
                      "unidade": "string"
                    }
                  ],
                  "dataEntrega": "YYYY-MM-DD"
                }

                Se nao conseguir identificar pelo menos um produto e uma quantidade, retorne:
                {
                  "success": false,
                  "message": "Nao consegui identificar os dados minimos do pedido. Informe pelo menos produto e quantidade."
                }

                Regras:
                - success deve ser true somente quando houver pelo menos 1 item com produto e quantidade e data de entrega
                - Se nao houver produto ou quantidade, success deve ser false
                - Se o cliente nao for informado, use "desconhecido"
                - Se houver trecho como "para o Joao", "para a Maria" ou "para cliente X", use esse valor como cliente
                - Se a data for "amanha", calcular com base na data atual
                - Interprete datas por extenso, incluindo casos como "segundo sabado de fevereiro de 2027"
                - Se a data vier sem ano, como "10 de janeiro", use a proxima ocorrencia futura com base na data atual
                - dataEntrega deve ser sempre null ou string no formato ISO YYYY-MM-DD, nunca texto por extenso
                - Se nao houver data, usar null
                - Quantidade deve ser numero
                - Produto deve vir sem a quantidade
                - Unidade pode ser "unidade" se nao for identificada
                - Para "quero 5 salgadinhos para segundo sabado de fevereiro de 2027 para o valmas", retorne success true, cliente "valmas", produto "salgadinhos", quantidade 5, unidade "unidade", dataEntrega "2027-02-13"
                - Para "Quero 14 pregos para 10 de janeiro para o jair", retorne success true, cliente "jair", produto "pregos", quantidade 14, unidade "unidade", dataEntrega com a proxima data futura de 10 de janeiro no formato YYYY-MM-DD

                Texto do pedido:
                "%s"
                """.formatted(LocalDate.now(), texto);
    }
}
