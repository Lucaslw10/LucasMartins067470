# restore-profile.ps1
# Restaura o PowerShell profile a partir do backup $PROFILE.bak
# Uso: .\restore-profile.ps1

$profilePath = $PROFILE
$backupPath = "$profilePath.bak"

if (-not (Test-Path -Path $backupPath)) {
  Write-Error "Backup não encontrado: $backupPath`nNenhuma alteração foi feita."
  exit 1
}

# Faz backup do profile atual antes de restaurar
$nowBackup = "$profilePath.now.bak"
Copy-Item -Path $profilePath -Destination $nowBackup -Force -ErrorAction SilentlyContinue

# Restaura o backup original
Copy-Item -Path $backupPath -Destination $profilePath -Force

# Recarrega o profile na sessão atual
. $profilePath

Write-Output "Profile restaurado a partir de: $backupPath"
Write-Output "Backup do profile que estava ativo salvo em: $nowBackup"
