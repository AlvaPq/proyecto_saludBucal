import { useCallback, useState } from 'react'
import IniciarSesion from './IniciarSesion.jsx'
import { ApiSesion } from './apiSesion.js'
import RegistrarPaciente from './RegistrarPaciente.jsx'
import ConsultarPacientes from './ConsultarPacientes.jsx'
import RegistrarOdontologo from './RegistrarOdontologo.jsx'
import ProgramarCita from './ProgramarCita.jsx'
import ConsultarCitas from './ConsultarCitas.jsx'
import RegistrarAtencion from './RegistrarAtencion.jsx'
import HistorialAtenciones from './HistorialAtenciones.jsx'
import GestionUsuarios from './GestionUsuarios.jsx'
import Odontograma from './Odontograma.jsx'
import PortalPaciente from './PortalPaciente.jsx'

export default function App() {
  const [acceso, setAcceso] = useState({ sesion: null, aviso: '' })
  const { sesion, aviso } = acceso
  const fetchApi = useCallback(async (ruta, opciones = {}) => {
    const headers = new Headers(opciones.headers)
    headers.set('Authorization', `Bearer ${sesion.token}`)
    const respuesta = await fetch(ruta, { ...opciones, headers })

    if (respuesta.status === 401) {
      setAcceso((actual) => actual.sesion === sesion
        ? { sesion: null, aviso: 'Tu sesión dejó de ser válida. Vuelve a iniciar sesión.' }
        : actual)
    }

    return respuesta
  }, [sesion])

  if (!sesion) {
    return <IniciarSesion aviso={aviso} alIngresar={(datos) => setAcceso({ sesion: datos, aviso: '' })} />
  }

  return (
    <ApiSesion.Provider value={fetchApi}>
      {sesion.rol === 'PACIENTE'
        ? <PortalPaciente sesion={sesion} cerrarSesion={cerrarSesion} />
        : <PanelSalud sesion={sesion} cerrarSesion={cerrarSesion} />}
    </ApiSesion.Provider>
  )

  function cerrarSesion() {
    setAcceso({ sesion: null, aviso: '' })
  }
}

const nombresRoles = {
  ADMIN: 'Administrador',
  RECEPCIONISTA: 'Recepción',
  ODONTOLOGO: 'Odontología',
}

function PanelSalud({ sesion, cerrarSesion }) {
  const [pantalla, setPantalla] = useState('citas')
  const [citaPorAtender, setCitaPorAtender] = useState(null)
  const esAdministrador = sesion.rol === 'ADMIN'
  const puedeGestionar = esAdministrador || sesion.rol === 'RECEPCIONISTA'
  const puedeRegistrarAtenciones = sesion.rol === 'ODONTOLOGO'

  function abrirAtencion(cita = null) {
    setCitaPorAtender(cita)
    setPantalla('atencion')
  }

  return (
    <div className="app-layout">
      <header className="app-header">
        <div className="app-header-contenido">
          <div className="app-branding">
            <span style={{ fontSize: '1.7rem' }}>🦷</span>
            <div>
              <h1>Salud Bucal</h1>
            </div>
          </div>

          <nav className="app-nav" aria-label="Navegación principal">
            <button
              type="button"
              className={`nav-btn ${pantalla === 'citas' || pantalla === 'programar-cita' ? 'activo' : ''}`}
              onClick={() => setPantalla('citas')}
            >
              📅 Citas
            </button>
            <button
              type="button"
              className={`nav-btn ${pantalla === 'registro-paciente' || pantalla === 'consulta-pacientes' ? 'activo' : ''}`}
              onClick={() => setPantalla('consulta-pacientes')}
            >
              👤 Pacientes
            </button>
            <button
              type="button"
              className={`nav-btn ${pantalla === 'odontologos' ? 'activo' : ''}`}
              onClick={() => setPantalla('odontologos')}
            >
              👨‍⚕️ Odontólogos
            </button>
            <button
              type="button"
              className={`nav-btn ${pantalla === 'atencion' || pantalla === 'historial' ? 'activo' : ''}`}
              onClick={() => setPantalla('historial')}
            >
              📋 Atenciones
            </button>
            {esAdministrador && (
              <button
                type="button"
                className={`nav-btn ${pantalla === 'usuarios' ? 'activo' : ''}`}
                aria-current={pantalla === 'usuarios' ? 'page' : undefined}
                onClick={() => setPantalla('usuarios')}
              >
                Usuarios
              </button>
            )}
            {puedeRegistrarAtenciones && (
              <button
                type="button"
                className={`nav-btn ${pantalla === 'odontograma' ? 'activo' : ''}`}
                onClick={() => setPantalla('odontograma')}>
                🦷 Odontograma
              </button>
)}
          </nav>
          <div className="sesion-acciones">
            <span>{sesion.nombreCompleto || sesion.username} · {nombresRoles[sesion.rol] || sesion.rol}</span>
            <button type="button" className="nav-btn" onClick={cerrarSesion}>Cerrar sesión</button>
          </div>
        </div>
      </header>

      {/* Sub-barra de acciones contextuales según el módulo activo */}
      <div style={{ background: '#e4eee9', borderBottom: '1px solid #cfe0dc', padding: '0.4rem 2rem' }}>
        <div style={{ maxWidth: 1100, margin: '0 auto', display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          {(pantalla === 'citas' || pantalla === 'programar-cita') && (
            <>
              <button
                type="button"
                className={`btn-sm ${pantalla === 'citas' ? 'btn-secundario' : ''}`}
                style={pantalla === 'citas' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                onClick={() => setPantalla('citas')}
              >
                Ver Citas Programadas
              </button>
              {puedeGestionar && (
                <button
                  type="button"
                  className={`btn-sm ${pantalla === 'programar-cita' ? 'btn-secundario' : ''}`}
                  style={pantalla === 'programar-cita' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                  onClick={() => setPantalla('programar-cita')}
                >
                  + Programar Cita
                </button>
              )}
            </>
          )}

          {(pantalla === 'registro-paciente' || pantalla === 'consulta-pacientes') && (
            <>
              <button
                type="button"
                className={`btn-sm ${pantalla === 'consulta-pacientes' ? 'btn-secundario' : ''}`}
                style={pantalla === 'consulta-pacientes' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                onClick={() => setPantalla('consulta-pacientes')}
              >
                Consultar Pacientes
              </button>
              {puedeGestionar && (
                <button
                  type="button"
                  className={`btn-sm ${pantalla === 'registro-paciente' ? 'btn-secundario' : ''}`}
                  style={pantalla === 'registro-paciente' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                  onClick={() => setPantalla('registro-paciente')}
                >
                  + Registrar Paciente
                </button>
              )}
            </>
          )}

          {(pantalla === 'atencion' || pantalla === 'historial') && (
            <>
              <button
                type="button"
                className={`btn-sm ${pantalla === 'historial' ? 'btn-secundario' : ''}`}
                style={pantalla === 'historial' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                onClick={() => setPantalla('historial')}
              >
                Consultar Historial Clínico
              </button>
              {puedeRegistrarAtenciones && (
                <button
                  type="button"
                  className={`btn-sm ${pantalla === 'atencion' ? 'btn-secundario' : ''}`}
                  style={pantalla === 'atencion' ? { fontWeight: 700 } : { background: 'transparent', color: '#173333' }}
                  onClick={() => abrirAtencion()}
                >
                  + Registrar Nueva Atención
                </button>
              )}
            </>
          )}
        </div>
      </div>

      <div className="app-cuerpo">
        {pantalla === 'registro-paciente' && puedeGestionar && (
          <RegistrarPaciente irAConsulta={() => setPantalla('consulta-pacientes')} />
        )}

        {pantalla === 'consulta-pacientes' && (
          <ConsultarPacientes
            puedeEditar={puedeGestionar}
            volver={puedeGestionar ? () => setPantalla('registro-paciente') : undefined}
          />
        )}

        {pantalla === 'odontologos' && (
          <RegistrarOdontologo puedeRegistrar={esAdministrador} />
        )}

        {pantalla === 'usuarios' && esAdministrador && <GestionUsuarios />}
        {pantalla === 'odontograma' && puedeRegistrarAtenciones && (
         <Odontograma />
         )}

        {pantalla === 'citas' && (
          <ConsultarCitas
            puedeGestionar={puedeGestionar}
            irAProgramar={puedeGestionar ? () => setPantalla('programar-cita') : undefined}
            odontologoId={puedeRegistrarAtenciones ? sesion.odontologoId : null}
            atenderCita={abrirAtencion}
          />
        )}

        {pantalla === 'programar-cita' && puedeGestionar && (
          <ProgramarCita volver={() => setPantalla('citas')} />
        )}

        {pantalla === 'atencion' && puedeRegistrarAtenciones && (
          <RegistrarAtencion
            key={citaPorAtender?.id ?? 'manual'}
            citaPorAtender={citaPorAtender}
            volver={() => setPantalla(citaPorAtender ? 'citas' : 'historial')}
          />
        )}

        {pantalla === 'historial' && (
          <HistorialAtenciones volver={puedeRegistrarAtenciones ? () => abrirAtencion() : undefined} />
        )}
      </div>
    </div>
  )
}
