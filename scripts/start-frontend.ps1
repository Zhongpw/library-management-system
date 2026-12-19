# 启动 Vue 3 前端开发服务器（默认端口 5173，前台运行，按 Ctrl+C 停止）
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$frontendDir = Join-Path $root 'library-frontend'
$tmpDir = Join-Path $root '.tools\tmp'
$npmCache = Join-Path $root '.tools\npm-cache'

New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null
$env:TEMP = $tmpDir
$env:TMP = $tmpDir
$env:npm_config_cache = $npmCache

Set-Location $frontendDir

if (-not (Test-Path (Join-Path $frontendDir 'node_modules'))) {
    Write-Host '未检测到 node_modules，正在安装前端依赖...'
    & npm.cmd install --registry=https://registry.npmmirror.com --cache "$npmCache" --no-audit --no-fund
}

& npm.cmd run dev
