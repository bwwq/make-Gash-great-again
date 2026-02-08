@echo off
chcp 65001 >nul
setlocal

:: 路径配置
set "GAME_DIR=E:\SteamLibrary\steamapps\common\SlayTheSpire"
set "MOD_DIR=%GAME_DIR%\ClawMultiMod"
set "JAVAC=C:\Program Files\Eclipse Adoptium\jdk-8.0.382.5-hotspot\bin\javac.exe"
set "JAR=C:\Program Files\Eclipse Adoptium\jdk-8.0.382.5-hotspot\bin\jar.exe"

:: 依赖jar包
set "CLASSPATH=%GAME_DIR%\desktop-1.0.jar;%GAME_DIR%\ModTheSpire.jar;%GAME_DIR%\mds\BaseMod.jar"

:: 构建目录
set "BUILD_DIR=%MOD_DIR%\build"
set "OUTPUT_JAR=%GAME_DIR%\mods\ClawMultiMod.jar"

echo ===== 爪击多次升级Mod 构建脚本 =====
echo.

:: 清理构建目录
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"

:: 编译Java源文件
echo [1/3] 编译Java源文件...
dir /s /b "%MOD_DIR%\src\*.java" > "%BUILD_DIR%\sources.txt"
"%JAVAC%" -encoding UTF-8 -source 1.8 -target 1.8 -cp "%CLASSPATH%" -d "%BUILD_DIR%" @"%BUILD_DIR%\sources.txt"
if errorlevel 1 (
    echo 编译失败！
    pause
    exit /b 1
)
echo 编译成功。

:: 复制资源文件
echo [2/3] 复制资源文件...
xcopy /s /y /q "%MOD_DIR%\resources\*" "%BUILD_DIR%\" >nul
copy /y "%MOD_DIR%\ModTheSpire.json" "%BUILD_DIR%\" >nul
echo 资源复制完成。

:: 打包为jar
echo [3/3] 打包为jar...
cd /d "%BUILD_DIR%"
"%JAR%" cf "%OUTPUT_JAR%" *
if errorlevel 1 (
    echo 打包失败！
    pause
    exit /b 1
)
echo 打包成功：%OUTPUT_JAR%

echo.
echo ===== 构建完成！=====
echo Mod已安装到: %OUTPUT_JAR%
echo 启动ModTheSpire即可加载。
pause
