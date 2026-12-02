@echo off
rem 一键构建 Forge 1.20.1 模组
setlocal

set "JAVA_HOME=C:\Program Files\Zulu\zulu-17"
set "GRADLE_HOME=%USERPROFILE%\.gradle\gradle-8.1.1"
set "PATH=%JAVA_HOME%\bin;%GRADLE_HOME%\bin;%PATH%"

cd /d "%~dp0"
call "%GRADLE_HOME%\bin\gradle.bat" build %*

echo.
if exist "build\libs\blue-fat-fish-forge-1.0.0.jar" (
  echo 构建成功: build\libs\blue-fat-fish-forge-1.0.0.jar
) else (
  echo 构建失败，请查看上方日志。
)
endlocal
