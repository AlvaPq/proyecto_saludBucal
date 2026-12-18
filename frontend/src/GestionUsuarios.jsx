import { useEffect, useState } from 'react'
import { leerRespuesta, useApi } from './apiSesion.js'

const roles = {
  ADMIN: 'Administrador',
  RECEPCIONISTA: 'Recepcionista',
  ODONTOLOGO: 'Odontólogo',
  PACIENTE: 'Paciente',
}

const fichasPorRol = {
  ODONTOLOGO: { campo: 'odontologoId', ruta: '/api/odontologos', nombre: 'odontólogo', plural: 'odontólogos' },
  PACIENTE: { campo: 'pacienteId', ruta: '/api/pacientes', nombre: 'paciente', plural: 'pacientes' },
}

function nombreFicha(ficha) {
  return `${ficha.nombre ?? ficha.nombres} ${ficha.apellidos}`
}

export default function GestionUsuarios() {
  const fetchApi = useApi()
  const [usuarios, setUsuarios] = useState([])
  const [catalogos, setCatalogos] = useState({})
  const [rol, setRol] = useState('RECEPCIONISTA')
  const [cargandoUsuarios, setCargandoUsuarios] = useState(true)
  const [errorUsuarios, setErrorUsuarios] = useState('')
  const [errorFormulario, setErrorFormulario] = useState('')
  const [errorEstado, setErrorEstado] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [cambiandoId, setCambiandoId] = useState(null)
  const [version, setVersion] = useState(0)
  const ocupado = guardando || cambiandoId !== null
  const vinculo = fichasPorRol[rol]
  const catalogo = catalogos[rol]
  const cargandoCatalogos = Object.keys(catalogos).length < Object.keys(fichasPorRol).length
  const asociados = vinculo ? new Set(usuarios.map((usuario) => usuario[vinculo.campo])) : new Set()
  const disponibles = (catalogo?.fichas ?? []).filter((ficha) => !asociados.has(ficha.id))

  useEffect(() => {
    const controlador = new AbortController()
    const { signal } = controlador

    fetchApi('/api/usuarios', { signal })
      .then((respuesta) => leerRespuesta(respuesta, 'No se pudo cargar la lista de usuarios.'))
      .then((datos) => { if (!signal.aborted) setUsuarios(datos) })
      .catch((error) => { if (!signal.aborted) setErrorUsuarios(error.message) })
      .finally(() => { if (!signal.aborted) setCargandoUsuarios(false) })

    async function cargarCatalogo(rolCatalogo, { ruta, plural }) {
      const mensaje = `No se pudo cargar la lista de ${plural}.`
      let resultado
      try {
        const respuesta = await fetchApi(ruta, { signal })
        resultado = { fichas: await leerRespuesta(respuesta, mensaje) }
      } catch (error) {
        resultado = { error: error.message }
      }
      if (!signal.aborted) setCatalogos((actual) => ({ ...actual, [rolCatalogo]: resultado }))
    }

    for (const [rolCatalogo, ficha] of Object.entries(fichasPorRol)) {
      cargarCatalogo(rolCatalogo, ficha)
    }

    return () => controlador.abort()
  }, [fetchApi, version])

  function recargarListas() {
    setCargandoUsuarios(true)
    setCatalogos({})
    setErrorUsuarios('')
    setErrorEstado('')
    setVersion((actual) => actual + 1)
  }

  async function crearUsuario(evento) {
    evento.preventDefault()
    const formulario = evento.currentTarget
    const campos = new FormData(formulario)
    const username = campos.get('username').trim()
    const nombreCompleto = campos.get('nombreCompleto').trim()
    const password = campos.get('password')

    setErrorFormulario('')
    setMensaje('')
    if (username.length < 4 || !nombreCompleto || !password.trim()) {
      setErrorFormulario('Ingresa un usuario de al menos 4 caracteres, un nombre y una contraseña.')
      return
    }

    const usuario = { username, nombreCompleto, password, rol }
    if (vinculo) {
      const fichaId = Number(campos.get(vinculo.campo))
      if (!disponibles.some((ficha) => ficha.id === fichaId)) {
        setErrorFormulario(`Selecciona un ${vinculo.nombre} disponible.`)
        return
      }
      usuario[vinculo.campo] = fichaId
    }

    setGuardando(true)
    try {
      const respuesta = await fetchApi('/api/usuarios', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(usuario),
      })
      const creado = await leerRespuesta(respuesta, 'No se pudo crear la cuenta.')
      setUsuarios((actuales) => [...actuales, creado])
      formulario.reset()
      setRol('RECEPCIONISTA')
      setMensaje(`Cuenta «${creado.username}» creada correctamente.`)
    } catch (error) {
      setErrorFormulario(error.message)
    } finally {
      setGuardando(false)
    }
  }

  async function cambiarEstado(usuario) {
    const accion = usuario.activo ? 'desactivar' : 'activar'
    if (!window.confirm(`¿Deseas ${accion} la cuenta «${usuario.username}»?`)) return

    setCambiandoId(usuario.id)
    setErrorEstado('')
    setMensaje('')
    try {
      const respuesta = await fetchApi(`/api/usuarios/${usuario.id}/estado`, { method: 'PATCH' })
      await leerRespuesta(respuesta, 'No se pudo cambiar el estado de la cuenta.')
      setMensaje(`Se actualizó el estado de «${usuario.username}».`)
      recargarListas()
    } catch (error) {
      setErrorEstado(error.message)
    } finally {
      setCambiandoId(null)
    }
  }

  return (
    <main className="seccion-amplia panel-usuarios" aria-labelledby="titulo-usuarios">
      <header className="encabezado-seccion">
        <h1 id="titulo-usuarios">Gestión de usuarios</h1>
        <button
          type="button"
          className="btn-secundario"
          onClick={recargarListas}
          disabled={cargandoUsuarios || cargandoCatalogos || ocupado}
        >
          Actualizar listas
        </button>
      </header>

      {mensaje && <p className="confirmacion" role="status">{mensaje}</p>}

      <div className="grid-dos-columnas usuarios-columnas">
        <section className="tarjeta-formulario" aria-labelledby="titulo-cuenta">
          <h2 id="titulo-cuenta">Crear cuenta</h2>
          <form onSubmit={crearUsuario} aria-busy={guardando}>
            <fieldset disabled={ocupado || cargandoUsuarios || Boolean(errorUsuarios)}>
              <label>
                Nombre completo
                <input name="nombreCompleto" maxLength={150} required />
              </label>
              <label>
                Usuario
                <input name="username" minLength={4} maxLength={50} autoCapitalize="none" required />
              </label>
              <label>
                Contraseña inicial
                <input name="password" type="password" minLength={8} autoComplete="new-password" required />
                <small>Al menos 8 caracteres.</small>
              </label>
              <label>
                Rol
                <select name="rol" value={rol} onChange={(evento) => setRol(evento.target.value)}>
                  <option value="RECEPCIONISTA">Recepcionista</option>
                  <option value="ODONTOLOGO">Odontólogo</option>
                  <option value="PACIENTE">Paciente</option>
                </select>
              </label>
              {vinculo && (
                <label>
                  Ficha de {vinculo.nombre}
                  <select key={vinculo.campo} name={vinculo.campo} defaultValue="" required disabled={disponibles.length === 0}>
                    <option value="" disabled>Selecciona un {vinculo.nombre}</option>
                    {disponibles.map((ficha) => (
                      <option key={ficha.id} value={ficha.id}>
                        {nombreFicha(ficha)} · {ficha.dni}
                      </option>
                    ))}
                  </select>
                  {!catalogo && <small role="status">Cargando {vinculo.plural}…</small>}
                  {catalogo?.error && <small role="alert">{catalogo.error}</small>}
                  {catalogo?.fichas && disponibles.length === 0 && (
                    <small>No hay {vinculo.plural} sin cuenta de acceso.</small>
                  )}
                </label>
              )}
              {errorFormulario && <p className="error" role="alert">{errorFormulario}</p>}
              <button type="submit" disabled={Boolean(vinculo) && disponibles.length === 0}>
                {guardando ? 'Creando…' : 'Crear cuenta'}
              </button>
            </fieldset>
          </form>
        </section>

        <section className="tarjeta-lista" aria-labelledby="titulo-lista-usuarios">
          <h2 id="titulo-lista-usuarios">Cuentas registradas</h2>
          {cargandoUsuarios && <p role="status">Cargando usuarios…</p>}
          {errorUsuarios && <p className="error" role="alert">{errorUsuarios}</p>}
          {errorEstado && <p className="error" role="alert">{errorEstado}</p>}
          {!cargandoUsuarios && !errorUsuarios && usuarios.length === 0 && <p>No hay cuentas registradas.</p>}
          {usuarios.length > 0 && (
            <div className="tabla-contenedor" tabIndex={0} role="region" aria-label="Lista de cuentas">
              <table>
                <thead>
                  <tr>
                    <th scope="col">Cuenta</th>
                    <th scope="col">Rol</th>
                    <th scope="col">Estado</th>
                    <th scope="col">Acción</th>
                  </tr>
                </thead>
                <tbody>
                  {usuarios.map((usuario) => {
                    const campo = fichasPorRol[usuario.rol]?.campo
                    const ficha = catalogos[usuario.rol]?.fichas?.find((item) => item.id === usuario[campo])
                    const accion = usuario.activo ? 'Desactivar' : 'Activar'
                    return (
                      <tr key={usuario.id}>
                        <td><strong>{usuario.nombreCompleto}</strong><small>{usuario.username}</small></td>
                        <td>{roles[usuario.rol] || usuario.rol}{ficha && <small>{nombreFicha(ficha)}</small>}</td>
                        <td>
                          <span className={`usuario-estado ${usuario.activo ? 'usuario-estado-activo' : ''}`}>
                            {usuario.activo ? 'Activa' : 'Inactiva'}
                          </span>
                        </td>
                        <td>
                          <button
                            type="button"
                            className={`btn-sm ${usuario.activo ? 'btn-peligro' : 'btn-secundario'}`}
                            aria-label={`${accion} la cuenta de ${usuario.username}`}
                            disabled={ocupado || cargandoUsuarios || Boolean(errorUsuarios)}
                            onClick={() => cambiarEstado(usuario)}
                          >
                            {cambiandoId === usuario.id ? 'Actualizando…' : accion}
                          </button>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  )
}
