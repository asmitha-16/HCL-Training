# Mock 2 Practical Lab Runner (PowerShell)
# Demonstrates: git init, staging, committing, branching, merge conflict creation & resolution, and git log --oneline --graph

$ErrorActionPreference = "Stop"

$labRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$repoDir = Join-Path $labRoot "student-app-practice"

if (Test-Path $repoDir) {
    Remove-Item -Recurse -Force $repoDir
}

Write-Host "=== 1. Initializing repository ===" -ForegroundColor Cyan
git init -b main $repoDir
Set-Location $repoDir

git config user.name "Mock Student"
git config user.email "student@example.com"

Copy-Item (Join-Path $labRoot ".gitignore") (Join-Path $repoDir ".gitignore")
Set-Content -Path "README.md" -Value @("# Student App", "Passing mark threshold: 50")

git add .gitignore README.md
git commit -m "Add project README and .gitignore"

Write-Host "`n=== 2. Creating feature/profile branch and committing ===" -ForegroundColor Cyan
git switch -c feature/profile
Set-Content -Path "profile.txt" -Value "Student profile feature"
git add profile.txt
git commit -m "Add profile feature"

Write-Host "`n=== 3. Merging feature/profile into main ===" -ForegroundColor Cyan
git switch main
git merge --no-ff feature/profile -m "Merge feature/profile into main"

Write-Host "`n=== 4. Simulating a merge conflict between two branches ===" -ForegroundColor Cyan
git switch -c feature/raise-pass-mark
Set-Content -Path "README.md" -Value @("# Student App", "Passing mark threshold: 60")
git add README.md
git commit -m "Raise passing mark to 60"

git switch main
Set-Content -Path "README.md" -Value @("# Student App", "Passing mark threshold: 55")
git add README.md
git commit -m "Adjust passing mark to 55 on main"

Write-Host "`nAttempting merge (expected conflict)..." -ForegroundColor Yellow
$ErrorActionPreference = "Continue"
git merge feature/raise-pass-mark
$mergeExit = $LASTEXITCODE
$ErrorActionPreference = "Stop"

if ($mergeExit -ne 0) {
    Write-Host "`nConflict markers generated in README.md:" -ForegroundColor Red
    Get-Content "README.md"

    Write-Host "`n=== 5. Resolving conflict to 60, staging, and committing ===" -ForegroundColor Green
    Set-Content -Path "README.md" -Value @("# Student App", "Passing mark threshold: 60")
    git add README.md
    git commit -m "Resolve passing mark conflict to 60"
}

Write-Host "`n=== 6. Commit history graph ===" -ForegroundColor Cyan
git log --oneline --graph --all
Set-Location $labRoot
