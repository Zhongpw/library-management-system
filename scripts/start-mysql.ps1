# 启动项目内的便携式 MySQL 8.0（前台运行，按 Ctrl+C 停止）
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$mysqlHome = Join-Path $root '.tools\mysql'
$dataDir = Join-Path $root '.tools\mysql-data'
$tmpDir = Join-Path $root '.tools\mysql-tmp'

if (-not (Test-Path (Join-Path $mysqlHome 'bin\mysqld.exe'))) {
    throw '未找到便携式 MySQL，请检查 .tools\mysql 目录，或改用本机安装的 MySQL 8.0'
}

if (-not (Test-Path (Join-Path $dataDir 'mysql'))) {
    throw 'MySQL 数据目录尚未初始化，请先初始化数据目录并执行 database/library.sql'
}

$existing = Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue
if ($existing) {
    Write-Host 'MySQL 已在 3306 端口运行，无需重复启动。'
    exit 0
}

New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null

& (Join-Path $mysqlHome 'bin\mysqld.exe') `
    "--basedir=$($mysqlHome.Replace('\', '/'))" `
    "--datadir=$($dataDir.Replace('\', '/'))" `
    "--tmpdir=$($tmpDir.Replace('\', '/'))" `
    --port=3306 `
    --bind-address=127.0.0.1 `
    --character-set-server=utf8mb4 `
    --collation-server=utf8mb4_unicode_ci `
    --console
