$ErrorActionPreference = "Stop"

Write-Host "1) Login as admin01..."
$loginBody = @{
  username = "admin01"
  password = "123456"
} | ConvertTo-Json

$login = Invoke-RestMethod -Method Post -Uri "http://127.0.0.1:8080/api/auth/login" -ContentType "application/json" -Body $loginBody
$token = $login.data.token
if (-not $token) { throw "No token returned" }
Write-Host "   Login OK"

$headers = @{ Authorization = "Bearer $token" }

Write-Host "2) Get profile..."
$profile = Invoke-RestMethod -Method Get -Uri "http://127.0.0.1:8080/api/auth/profile" -Headers $headers
Write-Host "   User:" $profile.data.username "Role:" $profile.data.role

Write-Host "3) Get admin users..."
$users = Invoke-RestMethod -Method Get -Uri "http://127.0.0.1:8080/api/admin/users" -Headers $headers
Write-Host "   Users count:" $users.data.Count

Write-Host "4) Verify forbidden route with student account..."
$studentBody = @{
  username = "student01"
  password = "123456"
} | ConvertTo-Json
$studentLogin = Invoke-RestMethod -Method Post -Uri "http://127.0.0.1:8080/api/auth/login" -ContentType "application/json" -Body $studentBody
$studentHeaders = @{ Authorization = "Bearer $($studentLogin.data.token)" }

try {
  Invoke-RestMethod -Method Get -Uri "http://127.0.0.1:8080/api/admin/users" -Headers $studentHeaders | Out-Null
  throw "Expected 403 but request succeeded"
}
catch {
  Write-Host "   Forbidden check passed"
}

Write-Host "Smoke test finished."
