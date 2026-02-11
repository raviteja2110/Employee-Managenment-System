@echo off
echo === Deploying Infrastructure (MySQL + RabbitMQ) ===
docker-compose -f docker-compose.infra.yml up -d

echo Waiting for services to be ready...
timeout /t 30 /nobreak

echo Checking service health...
docker-compose -f docker-compose.infra.yml ps

echo.
echo Infrastructure deployed!
echo MySQL: localhost:3306 (root/password)
echo RabbitMQ Management: http://localhost:15672 (guest/guest)
echo.
echo To check logs:
echo docker-compose -f docker-compose.infra.yml logs -f
echo.
echo To stop infrastructure:
echo docker-compose -f docker-compose.infra.yml down
pause
