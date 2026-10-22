$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$examplePath = Join-Path $projectRoot '.env.example'
$envPath = Join-Path $projectRoot '.env'

if (-not (Test-Path $examplePath)) {
    throw "Missing environment template: $examplePath"
}

if (Test-Path $envPath) {
    Write-Host "Existing .env preserved at $envPath"
} else {
    Copy-Item -Path $examplePath -Destination $envPath
    Write-Host "Created $envPath from .env.example"
}

Write-Host 'Edit .env and replace DB_PASSWORD and SCHOOL_ADMIN_PASSWORD with your local values.'
Write-Host 'Then create the PostgreSQL role and database described in README.md.'
