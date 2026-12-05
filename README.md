Usuario : admin
Contraseña : Admin123*

Antes de ejecutar hacer esto en el spring
1. En PowerShell, genera una clave local con este comando:
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
[Convert]::ToBase64String($bytes)
2. En Spring Tool Suite, abre Run → Run Configurations… → Spring Boot App y selecciona proyecto_saludBucal.
3. Ve a Environment → New. En Name, escribe JWT_SECRET. En Value, pega la clave que imprimió PowerShell.
4. Pulsa Apply → Run. Cuando la consola muestre Started SaludBucalApplication, vuelve a probar el login en React.
