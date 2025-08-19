Param(
    [string]$DbUrl = "jdbc:postgresql://localhost:5432/gigfinder",
    [string]$DbUser = "postgres",
    [string]$DbPassword = "vaibhav23",
    [string]$Port = "8080"
)

$ErrorActionPreference = "Stop"

Write-Host "[GigFinder] Setting environment variables..."
$env:DB_URL = $DbUrl
$env:DB_USER = $DbUser
$env:DB_PASSWORD = $DbPassword
$env:PORT = $Port

# Ensure Maven is available (use local tools folder if not installed system-wide)
function Ensure-Maven {
    try {
        & mvn -v | Out-Null
        return "mvn"
    } catch {
        $tools = Join-Path $PSScriptRoot "tools"
        if (!(Test-Path $tools)) { New-Item -ItemType Directory -Force -Path $tools | Out-Null }

        $existing = Get-ChildItem $tools -Directory -Filter "apache-maven-*" -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $existing) {
            Write-Host "[GigFinder] Downloading Maven 3.9.9..."
            $zip = Join-Path $tools "maven.zip"
            Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip" -OutFile $zip
            Expand-Archive -LiteralPath $zip -DestinationPath $tools -Force
            Remove-Item $zip -Force
            $existing = Get-ChildItem $tools -Directory -Filter "apache-maven-*" | Select-Object -First 1
        }

        $env:PATH = (Join-Path $existing.FullName "bin") + ";" + $env:PATH
        return (Join-Path $existing.FullName "bin\mvn.cmd")
    }
}

# Optionally ensure DB exists if psql is available
function Ensure-Database {
    $psql = "C:\\Program Files\\PostgreSQL\\17\\bin\\psql.exe"
    if (Test-Path $psql) {
        try {
            Write-Host "[GigFinder] Ensuring database 'gigfinder' exists..."
            $env:PGPASSWORD = $DbPassword
            $exists = & $psql -U $DbUser -h localhost -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='gigfinder'"
            if (-not $exists) {
                & $psql -U $DbUser -h localhost -d postgres -c "CREATE DATABASE gigfinder;"
            }
        } catch {
            Write-Warning "[GigFinder] Skipping DB ensure step: $($_.Exception.Message)"
        }
    } else {
        Write-Host "[GigFinder] Skipping DB ensure step (psql not found at $psql)."
    }
}

Ensure-Database

$mvnCmd = Ensure-Maven

Write-Host "[GigFinder] Starting Spring Boot on port $Port ..."
& $mvnCmd -q -DskipTests spring-boot:run


