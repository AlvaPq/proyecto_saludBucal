# 📋 Historias de Usuario — Proyecto Salud Bucal

## Sistema de Gestión Odontológica
**Rama:** `Fabriscio`  
**Equipo:** Bruno, Álvaro, Fabriscio  

---

## Módulo de Pacientes, Odontólogos, Citas y Atenciones (HU-01 a HU-07)

- **HU-01:** Registro de pacientes con validación de DNI (8 dígitos), nombres, apellidos y edad.
- **HU-02:** Consulta y búsqueda de pacientes en tiempo real (insensible a tildes y mayúsculas).
- **HU-03:** Gestión y consulta del catálogo de odontólogos.
- **HU-04:** Programación de citas odontológicas con control de cruce de horarios (paciente y odontólogo).
- **HU-05:** Visualización de agenda de citas, filtros combinados (estado, fecha, paciente, odontólogo), cancelación y reprogramación.
- **HU-06:** Registro de atención clínica (diagnóstico y tratamiento).
- **HU-07:** Consulta de historial clínico por DNI o nombre del paciente.

---

## Módulo de Seguridad, Roles y Edición (HU-08 a HU-13)

- **HU-08:** Inicio de sesión con JWT (`POST /api/auth/login`) y cierre de sesión.
- **HU-09:** Gestión de cuentas de usuario y asignación de roles (`ADMIN`, `RECEPCIONISTA`, `ODONTOLOGO`).
- **HU-10:** Activación/desactivación de usuarios con validación inmediata mediante filtro (`UsuarioActivoFilter`).
- **HU-11:** Restricción de endpoints y pantallas por rol (`@PreAuthorize`).
- **HU-12:** Edición de datos de pacientes existentes (`PUT /api/pacientes/{id}`).
- **HU-13:** Reprogramación de citas programadas con validación de disponibilidad (`PATCH /api/citas/{id}/reprogramar`).

---

## Nuevas Historias Implementadas (HU-14 a HU-16)

### HU-14: Atención de Cita Programada (Flujo Cita → Atención)
- **Como** odontólogo,
- **Quiero** seleccionar una cita en estado `PROGRAMADA` para registrar su diagnóstico y tratamiento,
- **Para** que al guardar la atención clínica la cita pase automáticamente a estado `ATENDIDA`.

**Criterios de Aceptación:**
- **CA-01:** El botón **"Atender"** en la agenda de citas solo es visible para el rol `ODONTOLOGO` en citas `PROGRAMADA`.
- **CA-02:** El formulario de atención preselecciona al paciente de la cita y envía `citaId` al endpoint `POST /api/atenciones`.
- **CA-03:** El backend valida que la cita exista, esté en estado `PROGRAMADA` y pertenezca al paciente indicado; luego actualiza su estado a `ATENDIDA`.
- **CA-04:** También se expone `PATCH /api/citas/{id}/atender` para roles `ADMIN` y `ODONTOLOGO`.

**Pruebas asociadas:**
- `AtencionServiceImplTest` (4 pruebas unitarias)
- `CitaServiceImplTest` (3 pruebas unitarias)
- `FlujoClinicoIntegrationTest#odontologoPuedeAtenderCitaProgramadaYRecepcionNoPuede`

---

### HU-15: Edición de Datos de Odontólogo
- **Como** administrador de la clínica,
- **Quiero** editar el DNI, nombres y apellidos de un odontólogo ya registrado,
- **Para** corregir errores de digitación o actualizar sus datos sin duplicar registros.

**Criterios de Aceptación:**
- **CA-01:** Solo el rol `ADMIN` puede acceder al botón **"Editar"** en la tabla de odontólogos y al endpoint `PUT /api/odontologos/{id}`.
- **CA-02:** No permite asignar un DNI que ya pertenezca a otro odontólogo (`OdontologoDniDuplicadoException`, HTTP 409).
- **CA-03:** Si el odontólogo no existe, responde HTTP 404 (`OdontologoNoEncontradoException`).

**Pruebas asociadas:**
- `OdontologoServiceImplTest` (3 pruebas unitarias)
- `FlujoClinicoIntegrationTest#adminPuedeActualizarOdontologo`

---

### HU-16: Precarga Idempotente de Roles y Datos Clínicos de Prueba
- **Como** integrante del equipo o evaluador del proyecto,
- **Quiero** que al iniciar el sistema se creen cuentas de prueba para todos los roles y datos iniciales de demostración,
- **Para** poder probar inmediatamente cada flujo según el rol sin configurar manualmente la base de datos.

**Criterios de Aceptación:**
- **CA-01:** Se crean automáticamente las cuentas `admin` (`ADMIN`), `recepcion` (`RECEPCIONISTA`) y `odontologo1` (`ODONTOLOGO`) si no existen.
- **CA-02:** Se cargan 4 odontólogos, 5+ pacientes, citas en los 3 estados (`PROGRAMADA`, `ATENDIDA`, `CANCELADA`) y atenciones clínicas iniciales sin duplicar registros en reinicios posteriores.
