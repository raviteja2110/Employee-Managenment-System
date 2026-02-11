@echo off
echo === Building Application ===
call mvn clean package -DskipTests

echo === Building Docker Image ===
docker build -t employee-management-system:latest .

echo === Deploying Application with Infrastructure ===
docker-compose -f docker-compose.app.yml up -d

echo Waiting for application to start...
timeout /t 45 /nobreak

echo Checking deployment status...
docker-compose -f docker-compose.app.yml ps

echo.
echo Deployment completed!
echo Application: http://localhost:8080
echo MySQL: localhost:3306 (root/password)
echo RabbitMQ Management: http://localhost:15672 (guest/guest)
echo.
echo To check application logs:
echo docker-compose -f docker-compose.app.yml logs -f app
echo.
echo To stop everything:
echo docker-compose -f docker-compose.app.yml down
pause
