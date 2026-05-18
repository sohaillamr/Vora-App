$backend = Join-Path $PSScriptRoot "vora-backend"
$frontend = Join-Path $PSScriptRoot "vora-frontend"
$maven = Join-Path $frontend "apache-maven-3.9.6\bin\mvn.cmd"

Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$backend`" ; `$env:SERVER_PORT='8081' ; & `"$maven`" spring-boot:run"
Start-Sleep -Seconds 5
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$frontend`" ; `$env:VITE_API_URL='http://localhost:8081' ; npm.cmd run dev"
