import { useEffect, useState } from 'react'
import { useApi } from './apiSesion.js'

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
  const [enEdicion, setEnEdicion] = useState(null)
  const [dni, setDni] = useState('')
  const [nombres, setNombres] = useState('')
  const [apellidos, setApellidos] = useState('')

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

  function iniciarEdicion(odontologo) {
    setConfirmacion('')
    setError('')
    setEnEdicion(odontologo)
    setDni(odontologo.dni)
    setNombres(odontologo.nombres)
    setApellidos(odontologo.apellidos)
  }

  function cancelarEdicion() {
    setEnEdicion(null)
    setDni('')
    setNombres('')
    setApellidos('')
  }

  async function guardarOdontologo(evento) {
    evento.preventDefault()
    const payload = {
      dni: dni.trim(),
      nombres: nombres.trim(),
      apellidos: apellidos.trim(),
    }

    setConfirmacion('')
    setError('')
    setGuardando(true)

    const esEdicion = Boolean(enEdicion)
    const ruta = esEdicion ? `/api/odontologos/${enEdicion.id}` : '/api/odontologos'
    const metodo = esEdicion ? 'PUT' : 'POST'

    try {
      const respuesta = await fetchApi(ruta, {
        method: metodo,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })

      if (respuesta.ok) {
        const guardado = await respuesta.json()
        if (esEdicion) {
          setOdontologos((actuales) =>
            actuales.map((o) => (o.id === guardado.id ? guardado : o))
          )
          cancelarEdicion()
          setConfirmacion(`Odontólogo(a) ${guardado.nombres} ${guardado.apellidos} actualizado(a) correctamente.`)
        } else {
          setDni('')
          setNombres('')
          setApellidos('')
          setOdontologos((actuales) => [...actuales, guardado])
          setConfirmacion(`Odontólogo(a) ${guardado.nombres} ${guardado.apellidos} registrado(a) correctamente.`)
        }
        return
      }

      const datos = await respuesta.json().catch(() => null)
      if (respuesta.status === 409) {
        setError(datos?.mensaje || 'Ya existe un odontólogo con ese DNI.')
      } else if (respuesta.status === 400) {
        const detalles = Object.values(datos?.detalles ?? {}).join(' ')
        setError(detalles || datos?.mensaje || 'Datos no válidos.')
      } else {
        setError(esEdicion ? 'No se pudo actualizar el odontólogo.' : 'No se pudo registrar el odontólogo.')
      }
    } catch {
      setError('Error de conexión con el servidor.')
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
            <h2>{enEdicion ? 'Editar Odontólogo' : 'Registrar Odontólogo'}</h2>
            <form onSubmit={guardarOdontologo}>
              <label>
                DNI
                <input
                  name="dni"
                  inputMode="numeric"
                  pattern="[0-9]{8}"
                  maxLength={8}
                  placeholder="8 dígitos"
                  value={dni}
                  onChange={(e) => setDni(e.target.value)}
                  disabled={guardando}
                  required
                />
              </label>

              <label>
                Nombres
                <input
                  name="nombres"
                  maxLength={100}
                  placeholder="Ej. Carlos Alberto"
                  value={nombres}
                  onChange={(e) => setNombres(e.target.value)}
                  disabled={guardando}
                  required
                />
              </label>

              <label>
                Apellidos
                <input
                  name="apellidos"
                  maxLength={100}
                  placeholder="Ej. Mendoza Vargas"
                  value={apellidos}
                  onChange={(e) => setApellidos(e.target.value)}
                  disabled={guardando}
                  required
                />
              </label>

              <div className="acciones-encabezado">
                <button type="submit" disabled={guardando}>
                  {guardando ? 'Guardando…' : (enEdicion ? 'Guardar Cambios' : 'Guardar Odontólogo')}
                </button>
                {enEdicion && (
                  <button type="button" className="btn-secundario" onClick={cancelarEdicion} disabled={guardando}>
                    Cancelar
                  </button>
                )}
              </div>

              {confirmacion && <p className="confirmacion" role="status">{confirmacion}</p>}
            </form>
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
                    {puedeRegistrar && <th>Acciones</th>}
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
                            className="btn-secundario btn-sm"
                            disabled={guardando}
                            onClick={() => iniciarEdicion(o)}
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
