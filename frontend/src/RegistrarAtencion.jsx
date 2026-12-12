import { useEffect, useState } from 'react'
import { useApi } from './apiSesion.js'

function fechaHoyIso() {
  const hoy = new Date()
  const mes = String(hoy.getMonth() + 1).padStart(2, '0')
  const dia = String(hoy.getDate()).padStart(2, '0')
  return `${hoy.getFullYear()}-${mes}-${dia}`
}

export default function RegistrarAtencion({ volver, citaPorAtender }) {
  const fetchApi = useApi()
  const [pacientes, setPacientes] = useState([])
  const [pacienteId, setPacienteId] = useState(() => (
    citaPorAtender ? String(citaPorAtender.pacienteId) : ''
  ))
  const [fecha, setFecha] = useState(() => fechaHoyIso())
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [citaCompletada, setCitaCompletada] = useState(false)
  const [confirmacion, setConfirmacion] = useState('')
  const [error, setError] = useState('')
  const fechaMaxima = fechaHoyIso()

  useEffect(() => {
    setPacienteId(citaPorAtender ? String(citaPorAtender.pacienteId) : '')
    setFecha(fechaHoyIso())
    setCitaCompletada(false)
    setConfirmacion('')
    setError('')
  }, [citaPorAtender])

  useEffect(() => {
    const controlador = new AbortController()

    async function cargarPacientes() {
      try {
        const respuesta = await fetchApi('/api/pacientes', {
          signal: controlador.signal,
        })

        if (!respuesta.ok) {
          throw new Error('No se pudieron cargar los pacientes.')
        }

        const datos = await respuesta.json()

        if (!controlador.signal.aborted) {
          setPacientes(datos)
        }
      } catch {
        if (!controlador.signal.aborted) {
          setError('No se pudieron cargar los pacientes. Verifica que Spring Boot esté en ejecución.')
        }
      } finally {
        if (!controlador.signal.aborted) {
          setCargando(false)
        }
      }
    }

    cargarPacientes()

    return () => controlador.abort()
  }, [fetchApi])

  async function guardarAtencion(evento) {
    evento.preventDefault()

    const formulario = evento.currentTarget
    const campos = new FormData(formulario)

    const atencion = {
      pacienteId: Number(pacienteId),
      fecha,
      diagnostico: campos.get('diagnostico').trim(),
      tratamiento: campos.get('tratamiento').trim(),
    }

    if (citaPorAtender) {
      atencion.citaId = citaPorAtender.id
    }

    setGuardando(true)
    setConfirmacion('')
    setError('')

    try {
      const respuesta = await fetchApi('/api/atenciones', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(atencion),
      })

      const datos = await respuesta.json().catch(() => null)

      if (!respuesta.ok) {
        const detalles = Object.values(datos?.detalles ?? {}).join(' ')
        setError(detalles || datos?.mensaje || 'No se pudo registrar la atención.')
        return
      }

      formulario.reset()
      if (citaPorAtender) {
        setCitaCompletada(true)
        setConfirmacion(`Atención registrada y cita #${citaPorAtender.id} marcada como ATENDIDA.`)
      } else {
        setPacienteId('')
        setFecha(fechaHoyIso())
        setConfirmacion('Atención registrada correctamente.')
      }
    } catch {
      setError('No se pudo conectar con el servidor. Inténtalo de nuevo.')
    } finally {
      setGuardando(false)
    }
  }

  const formularioBloqueado = cargando || guardando || pacientes.length === 0 || citaCompletada

  return (
    <main className="seccion-amplia">
      <div className="encabezado-seccion">
        <h1>Registrar atención clínica</h1>
        {volver && (
          <button type="button" className="btn-secundario" onClick={volver} disabled={guardando}>
            {citaPorAtender ? '← Volver a Citas' : '← Ver Historial'}
          </button>
        )}
      </div>

      {citaPorAtender && (
        <p className="confirmacion" role="status">
          Atendiendo cita <strong>#{citaPorAtender.id}</strong> — Paciente: <strong>{citaPorAtender.pacienteNombre}</strong> ({citaPorAtender.fecha} {citaPorAtender.hora?.slice(0, 5)})
        </p>
      )}

      {cargando && (
        <p role="status">Cargando pacientes…</p>
      )}

      {!cargando && pacientes.length === 0 && !error && (
        <p role="status">
          No hay pacientes registrados. Primero debes registrar un paciente.
        </p>
      )}

      <form onSubmit={guardarAtencion}>
        <div className="campo-cita">
          <label htmlFor="atencion-paciente">Paciente</label>

          <select
            id="atencion-paciente"
            name="pacienteId"
            value={pacienteId}
            onChange={(evento) => setPacienteId(evento.target.value)}
            disabled={formularioBloqueado || Boolean(citaPorAtender)}
            required>
            <option value="" disabled>
              Selecciona un paciente
            </option>

            {pacientes.map((paciente) => (
              <option key={paciente.id} value={paciente.id}>
                {paciente.nombre} {paciente.apellidos} ({paciente.dni})
              </option>
            ))}
          </select>
        </div>

        <label>
          Fecha de atención
          <input
            name="fecha"
            type="date"
            max={fechaMaxima}
            value={fecha}
            onChange={(evento) => setFecha(evento.target.value)}
            disabled={guardando || citaCompletada}
            required
          />
        </label>

        <label>
          Diagnóstico
          <textarea
            name="diagnostico"
            maxLength={2000}
            rows={4}
            placeholder="Describe el diagnóstico del paciente"
            disabled={guardando || citaCompletada}
            required
          />
        </label>

        <label>
          Tratamiento
          <textarea
            name="tratamiento"
            maxLength={2000}
            rows={4}
            placeholder="Describe el tratamiento realizado"
            disabled={guardando || citaCompletada}
            required
          />
        </label>

        <button
          type="submit"
          disabled={formularioBloqueado}>
          {guardando ? 'Guardando…' : (citaPorAtender ? 'Guardar atención y finalizar cita' : 'Registrar atención')}
        </button>
      </form>

      {confirmacion && (
        <p className="confirmacion" role="status">
          {confirmacion}
        </p>
      )}

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
    </main>
  )
}
