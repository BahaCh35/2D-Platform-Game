# PowerShell script to properly handle paths with & character and run the game
$projectPath = $PSScriptRoot
Write-Host "=== FireBoy & WaterGirl - Clean Build and Run Script ===" -ForegroundColor Cyan
Write-Host "Project path: $projectPath" -ForegroundColor Yellow

# Change to project directory
Set-Location $projectPath

# Run gradle wrapper using Java directly to bypass batch file issues
$gradleWrapperJar = Join-Path $projectPath "gradle\wrapper\gradle-wrapper.jar"
$javaExe = "java"

# Check if wrapper jar exists
if (-not (Test-Path $gradleWrapperJar)) {
    Write-Host "ERROR: Gradle wrapper jar not found at: $gradleWrapperJar" -ForegroundColor Red
    exit 1
}

Write-Host "`n[1/2] Cleaning old build files..." -ForegroundColor Yellow
& $javaExe -jar "$gradleWrapperJar" clean

Write-Host "`n[2/2] Building and running game with latest changes..." -ForegroundColor Green
Write-Host "This will compile all new code and launch the game...`n" -ForegroundColor Gray

# Run Java directly with the gradle wrapper jar
& $javaExe -jar "$gradleWrapperJar" lwjgl3:run

