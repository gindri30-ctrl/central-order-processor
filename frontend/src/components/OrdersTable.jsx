import VisibilityIcon from '@mui/icons-material/Visibility';
import {
  IconButton,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Tooltip,
  Typography
} from '@mui/material';

function OrdersTable({ pedidos, onSelect }) {
  return (
    <TableContainer component={Paper} variant="outlined">
      <Table size="small">
        <TableHead>
          <TableRow>
            <TableCell>ID</TableCell>
            <TableCell>Cliente</TableCell>
            <TableCell>Entrega</TableCell>
            <TableCell>Itens</TableCell>
            <TableCell align="right">Detalhes</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          {pedidos.length === 0 && (
            <TableRow>
              <TableCell colSpan={5}>
                <Typography color="text.secondary">Nenhum pedido processado ainda.</Typography>
              </TableCell>
            </TableRow>
          )}
          {pedidos.map((pedido) => (
            <TableRow key={pedido.id} hover>
              <TableCell>{pedido.id}</TableCell>
              <TableCell className="max-w-40 truncate">{pedido.cliente}</TableCell>
              <TableCell>{pedido.dataEntrega || '-'}</TableCell>
              <TableCell>{pedido.itens.length}</TableCell>
              <TableCell align="right">
                <Tooltip title="Ver detalhes">
                  <IconButton aria-label="Ver detalhes" onClick={() => onSelect(pedido.id)}>
                    <VisibilityIcon />
                  </IconButton>
                </Tooltip>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </TableContainer>
  );
}

export default OrdersTable;

