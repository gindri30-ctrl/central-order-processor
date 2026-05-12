import SendIcon from '@mui/icons-material/Send';
import { Button, TextField } from '@mui/material';

function OrderForm({ texto, onTextoChange, onSubmit, loading }) {
  return (
    <form className="space-y-4" onSubmit={onSubmit}>
      <TextField
        label="Pedido em texto livre"
        value={texto}
        onChange={(event) => onTextoChange(event.target.value)}
        placeholder="Quero 10 caixas de leite integral e 5 fardos de agua para entrega amanha"
        multiline
        minRows={5}
        fullWidth
      />
      <Button
        type="submit"
        variant="contained"
        size="large"
        startIcon={<SendIcon />}
        disabled={loading || !texto.trim()}
      >
        {loading ? 'Processando...' : 'Processar pedido'}
      </Button>
    </form>
  );
}

export default OrderForm;

