# Image Java 21 legere (JRE seulement)
FROM eclipse-temurin:21-jre
WORKDIR /app
# Le jar est construit avant avec : mvn clean package -DskipTests
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
