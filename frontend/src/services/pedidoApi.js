import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 20000
});

export async function criarPedido(texto) {
  const response = await api.post('/pedido', { texto });
  return response.data;
}

export async function listarPedidos() {
  const response = await api.get('/pedidos');
  return response.data;
}

export async function buscarPedido(id) {
  const response = await api.get(`/pedido/${id}`);
  return response.data;
}

export function extrairMensagemErro(error) {
  if (error.response?.data?.details?.length) {
    return error.response.data.details.join(' ');
  }

  if (error.response?.data?.error) {
    return error.response.data.error;
  }

  if (error.code === 'ECONNABORTED') {
    return 'A API demorou para responder. Tente novamente.';
  }

  if (error.request) {
    return 'Nao foi possivel conectar ao backend em http://localhost:8080.';
  }

  return 'Erro inesperado ao processar o pedido.';
}

