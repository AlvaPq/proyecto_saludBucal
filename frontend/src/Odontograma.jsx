import { useEffect, useState } from 'react'
import { useApi } from './apiSesion.js'

export default function Odontograma() {
  const fetchApi = useApi()

  const [pacientes, setPacientes] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [pacienteSeleccionado, setPacienteSeleccionado] = useState(null)
  const [piezaSeleccionada, setPiezaSeleccionada] = useState(null)
  const [estadoDental, setEstadoDental] = useState('')
const [observacion, setObservacion] = useState('')
const [fecha, setFecha] = useState(new Date().toISOString().slice(0, 10))
const [guardando, setGuardando] = useState(false)
const [confirmacion, setConfirmacion] = useState('')
const [registros, setRegistros] = useState([])
const [cargandoRegistros, setCargandoRegistros] = useState(false)
const [evolucion, setEvolucion] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function cargarPacientes() {
      try {
        const respuesta = await fetchApi('/api/pacientes')

        if (!respuesta.ok) {
          throw new Error('No se pudo cargar la lista de pacientes.')
        }

        const datos = await respuesta.json()
        setPacientes(datos)
      } catch {
        setError('No se pudo cargar la lista de pacientes.')
      } finally {
        setCargando(false)
      }
    }

    cargarPacientes()
  }, [fetchApi])
useEffect(() => {
  if (!pacienteSeleccionado) {
    setRegistros([])
    return
  }

  async function cargarOdontograma() {
    setCargandoRegistros(true)
    setError('')

    try {
      const respuesta = await fetchApi(
        `/api/odontogramas/paciente/${pacienteSeleccionado.id}`
      )

      if (!respuesta.ok) {
        throw new Error('No se pudo consultar el odontograma.')
      }

      const datos = await respuesta.json()
      setRegistros(datos)
    } catch (error) {
      setError(error.message || 'Error al consultar el odontograma.')
      setRegistros([])
    } finally {
      setCargandoRegistros(false)
    }
  }

  cargarOdontograma()
}, [pacienteSeleccionado, fetchApi])
const criterio = busqueda.trim().toLowerCase()
const resultados = pacientes.filter((paciente) => {
  const nombre = `${paciente.nombre} ${paciente.apellidos}`.toLowerCase()
  return (
    paciente.dni.includes(criterio) ||
    nombre.includes(criterio)
  )
})

function obtenerEstadoPieza(numeroPieza) {
  return registros.find(
    (registro) => registro.numeroPieza === numeroPieza
  )
}
const piezasSuperioresDerechas = [18, 17, 16, 15, 14, 13, 12, 11]
const piezasSuperioresIzquierdas = [21, 22, 23, 24, 25, 26, 27, 28]
const piezasInferioresDerechas = [48, 47, 46, 45, 44, 43, 42, 41]
const piezasInferioresIzquierdas = [31, 32, 33, 34, 35, 36, 37, 38]
const piezasTemporalesSuperioresDerechas = [55, 54, 53, 52, 51]
const piezasTemporalesSuperioresIzquierdas = [61, 62, 63, 64, 65]
const piezasTemporalesInferioresDerechas = [85, 84, 83, 82, 81]
const piezasTemporalesInferioresIzquierdas = [71, 72, 73, 74, 75]
async function registrarEstadoDental() {
  if (!pacienteSeleccionado || !piezaSeleccionada || !estadoDental || !fecha) {
    setError('Selecciona un paciente, una pieza dental, un estado y una fecha.')
    return
  }

  setGuardando(true)
  setError('')
  setConfirmacion('')

  try {
    const respuesta = await fetchApi('/api/odontogramas', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        pacienteId: pacienteSeleccionado.id,
        numeroPieza: piezaSeleccionada,
        estado: estadoDental,
        observacion: observacion.trim() || null,
        fecha,
        atencionId: null,
      }),
    })

    const datos = await respuesta.json().catch(() => null)

    if (!respuesta.ok) {
      throw new Error(datos?.mensaje || 'No se pudo registrar el estado dental.')
      
    }
    const respuestaActualizada = await fetchApi(
  `/api/odontogramas/paciente/${pacienteSeleccionado.id}`
)

if (respuestaActualizada.ok) {
  const registrosActualizados = await respuestaActualizada.json()
  setRegistros(registrosActualizados)
}

    setConfirmacion(`Se registró correctamente la pieza ${piezaSeleccionada}.`)
    setObservacion('')
  } catch (error) {
    setError(error.message || 'No se pudo conectar con el servidor.')
  } finally {
    setGuardando(false)
  }
}
  return (
    <main className="seccion-amplia">
      <div className="encabezado-seccion">
        <div>
          <h1>Odontograma digital</h1>
          <p className="subtitulo">
            Selecciona un paciente para consultar y registrar su evolución dental.
          </p>
        </div>
      </div>

      <section className="tarjeta-formulario">
        <h2>Seleccionar paciente</h2>

        <label>
          Buscar por DNI, nombre o apellido
          <input
            type="search"
            value={busqueda}
            onChange={(evento) => {
              setBusqueda(evento.target.value)
              setPacienteSeleccionado(null)
            }}
            placeholder="Escribe el DNI o nombre..."
          />
        </label>

        {cargando && <p>Cargando pacientes...</p>}
        {error && <p className="error">{error}</p>}

        {!cargando && !error && busqueda.trim() && (
          <div className="tabla-pacientes">
            <table>
              <thead>
                <tr>
                  <th>DNI</th>
                  <th>Paciente</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                {resultados.map((paciente) => (
                  <tr key={paciente.id}>
                    <td>{paciente.dni}</td>
                    <td>{paciente.nombre} {paciente.apellidos}</td>
                    <td>
                      <button
                        type="button"
                        className="btn-secundario btn-sm"
                        onClick={() => setPacienteSeleccionado(paciente)}
                      >
                        Seleccionar
                      </button>
                    </td>
                  </tr>
                ))}
                {resultados.length === 0 && (
                  <tr>
                    <td colSpan="3">No se encontraron pacientes.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {pacienteSeleccionado && (
        <section className="tarjeta-lista" style={{ marginTop: '1.5rem' }}>
          <h2>Paciente seleccionado</h2>
          <p>
            <strong>Nombre:</strong>{' '}
            {pacienteSeleccionado.nombre} {pacienteSeleccionado.apellidos}
          </p>
          <p>
            <strong>DNI:</strong> {pacienteSeleccionado.dni}
          </p>
          <p>
            <strong>ID:</strong> {pacienteSeleccionado.id}
          </p>
          <div className="odontograma-contenedor">
  <h2>Odontograma</h2>

  <p className="subtitulo">Dentición permanente</p>

  <div className="odontograma-fila">
    {[...piezasSuperioresDerechas, ...piezasSuperioresIzquierdas].map((pieza) => (
      <button
        key={pieza}
        type="button"
        className={`pieza-dental ${piezaSeleccionada === pieza ? 'pieza-seleccionada' : ''}`}
onClick={() => setPiezaSeleccionada(pieza)}
      >
        {obtenerEstadoPieza(pieza)?.estado && (
  <span className="pieza-estado">
    {obtenerEstadoPieza(pieza).estado}
  </span>
)}
        {pieza}
      </button>
    ))}
  </div>

  <div className="odontograma-fila">
    {[...piezasInferioresDerechas, ...piezasInferioresIzquierdas].map((pieza) => (
      <button
        key={pieza}
        type="button"
              className={`pieza-dental ${piezaSeleccionada === pieza ? 'pieza-seleccionada' : ''}`}
onClick={() => setPiezaSeleccionada(pieza)}
      >
        {obtenerEstadoPieza(pieza)?.estado && (
  <span className="pieza-estado">
    {obtenerEstadoPieza(pieza).estado}
  </span>
)}
        {pieza}
      </button>
    ))}
  </div>

  <p className="subtitulo" style={{ marginTop: '2rem' }}>Dentición temporal</p>

  <div className="odontograma-fila odontograma-temporal">
    {[...piezasTemporalesSuperioresDerechas, ...piezasTemporalesSuperioresIzquierdas].map((pieza) => (
      <button
        key={pieza}
        type="button"
        className={`pieza-dental ${piezaSeleccionada === pieza ? 'pieza-seleccionada' : ''}`}
onClick={() => setPiezaSeleccionada(pieza)}
      >
        {obtenerEstadoPieza(pieza)?.estado && (
  <span className="pieza-estado">
    {obtenerEstadoPieza(pieza).estado}
  </span>
)}
        {pieza}
      </button>
    ))}
  </div>

  <div className="odontograma-fila odontograma-temporal">
    {[...piezasTemporalesInferioresDerechas, ...piezasTemporalesInferioresIzquierdas].map((pieza) => (
      <button
        key={pieza}
        type="button"
        className={`pieza-dental ${piezaSeleccionada === pieza ? 'pieza-seleccionada' : ''}`}
onClick={() => setPiezaSeleccionada(pieza)}
      >
        {obtenerEstadoPieza(pieza)?.estado && (
  <span className="pieza-estado">
    {obtenerEstadoPieza(pieza).estado}
  </span>
)}
        {pieza}
      </button>
    ))}
  </div>
</div>
<div className="tarjeta-formulario" style={{ marginTop: '1.5rem' }}>
  <h2>Registrar estado dental</h2>

  {piezaSeleccionada ? (
    <p>
      <strong>Pieza seleccionada:</strong> {piezaSeleccionada}
    </p>
  ) : (
    <p className="texto-muted">Selecciona una pieza dental para continuar.</p>
  )}

  <form
    onSubmit={(evento) => {
      evento.preventDefault()
      registrarEstadoDental()
    }}
  >
    <label>
      Estado dental
      <select
        value={estadoDental}
        onChange={(evento) => setEstadoDental(evento.target.value)}
        required
      >
        <option value="">Selecciona un estado</option>
        <option value="SANO">Sano</option>
        <option value="CARIES">Caries</option>
        <option value="RESTAURACION">Restauración</option>
        <option value="FRACTURA">Fractura</option>
        <option value="AUSENTE">Ausente</option>
        <option value="EXTRACCION">Extracción</option>
        <option value="CORONA">Corona</option>
        <option value="ENDODONCIA">Endodoncia</option>
        <option value="OTRO">Otro</option>
      </select>
    </label>

    <label>
      Observación
      <textarea
        value={observacion}
        onChange={(evento) => setObservacion(evento.target.value)}
        maxLength={1000}
        placeholder="Describe los hallazgos o el tratamiento..."
      />
    </label>

    <label>
      Fecha del registro
      <input
        type="date"
        value={fecha}
        onChange={(evento) => setFecha(evento.target.value)}
        required
      />
    </label>

    <button
      type="submit"
      disabled={guardando || !piezaSeleccionada || !estadoDental}
    >
      {guardando ? 'Registrando...' : 'Registrar estado dental'}
    </button>
  </form>

  {confirmacion && <p className="confirmacion">{confirmacion}</p>}
  {error && <p className="error">{error}</p>}
</div>
<div className="tarjeta-lista" style={{ marginTop: '1.5rem' }}>
  <h2>Historial de evolución dental</h2>

  {cargandoRegistros && <p>Cargando registros...</p>}

  {!cargandoRegistros && registros.length === 0 && (
    <p className="texto-muted">
      Este paciente todavía no tiene registros odontológicos.
    </p>
  )}

  {!cargandoRegistros && registros.length > 0 && (
    <div className="tabla-pacientes">
      <table>
        <thead>
          <tr>
            <th>Fecha</th>
            <th>Pieza dental</th>
            <th>Estado</th>
            <th>Observación</th>
          </tr>
        </thead>
        <tbody>
          {registros.map((registro) => (
            <tr key={registro.id}>
              <td>{registro.fecha}</td>
              <td>{registro.numeroPieza}</td>
              <td>{registro.estado}</td>
              <td>{registro.observacion || 'Sin observaciones'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )}
</div>
        </section>
      )}
    </main>
  )
}