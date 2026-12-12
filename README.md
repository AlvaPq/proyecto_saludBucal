# 🦷 Salud Bucal — Sistema de Gestión Odontológica

Sistema web fullstack con **Spring Boot 4 (Java 17) + React 19 + MySQL** para la gestión integral de pacientes, odontólogos, citas médicas, historias clínicas y control de acceso por roles con JWT.

---

## 🔐 Cuentas de Prueba (Precargadas automáticamente)

| Rol | Usuario | Contraseña | Permisos principales |
|---|---|---|---|
| **Administrador** | `admin` | `Admin123*` | Gestión total, usuarios, odontólogos, pacientes y citas |
| **Recepcionista** | `recepcion` | `Recepcion123*` | Registro/edición de pacientes, programar/reprogramar/cancelar citas |
| **Odontólogo** | `odontologo1` | `Odonto123*` | Atender citas programadas, registrar atenciones y consultar historial |

---

## ⚡ Cómo Ejecutar el Proyecto

### 1. Generar clave JWT y ejecutar el Backend (Spring Boot)
Desde la raíz del proyecto en PowerShell:
```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

.\mvnw.cmd spring-boot:run
```
> El backend quedará corriendo en `http://localhost:8080`.

### 2. Ejecutar el Frontend (React + Vite)
En otra terminal:
```powershell
cd frontend
npm install
npm run dev
```
> La aplicación web abrirá en `http://localhost:5173`.

### 3. Ejecutar Pruebas (Unitarias e Integración)
```powershell
.\mvnw.cmd test
```

---

## 📚 Documentación Adicional
- Revisa el detalle de las Historias de Usuario y sus pruebas en [HISTORIAS_DE_USUARIO.md](./HISTORIAS_DE_USUARIO.md).
