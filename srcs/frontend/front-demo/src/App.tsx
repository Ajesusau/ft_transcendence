import { useState } from 'react'

function App() {
  // 1. Estado para guardar lo que escribe el usuario en la caja de texto
  const [nombre, setNombre] = useState('')
  const [mensajeRespuesta, setMensajeRespuesta] = useState('')

  // 2. Función que se ejecuta al pulsar el botón "Guardar Usuario"
  const enviarUsuario = async () => {
    if (!nombre.trim()) {
      alert('Por favor escribe un nombre primero.')
      return
    }

    try {
      // Petición HTTP POST enviando el nombre al Backend
      const respuesta = await fetch('/bank/usuarios', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ nombre: nombre }),
      })

      const texto = await respuesta.text()
      setMensajeRespuesta(texto) // Mostrar respuesta del servidor
      setNombre('') // Limpiar la caja de texto
    } catch (error) {
      console.error('Error:', error)
      setMensajeRespuesta('Error al conectar con el servidor')
    }
  }

  return (
    <div style={{ padding: '40px', fontFamily: 'Arial, sans-serif' }}>
      <h1>Registro de Usuarios - Transcendence</h1>

      <div style={{ padding: '20px', border: '1px solid #ccc', borderRadius: '8px', maxWidth: '400px' }}>
        <h3>Añadir nuevo usuario</h3>

        {/* CAJA DE TEXTO (INPUT) */}
        <input
          type="text"
          placeholder="Escribe un nombre..."
          value={nombre}
          onChange={(e) => setNombre(e.target.value)}
          style={{ padding: '10px', width: '80%', marginBottom: '10px', fontSize: '16px' }}
        />

        <br />

        {/* BOTÓN */}
        <button
          onClick={enviarUsuario}
          style={{ padding: '10px 20px', backgroundColor: '#007bff', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '16px' }}
        >
          Guardar Usuario
        </button>

        {/* MENSAJE DE RESPUESTA */}
        {mensajeRespuesta && (
          <p style={{ marginTop: '15px', color: 'green', fontWeight: 'bold' }}>
            {mensajeRespuesta}
          </p>
        )}
      </div>
    </div>
  )
}

export default App
