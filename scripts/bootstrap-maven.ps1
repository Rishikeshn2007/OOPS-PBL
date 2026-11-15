$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$version = '3.9.16'
$expectedHash = 'ed41650d42485cfc243fad22158caf9cbb5dc408ce7a09ddb94dd42a019de929ca43065bfa450612cf12bf78b5cafa3884b96c090de326ff590448c933454af3'
$projectDirectory = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$toolsDirectory = Join-Path $projectDirectory '.tools'
$mavenCommand = Join-Path $toolsDirectory "apache-maven-$version/bin/mvn.cmd"
try {
    if (Test-Path -LiteralPath $mavenCommand -PathType Leaf) { exit 0 }
    New-Item -ItemType Directory -Force -Path $toolsDirectory | Out-Null
    $archive = Join-Path $toolsDirectory "apache-maven-$version-bin.zip"
    Write-Host "Downloading Apache Maven $version into this project (first build only)..."
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -UseBasicParsing -Uri "https://archive.apache.org/dist/maven/maven-3/$version/binaries/apache-maven-$version-bin.zip" -OutFile $archive -TimeoutSec 120
    $actualHash = (Get-FileHash -LiteralPath $archive -Algorithm SHA512).Hash
    if ($actualHash -ine $expectedHash) {
        throw 'Maven download checksum did not match Apache release checksum. Retry the build.'
    }
    Expand-Archive -LiteralPath $archive -DestinationPath $toolsDirectory -Force
    if (-not (Test-Path -LiteralPath $mavenCommand -PathType Leaf)) {
        throw 'Maven extraction did not produce bin/mvn.cmd. Retry the build.'
    }
    Write-Host "Maven is ready in .tools/apache-maven-$version. No system PATH change needed."
    exit 0
} catch {
    Write-Host ('ERROR: Could not prepare project-local Maven: ' + $_.Exception.Message)
    Write-Host 'Connect to the internet and run build.cmd again. No global Maven installation is required.'
    exit 1
}
