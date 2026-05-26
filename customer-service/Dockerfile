FROM eclipse-temurin:17-jre-alpine
WORKDIR /workspace
RUN apk add --no-cache maven

# Parent POM + tous les modules (résolution dépendances)
COPY pom.xml /workspace/
COPY customer-service/pom.xml /workspace/customer-service/
COPY card-service/pom.xml /workspace/card-service/
COPY points-service/pom.xml /workspace/points-service/
COPY reward-service/pom.xml /workspace/reward-service/
COPY api-gateway/pom.xml /workspace/api-gateway/
COPY eureka-server/pom.xml /workspace/eureka-server/
COPY config-server/pom.xml /workspace/config-server/

# Cache des dépendances
RUN mvn dependency:go-offline -pl customer-service -am -B -q 2>/dev/null || true

# Sources
COPY customer-service/src /workspace/customer-service/src

# Build
RUN mvn package -pl customer-service -am -DskipTests -B -q

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S crm && adduser -S crm -G crm
COPY --from=builder /workspace/customer-service/target/*.jar app.jar
USER crm
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
