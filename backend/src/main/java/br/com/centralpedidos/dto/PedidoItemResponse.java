package br.com.centralpedidos.dto;

public record PedidoItemResponse(
        Long id,
        String produto,
        Integer quantidade,
        String unidade
) {
}

