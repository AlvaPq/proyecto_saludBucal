import { useEffect, useState } from 'react'
import { useApi } from './apiSesion.js'
import ReprogramarCita from './ReprogramarCita.jsx'

function formatearHora(horaStr) {
  if (!horaStr) return ''
  return horaStr.slice(0, 5)
}

function opcionesDe(citas, claveId, claveNombre) {
  const opciones = new Map(citas.map((cita) => [cita[claveId], cita[claveNombre]]))
  return Array.from(opciones).sort((a, b) => a[1].localeCompare(b[1], 'es') || a[0] - b[0])
}

export default function ConsultarCitas({ irAProgramar, volver, puedeGestionar, puedeAtender, alAtender }) {
  const fetchApi = useApi()
  const [citas, setCitas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mensajeAccion, setMensajeAccion] = useState('')
  const [filtroEstado, setFiltroEstado] = useState('TODAS')
  const [filtroFecha, setFiltroFecha] = useState('')
  const [filtroPaciente, setFiltroPaciente] = useState('')
  const [filtroOdontologo, setFiltroOdontologo] = useState('')
  const [citaEnEdicion, setCitaEnEdicion] = useState(null)
  const [procesandoId, setProcesandoId] = useState(null)

  useEffect(() => {
    const controlador = new AbortController()
    const { signal } = controlador

    async function cargarCitas() {
      try {
        const respuesta = await fetchApi('/api/citas', { signal })
        if (!respuesta.ok) throw new Error('Error al obtener citas')
        const datos = await respuesta.json()
        if (!signal.aborted) setCitas(datos)
      } catch {
        if (!signal.aborted) setError('No se pudo cargar la lista de citas.')
      } finally {
        if (!signal.aborted) setCargando(false)
      }
    }

    cargarCitas()
    return () => controlador.abort()
  }, [fetchApi])

  async function cancelarCita(id) {
    if (!window.confirm('¿Seguro que deseas cancelar esta cita?')) return

    setProcesandoId(id)
    setMensajeAccion('')
    setError('')

    try {
      const respuesta = await fetchApi(`/api/citas/${id}/cancelar`, {
        method: 'PATCH',
      })

      if (respuesta.ok) {
        const citaActualizada = await respuesta.json()
        setCitas((anteriores) =>
          anteriores.map((c) => (c.id === id ? citaActualizada : c))
        )
        setMensajeAccion(`Cita #${id} cancelada con éxito.`)
      } else {
        const err = await respuesta.json().catch(() => null)
        setError(err?.mensaje || 'No se pudo cancelar la cita.')
      }
    } catch {
      setError('Error al comunicarse con el servidor.')
    } finally {
      setProcesandoId(null)
    }
  }

  function guardarHorario(actualizada) {
    setCitas((lista) => lista.map((cita) => cita.id === actualizada.id ? actualizada : cita))
    setCitaEnEdicion(null)
    setMensajeAccion(`Cita #${actualizada.id} reprogramada correctamente.`)
  }

  const pacientes = opcionesDe(citas, 'pacienteId', 'pacienteNombre')
  const odontologos = opcionesDe(citas, 'odontologoId', 'odontologoNombre')
  const citasFiltradas = citas.filter((cita) => (
    (filtroEstado === 'TODAS' || cita.estado === filtroEstado)
    && (!filtroFecha || cita.fecha === filtroFecha)
    && (!filtroPaciente || String(cita.pacienteId) === filtroPaciente)
    && (!filtroOdontologo || String(cita.odontologoId) === filtroOdontologo)
  )).sort((a, b) => a.fecha.localeCompare(b.fecha) || a.hora.localeCompare(b.hora) || a.id - b.id)

  return (
    <main className="seccion-amplia">
      <div className="encabezado-seccion">
        <div>
          <h1>Control de Citas Odontológicas</h1>
          <p className="subtitulo">Visualiza, filtra y gestiona las citas programadas</p>
        </div>
        <div className="acciones-encabezado">
          {irAProgramar && (
            <button type="button" onClick={irAProgramar}>
              + Programar Cita
            </button>
          )}
          {volver && (
            <button type="button" className="btn-secundario" onClick={volver}>
              ← Volver
            </button>
          )}
        </div>
      </div>

      <div className="filtros-barra">
        <div className="campo-cita">
          <label htmlFor="filtro-estado">Estado</label>
          <select id="filtro-estado" value={filtroEstado} onChange={(e) => setFiltroEstado(e.target.value)}>
            <option value="TODAS">Todas ({citas.length})</option>
            <option value="PROGRAMADA">Programadas ({citas.filter(c => c.estado === 'PROGRAMADA').length})</option>
            <option value="ATENDIDA">Atendidas ({citas.filter(c => c.estado === 'ATENDIDA').length})</option>
            <option value="CANCELADA">Canceladas ({citas.filter(c => c.estado === 'CANCELADA').length})</option>
          </select>
        </div>
        <div className="campo-cita">
          <label htmlFor="filtro-fecha">Fecha</label>
          <input id="filtro-fecha" type="date" value={filtroFecha} onChange={(evento) => setFiltroFecha(evento.target.value)} />
        </div>
        <div className="campo-cita">
          <label htmlFor="filtro-paciente">Paciente</label>
          <select id="filtro-paciente" value={filtroPaciente} onChange={(evento) => setFiltroPaciente(evento.target.value)}>
            <option value="">Todos los pacientes</option>
            {pacientes.map(([id, nombre]) => <option key={id} value={id}>{nombre}</option>)}
          </select>
        </div>
        <div className="campo-cita">
          <label htmlFor="filtro-odontologo">Odontólogo</label>
          <select id="filtro-odontologo" value={filtroOdontologo} onChange={(evento) => setFiltroOdontologo(evento.target.value)}>
            <option value="">Todos los odontólogos</option>
            {odontologos.map(([id, nombre]) => <option key={id} value={id}>{nombre}</option>)}
          </select>
        </div>
      </div>

      {citaEnEdicion && (
        <ReprogramarCita
          cita={citaEnEdicion}
          cerrar={() => setCitaEnEdicion(null)}
          alGuardar={guardarHorario}
        />
      )}

      {mensajeAccion && <p className="confirmacion" role="status">{mensajeAccion}</p>}
      {error && <p className="error" role="alert">{error}</p>}
      {cargando && <p role="status">Cargando citas…</p>}

      {!cargando && !error && citasFiltradas.length === 0 && (
        <p className="mensaje-vacio">No hay citas que coincidan con los filtros.</p>
      )}

      {!cargando && citasFiltradas.length > 0 && (
        <div className="tabla-contenedor">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Fecha</th>
                <th>Hora</th>
                <th>Paciente</th>
                <th>Odontólogo</th>
                <th>Estado</th>
                {(puedeGestionar || puedeAtender) && <th>Acciones</th>}
              </tr>
            </thead>
            <tbody>
              {citasFiltradas.map((c) => (
                <tr key={c.id}>
                  <td>#{c.id}</td>
                  <td><strong>{c.fecha}</strong></td>
                  <td>{formatearHora(c.hora)}</td>
                  <td>{c.pacienteNombre}</td>
                  <td>{c.odontologoNombre}</td>
                  <td>
                    <span className={`badge badge-${c.estado.toLowerCase()}`}>
                      {c.estado}
                    </span>
                  </td>
                  {(puedeGestionar || puedeAtender) && (
                    <td>
                      {c.estado === 'PROGRAMADA' ? (
                        <div className="acciones-cita">
                          {puedeAtender && alAtender && (
                            <button
                              type="button"
                              className="btn-sm"
                              onClick={() => alAtender(c)}
                            >
                              Atender
                            </button>
                          )}
                          {puedeGestionar && (
                            <>
                              <button
                                type="button"
                                className="btn-secundario btn-sm"
                                disabled={procesandoId !== null || Boolean(citaEnEdicion)}
                                onClick={() => {
                                  setError('')
                                  setMensajeAccion('')
                                  setCitaEnEdicion(c)
                                }}
                              >
                                Reprogramar
                              </button>
                              <button
                                type="button"
                                className="btn-peligro btn-sm"
                                disabled={procesandoId !== null || Boolean(citaEnEdicion)}
                                onClick={() => cancelarCita(c.id)}
                              >
                                {procesandoId === c.id ? 'Cancelando…' : 'Cancelar'}
                              </button>
                            </>
                          )}
                        </div>
                      ) : (
                        <span className="texto-muted">—</span>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  )
}
