import { useState, useEffect } from 'react'

function App() {
  const [mensaje, setMensaje] = useState('Esperando al servidor...')

  useEffect(() => {
    fetch('http://localhost:8080/api/hola')
        .then(respuesta => {
          if (!respuesta.ok) {
            throw new Error('Error en la respuesta del servidor');
          }
          return respuesta.text();
        })
        .then(texto => {
          setMensaje(texto);
        })
        .catch(error => {
          console.error('Fallo de conexión:', error);
          setMensaje('Error: No se pudo conectar con el servidor Java');
        });
  }, []);

  return (
      <div style={{ padding: '40px', fontFamily: 'Arial, sans-serif' }}>
        <h1>Prueba de Integración: Front y Back</h1>
        <div style={{ padding: '20px', border: '2px solid #ccc', borderRadius: '10px', backgroundColor: '#f9f9f9' }}>
          <h2>El backend dice:</h2>
          <p style={{ color: 'blue', fontSize: '24px', fontWeight: 'bold' }}>
            {mensaje}
          </p>
        </div>
      </div>
  )
}

export default App