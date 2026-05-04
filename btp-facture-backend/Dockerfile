# ─── Build Stage ───────────────────────────────────────────────────────────────
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Copie uniquement le pom.xml d'abord pour profiter du cache Docker des dépendances
COPY pom.xml .

# Télécharge les dépendances sans compiler le code source (cache layer)
RUN mvn dependency:go-offline -B

# Copie le code source
COPY src ./src

# Build sans les tests (les tests tournent dans la CI séparément)
RUN mvn package -DskipTests -B

# ─── Runtime Stage ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Créer un utilisateur non-root pour la sécurité
RUN addgroup -S spring && adduser -S spring -G spring

# Copie le JAR depuis le build stage
COPY --from=builder /build/target/*.jar app.jar

# Dossier pour les clés RSA (monté en volume)
RUN mkdir -p /app/keys && chown spring:spring /app/keys

USER spring

EXPOSE 8080

# Paramètres JVM optimisés pour les conteneurs
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "/app/app.jar"]
