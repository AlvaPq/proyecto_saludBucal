import { useEffect, useRef, useState } from 'react'
import { useApi } from './apiSesion.js'

export default function ReprogramarCita({ cita, cerrar, alGuardar }) {
  const fetchApi = useApi()
  const [fechaMinima] = useState(() => {
    const hoy = new Date()
    const mes = String(hoy.getMonth() + 1).padStart(2, '0')
    const dia = String(hoy.getDate()).padStart(2, '0')
    return `${hoy.getFullYear()}-${mes}-${dia}`
  })
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const horaActual = cita.hora.slice(0, 5)
  const campoFecha = useRef(null)

  useEffect(() => {
    campoFecha.current?.focus()
  }, [])

  async function guardar(evento) {
    evento.preventDefault()
    const campos = new FormData(evento.currentTarget)
    const nuevaFecha = campos.get('nuevaFecha')
    const nuevaHora = campos.get('nuevaHora')

    if (nuevaFecha === cita.fecha && nuevaHora === horaActual) {
      setError('Elige una fecha u hora distinta de la actual.')
      return
    }

    setGuardando(true)
    setError('')
    const parametros = new URLSearchParams({ nuevaFecha, nuevaHora })

    try {
      const respuesta = await fetchApi(`/api/citas/${cita.id}/reprogramar?${parametros}`, {
        method: 'PATCH',
      })
      const datos = await respuesta.json().catch(() => null)

      if (!respuesta.ok) {
        const detalles = Object.values(datos?.detalles ?? {}).join(' ')
        setError(detalles || datos?.mensaje || 'No se pudo reprogramar la cita.')
        return
      }

      alGuardar(datos)
    } catch {
      setError('No se pudo conectar con el servidor. Inténtalo de nuevo.')
    } finally {
      setGuardando(false)
    }
  }

  return (
    <section className="panel-reprogramar" aria-labelledby="titulo-reprogramar">
      <h2 id="titulo-reprogramar">Reprogramar cita #{cita.id}</h2>
      <p>{cita.pacienteNombre} · {cita.odontologoNombre} · {cita.fecha} a las {horaActual}</p>

      <form onSubmit={guardar} aria-busy={guardando}>
        <div className="campos-reprogramar">
          <label>
            Nueva fecha
            <input ref={campoFecha} name="nuevaFecha" type="date" min={fechaMinima} defaultValue={cita.fecha}
              disabled={guardando} required />
          </label>
          <label>
            Nueva hora
            <input name="nuevaHora" type="time" defaultValue={horaActual} disabled={guardando} required />
          </label>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="acciones-cita">
          <button type="submit" disabled={guardando}>
            {guardando ? 'Guardando…' : 'Guardar horario'}
          </button>
          <button type="button" className="btn-secundario" onClick={cerrar} disabled={guardando}>
            Cerrar formulario
          </button>
        </div>
      </form>
    </section>
  )
}
