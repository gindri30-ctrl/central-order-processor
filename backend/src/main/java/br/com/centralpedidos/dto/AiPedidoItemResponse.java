package br.com.centralpedidos.dto;

public record AiPedidoItemResponse(
        String produto,
        Integer quantidade,
        String unidade
) {
}

