package br.com.centralpedidos.service;

import br.com.centralpedidos.dto.AiPedidoItemResponse;
import br.com.centralpedidos.dto.AiPedidoResponse;
import br.com.centralpedidos.dto.PedidoItemResponse;
import br.com.centralpedidos.dto.PedidoResponse;
import br.com.centralpedidos.dto.PedidoTextoRequest;
import br.com.centralpedidos.exception.InvalidAiResponseException;
import br.com.centralpedidos.exception.PedidoNotFoundException;
import br.com.centralpedidos.model.Pedido;
import br.com.centralpedidos.model.PedidoItem;
import br.com.centralpedidos.repository.PedidoRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final GroqPedidoParser groqPedidoParser;

    public PedidoService(
            PedidoRepository pedidoRepository,
            GroqPedidoParser groqPedidoParser
    ) {
        this.pedidoRepository = pedidoRepository;
        this.groqPedidoParser = groqPedidoParser;
    }

    @Transactional
    public PedidoResponse criarPedido(PedidoTextoRequest request) {
        String texto = request.texto().trim();

        AiPedidoResponse pedidoInterpretado = groqPedidoParser.interpretar(texto);
        validarRespostaDaIa(pedidoInterpretado);

        Pedido pedido = new Pedido();
        pedido.setCliente(normalizarCliente(pedidoInterpretado.cliente()));
        pedido.setTextoOriginal(texto);
        pedido.setDataEntrega(parseDataEntrega(pedidoInterpretado.dataEntrega()));
        pedido.setCreatedAt(Instant.now());

        pedidoInterpretado.itens().forEach(itemDto -> pedido.addItem(criarItem(itemDto)));

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {
        return pedidoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new PedidoNotFoundException(id));
    }

    private PedidoItem criarItem(AiPedidoItemResponse itemDto) {
        PedidoItem item = new PedidoItem();
        item.setProduto(itemDto.produto().trim());
        item.setQuantidade(itemDto.quantidade());
        item.setUnidade(normalizarUnidade(itemDto.unidade()));
        return item;
    }

    private void validarRespostaDaIa(AiPedidoResponse resposta) {
        if (resposta == null) {
            rejeitar("A IA nao retornou uma resposta valida");
        }

        if (!Boolean.TRUE.equals(resposta.success())) {
            rejeitar(mensagemDeRejeicao(resposta));
        }

        if (resposta.itens() == null || resposta.itens().isEmpty()) {
            rejeitar("Informe pelo menos um item com produto e quantidade.");
        }

        for (AiPedidoItemResponse item : resposta.itens()) {
            if (item.produto() == null || item.produto().isBlank()) {
                rejeitar("Informe o produto de todos os itens.");
            }

            if (item.quantidade() == null || item.quantidade() <= 0) {
                rejeitar("Informe uma quantidade maior que zero para todos os itens.");
            }
        }
    }

    private void rejeitar(String motivo) {
        throw new InvalidAiResponseException(motivo);
    }

    private String mensagemDeRejeicao(AiPedidoResponse resposta) {
        if (resposta.message() == null || resposta.message().isBlank()) {
            return "Nao consegui identificar os dados minimos do pedido. Informe pelo menos produto, quantidade e data de entrega.";
        }

        return resposta.message();
    }

    private String normalizarCliente(String cliente) {
        return cliente == null || cliente.isBlank() ? "desconhecido" : cliente.trim();
    }

    private String normalizarUnidade(String unidade) {
        return unidade == null || unidade.isBlank() ? "unidade" : unidade.trim();
    }

    private LocalDate parseDataEntrega(String dataEntrega) {
        if (dataEntrega == null || dataEntrega.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(dataEntrega, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            rejeitar("Data de entrega deve estar no formato YYYY-MM-DD");
            return null;
        }
    }

    private PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente(),
                pedido.getTextoOriginal(),
                pedido.getDataEntrega(),
                pedido.getCreatedAt(),
                pedido.getItens().stream().map(this::toItemResponse).toList()
        );
    }

    private PedidoItemResponse toItemResponse(PedidoItem item) {
        return new PedidoItemResponse(
                item.getId(),
                item.getProduto(),
                item.getQuantidade(),
                item.getUnidade()
        );
    }
}
