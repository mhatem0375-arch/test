# Image d'execution de l'application (le .jar est produit par Maven dans Jenkins)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Ne pas lancer l'application en root
RUN addgroup -S app && adduser -S app -G app

COPY target/catalogue.jar app.jar

USER app

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
