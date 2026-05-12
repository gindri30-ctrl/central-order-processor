import { Card, CardContent, Chip, Divider, Typography } from '@mui/material';

function OrderResultCard({ pedido }) {
  if (!pedido) {
    return null;
  }

  return (
    <Card variant="outlined" className="border-mint/30">
      <CardContent className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <Typography variant="overline" color="text.secondary">
              Pedido estruturado
            </Typography>
            <Typography variant="h6" className="break-words">
              Cliente: {pedido.cliente}
            </Typography>
          </div>
          <Chip color="secondary" label={`#${pedido.id}`} />
        </div>

        <Divider />

        <div className="grid gap-3 sm:grid-cols-2">
          <div>
            <Typography variant="body2" color="text.secondary">
              Data de entrega
            </Typography>
            <Typography>{pedido.dataEntrega || 'Nao informada'}</Typography>
          </div>
          <div>
            <Typography variant="body2" color="text.secondary">
              Criado em
            </Typography>
            <Typography>{new Date(pedido.createdAt).toLocaleString('pt-BR')}</Typography>
          </div>
        </div>

        <div className="space-y-2">
          <Typography variant="subtitle2">Itens</Typography>
          <div className="grid gap-2">
            {pedido.itens.map((item) => (
              <div key={item.id} className="rounded border border-slate-200 bg-slate-50 p-3">
                <Typography className="break-words" fontWeight={600}>
                  {item.produto}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {item.quantidade} {item.unidade}
                </Typography>
              </div>
            ))}
          </div>
        </div>

        <div>
          <Typography variant="body2" color="text.secondary">
            Texto original
          </Typography>
          <Typography className="break-words">{pedido.textoOriginal}</Typography>
        </div>
      </CardContent>
    </Card>
  );
}

export default OrderResultCard;

