package br.com.centralpedidos.dto;

import java.util.List;

public record AiPedidoResponse(
        Boolean success,
        String message,
        String cliente,
        List<AiPedidoItemResponse> itens,
        String dataEntrega
) {
}

