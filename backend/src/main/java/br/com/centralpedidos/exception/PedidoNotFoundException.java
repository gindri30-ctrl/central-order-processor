package br.com.centralpedidos.exception;

public class PedidoNotFoundException extends RuntimeException {

    public PedidoNotFoundException(Long id) {
        super("Pedido nao encontrado: " + id);
    }
}

