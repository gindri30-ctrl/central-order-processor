import RefreshIcon from '@mui/icons-material/Refresh';
import { Alert, Button, CircularProgress, Typography } from '@mui/material';
import { useEffect, useState } from 'react';
import OrderForm from '../components/OrderForm.jsx';
import OrderResultCard from '../components/OrderResultCard.jsx';
import OrdersTable from '../components/OrdersTable.jsx';
import { buscarPedido, criarPedido, extrairMensagemErro, listarPedidos } from '../services/pedidoApi.js';

function HomePage() {
  const [texto, setTexto] = useState('');
  const [pedidoAtual, setPedidoAtual] = useState(null);
  const [pedidos, setPedidos] = useState([]);
  const [loading, setLoading] = useState(false);
  const [loadingLista, setLoadingLista] = useState(false);
  const [erro, setErro] = useState('');

  async function carregarPedidos() {
    setLoadingLista(true);
    setErro('');

    try {
      const data = await listarPedidos();
      setPedidos(data);
    } catch (error) {
      setErro(extrairMensagemErro(error));
    } finally {
      setLoadingLista(false);
    }
  }

  useEffect(() => {
    carregarPedidos();
  }, []);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setErro('');

    try {
      const pedido = await criarPedido(texto);
      setPedidoAtual(pedido);
      setTexto('');
      await carregarPedidos();
    } catch (error) {
      setErro(extrairMensagemErro(error));
    } finally {
      setLoading(false);
    }
  }

  async function handleSelectPedido(id) {
    setLoading(true);
    setErro('');

    try {
      const pedido = await buscarPedido(id);
      setPedidoAtual(pedido);
    } catch (error) {
      setErro(extrairMensagemErro(error));
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="min-h-screen bg-paper text-ink">
      <section className="mx-auto grid max-w-6xl gap-6 px-4 py-8 md:grid-cols-[1fr_1.1fr]">
        <div className="space-y-6">
          <div className="space-y-2">
            <Typography variant="h4" component="h1" fontWeight={700}>
              Central Inteligente de Processamento de Pedidos
            </Typography>
            <Typography color="text.secondary">
              Digite um pedido em linguagem natural e transforme em dados estruturados.
            </Typography>
          </div>

          {erro && <Alert severity="error">{erro}</Alert>}

          <OrderForm
            texto={texto}
            onTextoChange={setTexto}
            onSubmit={handleSubmit}
            loading={loading}
          />

          {loading && (
            <div className="flex items-center gap-3 text-slate-600">
              <CircularProgress size={22} />
              <span>Processando pedido...</span>
            </div>
          )}
        </div>

        <div className="space-y-6">
          <OrderResultCard pedido={pedidoAtual} />

          <div className="space-y-3">
            <div className="flex items-center justify-between gap-3">
              <Typography variant="h6" component="h2" fontWeight={700}>
                Pedidos
              </Typography>
              <Button
                variant="outlined"
                size="small"
                startIcon={<RefreshIcon />}
                onClick={carregarPedidos}
                disabled={loadingLista}
              >
                Atualizar
              </Button>
            </div>
            <OrdersTable pedidos={pedidos} onSelect={handleSelectPedido} />
          </div>
        </div>
      </section>
    </main>
  );
}

export default HomePage;

