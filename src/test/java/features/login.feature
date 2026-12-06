# language: es

Característica: Inicio de sesión de usuarios
  Como usuario del sistema Salud Bucal
  Quiero iniciar sesión
  Para acceder a las funcionalidades correspondientes a mi rol

  Escenario: Inicio de sesión con credenciales correctas
    Dado que existe un usuario recepcionista activo
    Cuando ingresa su nombre de usuario y contraseña correctos
    Entonces el sistema permite el inicio de sesión
    Y genera un token JWT

  
      Escenario: Inicio de sesión con contraseña incorrecta
    Dado que existe un usuario recepcionista activo
    Cuando ingresa una contraseña incorrecta
    Entonces el sistema rechaza el inicio de sesión
    
      Escenario: Inicio de sesión con usuario inactivo
    Dado que existe un usuario recepcionista inactivo
    Cuando el usuario inactivo intenta iniciar sesión
    Entonces el sistema rechaza el inicio de sesión