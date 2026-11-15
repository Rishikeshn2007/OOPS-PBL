param([string]$ArtifactPath = (Join-Path $PSScriptRoot '../campusly.jar'))
$ErrorActionPreference = 'Stop'
try {
    $artifact = [System.IO.Path]::GetFullPath($ArtifactPath)
    if (-not (Test-Path -LiteralPath $artifact -PathType Leaf)) {
        throw 'campusly.jar is missing. Run build.cmd and wait for BUILD SUCCESS.'
    }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($artifact)
    try {
        foreach ($required in @(
            'BOOT-INF/classes/edu/gmu/campusly/controller/AuthController.class',
            'BOOT-INF/classes/edu/gmu/campusly/config/DotEnvLoader.class'
        )) {
            if ($null -eq $archive.GetEntry($required)) {
                throw 'This is the OLD demonstration JAR. Run build.cmd and wait for BUILD SUCCESS before starting Campusly.'
            }
        }
        $index = $archive.GetEntry('BOOT-INF/classes/static/index.html')
        if ($null -eq $index) { throw 'The packaged React frontend is missing. Run build.cmd again.' }
        $reader = New-Object System.IO.StreamReader($index.Open())
        try { $html = $reader.ReadToEnd() } finally { $reader.Dispose() }
        $scripts = [regex]::Matches($html, 'src="/(assets/[^"]+\.js)"')
        if ($scripts.Count -eq 0) { throw 'The packaged React entry script is missing. Run build.cmd again.' }
        $hasGoogleLogin = $false
        foreach ($script in $scripts) {
            $entry = $archive.GetEntry('BOOT-INF/classes/static/' + $script.Groups[1].Value)
            if ($null -eq $entry) { throw 'A packaged React asset is missing. Run build.cmd again.' }
            $reader = New-Object System.IO.StreamReader($entry.Open())
            try { $javascript = $reader.ReadToEnd() } finally { $reader.Dispose() }
            if ($javascript.Contains('Continue with Google') -and $javascript.Contains('/auth/admin/login')) {
                $hasGoogleLogin = $true
            }
        }
        if (-not $hasGoogleLogin) { throw 'The JAR contains the old frontend. Run build.cmd again.' }
    } finally { $archive.Dispose() }
    Write-Host 'Verified: JAR contains Google sign-in, admin authentication, .env support and the updated React frontend.'
    exit 0
} catch {
    Write-Host ('ERROR: ' + $_.Exception.Message)
    exit 1
}
