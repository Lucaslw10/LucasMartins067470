param(
  [string]$RemoteUrl = "",
  [string]$Message = "Initial commit"
)

if (-not (Test-Path .git)) {
  Write-Error "This folder is not a git repository. Run 'git init' first."
  exit 1
}

# Stage all files
git add .

# Commit
try {
  git commit -m "$Message"
} catch {
  Write-Output "No changes to commit or commit failed: $_"
}

# If remote provided, add/set origin
if ($RemoteUrl -ne "") {
  if ((git remote) -contains 'origin') {
    git remote remove origin
  }
  git remote add origin $RemoteUrl
  # Ensure main branch exists
  git branch -M main
  Write-Output "Pushing to $RemoteUrl ..."
  git push -u origin main
} else {
  Write-Output "No remote URL provided. To push to GitHub, run:`n  git remote add origin <URL> `n  git push -u origin main"
}

Write-Output "Done."
