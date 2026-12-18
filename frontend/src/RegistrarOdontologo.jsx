import { useEffect, useRef, useState } from 'react'
import { leerRespuesta, useApi } from './apiSesion.js'

function normalizar(texto) {
  return texto
    .trim()
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
}

async function obtenerOdontologos(fetchApi, signal) {
  const respuesta = await fetchApi('/api/odontologos', { signal })
  if (!respuesta.ok) throw new Error('No se pudo cargar la lista de odontólogos.')
  return respuesta.json()
}

export default function RegistrarOdontologo({ volver, puedeRegistrar }) {
  const fetchApi = useApi()
  const [odontologos, setOdontologos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [confirmacion, setConfirmacion] = useState('')
  const [error, setError] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [editando, setEditando] = useState(null)
  const tituloFormulario = useRef(null)

  useEffect(() => {
    const controlador = new AbortController()
    const { signal } = controlador

    async function cargarOdontologos() {
      try {
        const datos = await obtenerOdontologos(fetchApi, signal)
        if (!signal.aborted) setOdontologos(datos)
      } catch {
        if (!signal.aborted) setError('No se pudo cargar la lista de odontólogos.')
      } finally {
        if (!signal.aborted) setCargando(false)
      }
    }

    cargarOdontologos()
    return () => controlador.abort()
  }, [fetchApi])

  function elegirOdontologo(odontologo) {
    setEditando(odontologo)
    setConfirmacion('')
    setError('')
    tituloFormulario.current?.focus()
  }

  async function guardarOdontologo(evento) {
    evento.preventDefault()
    const formulario = evento.currentTarget
    const campos = new FormData(formulario)
    const nuevo = {
      dni: campos.get('dni').trim(),
      nombres: campos.get('nombres').trim(),
      apellidos: campos.get('apellidos').trim(),
    }

    setConfirmacion('')
    setError('')
    setGuardando(true)

    try {
      const ruta = editando ? `/api/odontologos/${editando.id}` : '/api/odontologos'
      const accion = editando ? 'actualizar' : 'registrar'
      const respuesta = await fetchApi(ruta, {
        method: editando ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(nuevo),
      })

      const guardado = await leerRespuesta(respuesta, `No se pudo ${accion} el odontólogo.`)
      if (editando) {
        setOdontologos((lista) => lista.map((odontologo) => odontologo.id === guardado.id ? guardado : odontologo))
        setEditando(null)
        setConfirmacion(`Datos de ${guardado.nombres} ${guardado.apellidos} actualizados.`)
      } else {
        setOdontologos((lista) => [...lista, guardado])
        formulario.reset()
        setConfirmacion(`Odontólogo(a) ${guardado.nombres} ${guardado.apellidos} registrado(a) correctamente.`)
      }
    } catch (fallo) {
      setError(fallo.message)
    } finally {
      setGuardando(false)
    }
  }

  const criterio = normalizar(busqueda)
  const filtrados = odontologos.filter((o) => {
    const completo = normalizar(`${o.nombres} ${o.apellidos}`)
    return o.dni.includes(criterio) || completo.includes(criterio)
  })

  return (
    <main className="seccion-amplia">
      <div className="encabezado-seccion">
        <h1>Gestión de Odontólogos</h1>
        {volver && (
          <button type="button" className="btn-secundario" onClick={volver}>
            ← Volver
          </button>
        )}
      </div>

      {error && <p className="error" role="alert">{error}</p>}
      <div className={puedeRegistrar ? 'grid-dos-columnas' : undefined}>
        {puedeRegistrar && (
          <section className="tarjeta-formulario">
            <h2 ref={tituloFormulario} tabIndex={-1}>{editando ? 'Editar odontólogo' : 'Registrar odontólogo'}</h2>
            <form key={editando?.id ?? 'nuevo'} onSubmit={guardarOdontologo} aria-busy={guardando}>
              <label>
                DNI
                <input
                  name="dni"
                  defaultValue={editando?.dni}
                  inputMode="numeric"
                  pattern="[0-9]{8}"
                  maxLength={8}
                  placeholder="8 dígitos"
                  disabled={guardando}
                  required
                />
              </label>

              <label>
                Nombres
                <input name="nombres" defaultValue={editando?.nombres} maxLength={100} placeholder="Ej. Carlos Alberto" disabled={guardando} required />
              </label>

              <label>
                Apellidos
                <input name="apellidos" defaultValue={editando?.apellidos} maxLength={100} placeholder="Ej. Mendoza Vargas" disabled={guardando} required />
              </label>

              <button type="submit" disabled={guardando || cargando}>
                {guardando ? 'Guardando…' : editando ? 'Guardar cambios' : 'Guardar odontólogo'}
              </button>
              {editando && (
                <button type="button" className="btn-secundario" disabled={guardando} onClick={() => elegirOdontologo(null)}>
                  Cancelar edición
                </button>
              )}
            </form>
            {confirmacion && <p className="confirmacion" role="status">{confirmacion}</p>}
          </section>
        )}

        <section className="tarjeta-lista">
          <h2>Odontólogos del Staff ({odontologos.length})</h2>
          <input
            type="search"
            placeholder="Buscar por DNI o apellido…"
            value={busqueda}
            onChange={(e) => setBusqueda(e.target.value)}
          />

          {cargando && <p>Cargando odontólogos…</p>}

          {!cargando && !error && filtrados.length === 0 && (
            <p className="mensaje-vacio">No hay odontólogos que coincidan con la búsqueda.</p>
          )}

          {!cargando && filtrados.length > 0 && (
            <div className="tabla-contenedor">
              <table>
                <thead>
                  <tr>
                    <th>DNI</th>
                    <th>Nombres y Apellidos</th>
                    {puedeRegistrar && <th>Acción</th>}
                  </tr>
                </thead>
                <tbody>
                  {filtrados.map((o) => (
                    <tr key={o.id}>
                      <td><strong>{o.dni}</strong></td>
                      <td>{o.nombres} {o.apellidos}</td>
                      {puedeRegistrar && (
                        <td>
                          <button
                            type="button"
                            className="btn-sm btn-secundario"
                            aria-label={`Editar a ${o.nombres} ${o.apellidos}`}
                            disabled={guardando}
                            onClick={() => elegirOdontologo(o)}
                          >
                            Editar
                          </button>
                        </td>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  )
}
