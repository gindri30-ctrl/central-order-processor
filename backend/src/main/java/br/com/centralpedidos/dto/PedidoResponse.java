package br.com.centralpedidos.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PedidoResponse(
        Long id,
        String cliente,
        String textoOriginal,
        LocalDate dataEntrega,
        Instant createdAt,
        List<PedidoItemResponse> itens
) {
}

