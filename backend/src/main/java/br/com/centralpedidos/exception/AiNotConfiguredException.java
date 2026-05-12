package br.com.centralpedidos.exception;

public class AiNotConfiguredException extends RuntimeException {

    public AiNotConfiguredException() {
        super("Servico de IA nao configurado. Defina a variavel de ambiente GROQ_API_KEY para interpretar pedidos em linguagem natural.");
    }
}
