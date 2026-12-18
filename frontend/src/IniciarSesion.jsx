import { useState } from 'react'

export default function IniciarSesion({ alIngresar, aviso }) {
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState('')
  const [mostrarContrasena, setMostrarContrasena] = useState(false)

  async function iniciarSesion(evento) {
    evento.preventDefault()
    const formulario = evento.currentTarget
    const campos = new FormData(formulario)
    const username = campos.get('username').trim()
    const password = campos.get('password')

    setError('')
    if (!username) {
      setError('Ingresa tu usuario.')
      return
    }

    setEnviando(true)
    try {
      const respuesta = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      })
      const datos = await respuesta.json().catch(() => null)

      if (respuesta.status === 401) {
        setError('Usuario o contraseña incorrectos.')
        return
      }

      if (!respuesta.ok || !datos?.token || !datos?.rol) {
        setError(datos?.mensaje || 'No se pudo iniciar sesión. Verifica que el servidor esté en ejecución.')
        return
      }

      alIngresar(datos)
    } catch {
      setError('No se pudo conectar con el servidor. Inténtalo de nuevo.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="acceso">
      <main className="acceso-tarjeta" aria-labelledby="titulo-acceso">
        <div className="acceso-panel">
          <div className="acceso-identidad">
            <span className="acceso-simbolo" aria-hidden="true">+</span>
            <p className="acceso-marca">Salud Bucal</p>
          </div>
        </div>

        <div className="acceso-contenido">
          <header className="acceso-encabezado">
            <p>Personal y pacientes</p>
            <h1 id="titulo-acceso">Iniciar sesión</h1>
          </header>

          {aviso && !error && <p role="status" className="acceso-aviso">{aviso}</p>}

          <form onSubmit={iniciarSesion} aria-busy={enviando}>
            <label>
              Usuario
              <input name="username" autoComplete="username" autoCapitalize="none" required />
            </label>
            <div className="acceso-campo">
              <label htmlFor="contrasena-acceso">Contraseña</label>
              <div className="acceso-contrasena">
                <input
                  id="contrasena-acceso"
                  name="password"
                  type={mostrarContrasena ? 'text' : 'password'}
                  autoComplete="current-password"
                  required
                />
                <button
                  type="button"
                  className="acceso-ver"
                  aria-label={mostrarContrasena ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                  onClick={() => setMostrarContrasena((visible) => !visible)}
                >
                  {mostrarContrasena ? 'Ocultar' : 'Mostrar'}
                </button>
              </div>
            </div>
            {error && <p className="acceso-error" role="alert">{error}</p>}
            <button className="acceso-enviar" type="submit" disabled={enviando}>
              {enviando ? 'Ingresando…' : 'Entrar'}
              <span aria-hidden="true">→</span>
            </button>
          </form>
        </div>
      </main>
    </div>
  )
}
