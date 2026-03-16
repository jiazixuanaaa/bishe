@echo off
chcp 65001 >nul
echo ====================================
echo   婴幼儿疫苗接种系统 - 后端启动
echo ====================================
echo.
echo 正在执行以下步骤：
echo 1. 清理编译缓存
echo 2. 安装依赖（包括新添加的Spring Security）
echo 3. 启动后端服务
echo.
echo 请稍候，这可能需要1-4分钟...
echo.

cd vaccine-backend

echo [1/3] 清理并安装依赖...
call mvn clean install -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！请检查错误信息。
    pause
    exit /b 1
)

echo.
echo [2/3] 依赖安装完成！
echo.
echo [3/3] 正在启动后端服务...
echo.
echo ====================================
echo   后端服务启动中...
echo   请等待看到 "Tomcat started on port(s): 8080"
echo ====================================
echo.

cd vaccine-service
call mvn spring-boot:run



