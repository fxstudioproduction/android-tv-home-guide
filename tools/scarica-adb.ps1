$ErrorActionPreference = 'Stop'
$archive = [IO.Path]::Combine([IO.Path]::GetTempPath(), [Guid]::NewGuid().ToString() + '.zip')
try {
    Invoke-WebRequest -Uri 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip' -OutFile $archive
    Expand-Archive -LiteralPath $archive -DestinationPath $PSScriptRoot -Force
    & (Join-Path $PSScriptRoot 'platform-tools\adb.exe') version
    if ($LASTEXITCODE -ne 0) { throw 'Impossibile avviare ADB.' }
} finally {
    Remove-Item -LiteralPath $archive -Force -ErrorAction SilentlyContinue
}
