package br.com.centralpedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record PedidoTextoRequest(
        @NotBlank(message = "O texto do pedido e obrigatorio")
        String texto
) {
}

