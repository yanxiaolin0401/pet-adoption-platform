# Pet Adoption Platform - environment checks
# Runs tools via PowerShell (&), avoiding cmd.exe + nested .bat/.cmd deadlocks.
#Requires -Version 5.1

$ErrorActionPreference = 'Continue'

$Root = if ($PSScriptRoot) { $PSScriptRoot } else { Split-Path -Parent $MyInvocation.MyCommand.Path }
Set-Location -LiteralPath $Root

function Resolve-ToolPath {
    param([Parameter(Mandatory)][string]$Name)
    foreach ($try in @("$Name.cmd", "$Name.exe", "$Name.bat", $Name)) {
        $cmds = @(Get-Command $try -ErrorAction SilentlyContinue)
        foreach ($c in $cmds) {
            if (-not $c.Source) { continue }
            if ($c.Source -match '\.(ps1|psm1)$') { continue }
            if ($c.CommandType -notin @('Application', 'ExternalScript')) { continue }
            if (Test-Path -LiteralPath $c.Source) { return $c.Source }
        }
    }
    return $null
}

function Out-Text {
    param($Mixed)
    if ($null -eq $Mixed) { return '' }
    if ($Mixed -is [System.Array]) {
        return (($Mixed | ForEach-Object { "$_" }) -join "`n").Trim()
    }
    return "$Mixed".Trim()
}

$ErrorCount = 0

Write-Host '============================================'
Write-Host '  Pet Adoption Platform - Environment Check'
Write-Host '============================================'

# ----- Java -----
Write-Host ''
Write-Host '[1/5] Checking Java JDK...'
$javaPath = Resolve-ToolPath 'java'
if (-not $javaPath) {
    Write-Host '      [FAIL] Java is not installed'
    Write-Host '      Download: https://www.oracle.com/java/technologies/downloads/#java21'
    $ErrorCount++
}
else {
    $jv = Out-Text (& $javaPath -version 2>&1)
    if ($jv -match 'version') {
        Write-Host '      [OK] Java is installed'
        ($jv -split "`n" | Where-Object { $_ -match 'version' } | Select-Object -First 1) | ForEach-Object {
            Write-Host ('      ' + $_.Trim())
        }
    }
    else {
        Write-Host '      [FAIL] Java did not return version output'
        $ErrorCount++
    }
}

# ----- Node -----
Write-Host ''
Write-Host '[2/5] Checking Node.js...'
$nodePath = Resolve-ToolPath 'node'
if (-not $nodePath) {
    Write-Host '      [FAIL] Node.js is not installed'
    Write-Host '      Download: https://nodejs.org/en/download/'
    $ErrorCount++
}
else {
    $nv = Out-Text (& $nodePath -v 2>&1)
    if ($nv -match '^v?\d+\.') {
        Write-Host '      [OK] Node.js is installed'
        Write-Host ('      Version: ' + ($nv -replace "`n", ' '))
    }
    else {
        Write-Host '      [FAIL] Node.js not working'
        $ErrorCount++
    }
}

# ----- npm -----
Write-Host ''
Write-Host '[3/5] Checking npm...'
$env:NO_UPDATE_NOTIFIER = '1'
$npmPath = Resolve-ToolPath 'npm'
if (-not $npmPath) {
    Write-Host '      [FAIL] npm is not installed'
    $ErrorCount++
}
else {
    $npmv = Out-Text (& $npmPath -v 2>&1)
    if ($npmv -match '^\d+\.\d+') {
        Write-Host '      [OK] npm is installed'
        Write-Host ('      Version: ' + ($npmv -replace "`n", ' '))
    }
    else {
        Write-Host '      [FAIL] npm is not working'
        $ErrorCount++
    }
}

# ----- Maven -----
Write-Host ''
Write-Host '[4/5] Checking Maven...'
$mvnPath = Resolve-ToolPath 'mvn'
if (-not $mvnPath) {
    Write-Host '      [FAIL] Maven is not installed'
    Write-Host '      Download: https://maven.apache.org/download.cgi'
    $ErrorCount++
}
else {
    $mv = Out-Text (& $mvnPath -v 2>&1)
    if ($mv -match 'Apache Maven') {
        Write-Host '      [OK] Maven is installed'
        $line = ($mv -split "`n" | Where-Object { $_ -match 'Apache Maven' } | Select-Object -First 1).Trim()
        if ($line -match '\d+\.\d+\.\d+') {
            Write-Host ('      Version: ' + $Matches[0])
        }
        else {
            Write-Host ('      ' + $line)
        }
    }
    else {
        Write-Host '      [FAIL] Maven is not working'
        $ErrorCount++
    }
}

# ----- MySQL -----
Write-Host ''
Write-Host '[5/5] Checking MySQL...'
$mysqlPath = Resolve-ToolPath 'mysql'
if (-not $mysqlPath) {
    Write-Host '      [FAIL] MySQL is not installed or not in PATH'
    Write-Host '      Download: https://dev.mysql.com/downloads/mysql/'
    $ErrorCount++
}
else {
    $ms = Out-Text (& $mysqlPath --version 2>&1)
    if ($ms -match 'mysql|MariaDB') {
        Write-Host '      [OK] MySQL is installed'
        Write-Host ('      ' + ($ms -replace "`n", ' '))
    }
    else {
        Write-Host '      [FAIL] mysql client not working'
        $ErrorCount++
    }
}

# ----- Project files -----
Write-Host ''
Write-Host '============================================'
Write-Host '  Project Files Check'
Write-Host '============================================'
Write-Host ''

$paths = @(
    @{ Label = 'Backend project'; Path = 'backend\pet-adoption-api\pom.xml' },
    @{ Label = 'Frontend project'; Path = 'frontend\pet-adoption-web\package.json' },
    @{ Label = 'Backend config'; Path = 'backend\pet-adoption-api\src\main\resources\application.yml' }
)
foreach ($item in $paths) {
    $full = Join-Path $Root $item.Path
    if (Test-Path -LiteralPath $full) {
        Write-Host ('      [OK] ' + $item.Label + ' exists')
    }
    else {
        Write-Host ('      [FAIL] ' + $item.Label + ' missing')
        $ErrorCount++
    }
}

Write-Host ''
Write-Host '============================================'
if ($ErrorCount -eq 0) {
    Write-Host '  Result: All checks passed [OK]'
    Write-Host ''
    Write-Host '  You can now start the project:'
    Write-Host '  1. Backend:  cd backend/pet-adoption-api; mvn spring-boot:run'
    Write-Host '  2. Frontend: cd frontend/pet-adoption-web; npm install; npm run dev'
}
else {
    Write-Host ('  Result: Found ' + $ErrorCount + ' issues [FAIL]')
    Write-Host ''
    Write-Host '  Please install missing software as indicated above.'
}
Write-Host '============================================'

exit $ErrorCount
