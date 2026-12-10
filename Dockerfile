FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY src ./src
RUN mkdir out && javac --release 17 -encoding UTF-8 -d out src/*.java
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/out ./out
COPY web ./web
COPY config.example.txt ./config.txt
ENV FIGURE_PUBLIC_DEMO=1
ENV PORT=8080
EXPOSE 8080
CMD ["sh", "-c", "exec java -cp out Main --lan \"${PORT:-8080}\""]
