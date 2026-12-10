# Standalone Java verifier for student-app-mock (works even when Maven is not on PATH)
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$outDir = Join-Path $projectRoot "out-verify"
if (Test-Path $outDir) {
    Remove-Item -Recurse -Force $outDir
}
New-Item -ItemType Directory -Path $outDir | Out-Null

Write-Host "Compiling main sources with javac..." -ForegroundColor Cyan
javac -d $outDir `
    (Join-Path $projectRoot "src\main\java\com\mock3\StudentMarksService.java") `
    (Join-Path $projectRoot "src\main\java\com\mock3\BuggyReportDemo.java")

Write-Host "`nRunning StudentMarksService:" -ForegroundColor Cyan
java -cp $outDir com.mock3.StudentMarksService

Write-Host "`nRunning BuggyReportDemo:" -ForegroundColor Cyan
java -cp $outDir com.mock3.BuggyReportDemo
