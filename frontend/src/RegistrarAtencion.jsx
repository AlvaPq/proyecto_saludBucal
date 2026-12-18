
import { useEffect, useState } from 'react'
import { leerRespuesta, useApi } from './apiSesion.js'

export default function RegistrarAtencion({ volver, citaPorAtender }) {
  const fetchApi = useApi()
  const [pacientes, setPacientes] = useState([])
  const [cargando, setCargando] = useState(!citaPorAtender)
  const [guardando, setGuardando] = useState(false)
  const [confirmacion, setConfirmacion] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    if (citaPorAtender) return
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
  }, [citaPorAtender, fetchApi])

  async function guardarAtencion(evento) {
    evento.preventDefault()

    const formulario = evento.currentTarget
    const campos = new FormData(formulario)

    const atencion = {
      pacienteId: citaPorAtender?.pacienteId ?? Number(campos.get('pacienteId')),
      fecha: campos.get('fecha'),
      diagnostico: campos.get('diagnostico').trim(),
      tratamiento: campos.get('tratamiento').trim(),
    }
    if (citaPorAtender) atencion.citaId = citaPorAtender.id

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

      await leerRespuesta(respuesta, 'No se pudo registrar la atención.')
      formulario.reset()
      setConfirmacion(citaPorAtender
        ? `Atención registrada. La cita #${citaPorAtender.id} quedó atendida.`
        : 'Atención registrada correctamente.')
    } catch (fallo) {
      setError(fallo.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <main className="seccion-amplia">
      <div className="encabezado-seccion">
        <h1>Registrar atención clínica</h1>
        {volver && (
          <button type="button" className="btn-secundario" onClick={volver} disabled={guardando}>
            {citaPorAtender ? '← Volver a citas' : '← Ver Historial'}
          </button>
        )}
      </div>

      {cargando && (
        <p role="status">Cargando pacientes…</p>
      )}

      {citaPorAtender && (
        <p>
          <strong>{citaPorAtender.pacienteNombre}</strong>
          {' · Cita #'}{citaPorAtender.id}{' · '}{citaPorAtender.fecha}{' a las '}{citaPorAtender.hora.slice(0, 5)}
        </p>
      )}

      {!citaPorAtender && !cargando && pacientes.length === 0 && !error && (
        <p role="status">
          No hay pacientes registrados. Primero debes registrar un paciente.
        </p>
      )}

      {!(citaPorAtender && confirmacion) && (
        <form onSubmit={guardarAtencion} aria-busy={guardando}>
          {!citaPorAtender && (
            <div className="campo-cita">
              <label htmlFor="atencion-paciente">Paciente</label>

              <select
                id="atencion-paciente"
                name="pacienteId"
                defaultValue=""
                disabled={cargando || guardando || pacientes.length === 0}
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
          )}

          <label>
            Fecha de atención
            <input
              name="fecha"
              type="date"
              disabled={guardando}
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
              disabled={guardando}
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
              disabled={guardando}
              required
            />
          </label>

          <button
            type="submit"
            disabled={guardando || (!citaPorAtender && (cargando || pacientes.length === 0))}>
            {guardando ? 'Guardando…' : 'Registrar atención'}
          </button>
        </form>
      )}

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
