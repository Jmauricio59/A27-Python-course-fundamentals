# Comandos rápidos

## Base de datos (compose.yaml provisto: postgres / admin123 / BD postgres)
    docker compose up -d                    # levantar
    docker compose down                     # apagar (conserva datos)
    docker compose down -v                  # apagar y BORRAR datos
    docker exec -it java-python-final-project psql -U postgres -d postgres

    # Carga manual (el backend lo hace al arrancar, en caso contrario ejecutar los comandos presentes)
    docker exec -i java-python-final-project psql -U postgres -d postgres < db/ddl.sql
    docker exec -i java-python-final-project psql -U postgres -d postgres < db/dml.sql

## Backend (ejecutar desde backend)
    mvn test
    mvn spring-boot:run

## Frontend
    cd frontend && npm install && npm start

## Descarga de dependencias una sola vez 
    cd backend && mvn -q dependency:go-offline     # luego: mvn -o spring-boot:run
    cd frontend && npm install

## Git
    git add . && git commit -m "feat: sistema de renta de vehículos"
    git push
