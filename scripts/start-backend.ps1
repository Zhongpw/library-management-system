# 启动 Spring Boot 后端（默认端口 8080，前台运行，按 Ctrl+C 停止）
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $root 'library-backend'
$localJdk = Join-Path $root '.tools\jdk'
$localMaven = Join-Path $root '.tools\maven'
$tmpDir = Join-Path $root '.tools\tmp'
$m2Repo = Join-Path $root '.tools\m2-repository'

# 优先使用项目内的便携式 JDK 17 和 Maven
if (Test-Path (Join-Path $localJdk 'bin\java.exe')) {
    $env:JAVA_HOME = $localJdk
    $env:Path = "$localJdk\bin;$env:Path"
}

$mvn = if (Test-Path (Join-Path $localMaven 'bin\mvn.cmd')) {
    Join-Path $localMaven 'bin\mvn.cmd'
} else {
    'mvn'
}

New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null

Set-Location $backendDir
& $mvn "-Dmaven.repo.local=$m2Repo" spring-boot:run "-Dspring-boot.run.jvmArguments=-Djava.io.tmpdir=$tmpDir"
