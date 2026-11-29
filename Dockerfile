# ===== Estágio 1: compilar o projeto =====
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Copia só o necessário para baixar as dependências (esta camada fica em cache
# e só é refeita quando o pom.xml muda, acelerando os próximos builds)
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copia o código e gera o jar. -DskipTests: o teste contextLoads precisa de um banco.
COPY src ./src
RUN ./mvnw package -DskipTests -B

# ===== Estágio 2: imagem final, só com o Java de execução (menor, sem código-fonte) =====
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Roda como usuário comum (não como root)
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /app/target/criticae.jar app.jar

# MaxRAMPercentage: limita o uso de memória (planos pequenos têm ~512MB)
# user.timezone: horários das avaliações em horário de Brasília (o servidor roda em UTC)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Duser.timezone=America/Sao_Paulo", "-jar", "app.jar"]