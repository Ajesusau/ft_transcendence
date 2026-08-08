# Usamos una imagen ligera de Alpine con Maven y Java 21
FROM maven:3.9-eclipse-temurin-21-alpine

# Carpeta de trabajo dentro del contenedor
WORKDIR /app

# Copiamos todos los archivos de tu proyecto al contenedor
COPY .. .

# Descargamos las librerías y compilamos el proyecto ignorando los tests
RUN mvn clean install -DskipTests

# Exponemos el puerto
EXPOSE 8080

# Comando para arrancar el servidor
CMD ["mvn", "spring-boot:run"]