import { useEffect, useState } from 'react'
import { leerRespuesta, useApi } from './apiSesion.js'

const formatoFecha = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

export default function PortalPaciente({ sesion, cerrarSesion }) {
  const fetchApi = useApi()
  const [notificaciones, setNotificaciones] = useState([])
  const [cargando, setCargando] = useState(true)
  const [errorLista, setErrorLista] = useState('')
  const [marcandoId, setMarcandoId] = useState(null)
  const [version, setVersion] = useState(0)
  const [preferencia, setPreferencia] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [errorPreferencia, setErrorPreferencia] = useState('')
  const sinLeer = notificaciones.filter(({ leida }) => !leida).length

  useEffect(() => {
    const controlador = new AbortController()
    const { signal } = controlador
    fetchApi('/api/notificaciones', { signal })
      .then((respuesta) => leerRespuesta(respuesta, 'No se pudieron cargar tus recordatorios.'))
      .then((datos) => { if (!signal.aborted) setNotificaciones(datos) })
      .catch((error) => { if (!signal.aborted) setErrorLista(error.message) })
      .finally(() => { if (!signal.aborted) setCargando(false) })
    return () => controlador.abort()
  }, [fetchApi, version])

  function actualizarLista() {
    setCargando(true)
    setErrorLista('')
    setVersion((actual) => actual + 1)
  }

  async function marcarLeida(id) {
    setMarcandoId(id)
    setErrorLista('')
    try {
      const respuesta = await fetchApi(`/api/notificaciones/${id}/leer`, { method: 'PATCH' })
      const actualizada = await leerRespuesta(respuesta, 'No se pudo marcar el recordatorio como leído.')
      setNotificaciones((actuales) => actuales.map((item) => item.id === id ? actualizada : item))
    } catch (error) {
      setErrorLista(error.message)
    } finally {
      setMarcandoId(null)
    }
  }

  async function guardarPreferencia(recibirRecordatorios) {
    setGuardando(true)
    setErrorPreferencia('')
    try {
      const respuesta = await fetchApi('/api/preferencias/recordatorios', {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ recibirRecordatorios }),
      })
      await leerRespuesta(respuesta, 'No se pudo actualizar tu preferencia.')
      setPreferencia(recibirRecordatorios)
    } catch (error) {
      setErrorPreferencia(error.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div className="app-layout">
      <header className="app-header">
        <div className="app-header-contenido">
          <div className="app-branding"><h1>Salud Bucal</h1></div>
          <div className="sesion-acciones">
            <span>{sesion.nombreCompleto || sesion.username} · Paciente</span>
            <button type="button" className="nav-btn" onClick={cerrarSesion}>Cerrar sesión</button>
          </div>
        </div>
      </header>

      <div className="app-cuerpo">
        <main className="seccion-amplia portal-paciente" aria-labelledby="titulo-recordatorios">
          <div className="encabezado-seccion">
            <h2 id="titulo-recordatorios">Mis recordatorios</h2>
            <button type="button" className="btn-secundario" onClick={actualizarLista} disabled={cargando || marcandoId !== null}>
              Actualizar
            </button>
          </div>
          <div className="grid-dos-columnas portal-columnas">
            <section className="tarjeta-lista" aria-labelledby="titulo-notificaciones">
              <h3 id="titulo-notificaciones">Notificaciones de citas</h3>
              {cargando && <p role="status">Cargando recordatorios…</p>}
              {errorLista && <p className="error" role="alert">{errorLista}</p>}
              {!cargando && !errorLista && notificaciones.length === 0 && <p>Todavía no tienes recordatorios.</p>}
              {notificaciones.length > 0 && (
                <>
                  <p className="portal-contador" role="status">{sinLeer === 1 ? '1 recordatorio sin leer' : `${sinLeer} recordatorios sin leer`}</p>
                  <ul className="portal-lista">
                    {notificaciones.map(({ id, mensaje, fechaCreacion, fechaEnvio, leida }) => {
                      const fecha = fechaEnvio || fechaCreacion
                      const momento = new Date(fecha)
                      return (
                        <li key={id}>
                          <div>
                            <p>{mensaje}</p>
                            {fecha && !Number.isNaN(momento.getTime()) && (
                              <time dateTime={fecha}>{formatoFecha.format(momento)}</time>
                            )}
                          </div>
                          {leida
                            ? <span className="usuario-estado">Leído</span>
                            : <button type="button" className="btn-sm btn-secundario" disabled={cargando || marcandoId !== null} onClick={() => marcarLeida(id)}>
                                {marcandoId === id ? 'Guardando…' : 'Marcar como leído'}
                              </button>}
                        </li>
                      )
                    })}
                  </ul>
                </>
              )}
            </section>

            <section className="tarjeta-formulario" aria-labelledby="titulo-preferencia" aria-busy={guardando}>
              <h3 id="titulo-preferencia">Preferencia de recordatorios</h3>
              <div className="portal-preferencia">
                <button type="button" disabled={guardando} onClick={() => guardarPreferencia(true)}>
                  Activar recordatorios
                </button>
                <button type="button" className="btn-secundario" disabled={guardando} onClick={() => guardarPreferencia(false)}>
                  Desactivar recordatorios
                </button>
              </div>
              {guardando && <p role="status">Guardando preferencia…</p>}
              {errorPreferencia && <p className="error" role="alert">{errorPreferencia}</p>}
              {!guardando && !errorPreferencia && preferencia !== null && (
                <p className="confirmacion" role="status">Recordatorios {preferencia ? 'activados' : 'desactivados'}.</p>
              )}
            </section>
          </div>
        </main>
      </div>
    </div>
  )
}
