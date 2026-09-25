import { useState } from 'react';

export default function App() {
  const [mensaje, setMensaje] = useState('Esperando...');
  const [saldo1, setSaldo1] = useState('');
  const [saldo2, setSaldo2] = useState('');

  const enviar = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault(); 

    const formulario = new FormData(e.currentTarget);
    const d1 = formulario.get('origen') as string;
    const d2 = formulario.get('destino') as string;
    const d3 = formulario.get('cantidad') as string;

    // 1. ESPERAMOS a que la transferencia se complete
    const resTransferencia = await fetch(`/bank/transferencia?cuentaDestino=${d2}&cuentaOrigen=${d1}&cantidad=${d3}`);
    setMensaje(await resTransferencia.text());

    // 2. AHORA SÍ, pedimos los saldos nuevos (el backend ya los actualizó)
    const saldo1Response = await fetch(`/bank/saldo?cuenta=1`);
    setSaldo1(await saldo1Response.text());

    const saldo2Response = await fetch(`/bank/saldo?cuenta=2`);
    setSaldo2(await saldo2Response.text());
  };

  return (
    <div>
      <form onSubmit={enviar}>
        <input name="origen" placeholder="Origen" />
        <input name="destino" placeholder="Destino" />
        <input name="cantidad" placeholder="Cantidad" />
        <button type="submit">Transferir</button>
      </form>
      <p>{mensaje}</p>
      <p>Saldo cuenta 1: {saldo1}</p>
      <p>Saldo cuenta 2: {saldo2}</p>
    </div>
  );
}