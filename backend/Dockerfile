FROM openjdk:17-slim
#FROM openjdk:21-slim

VOLUME /tmp

COPY build/libs/cursus-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app.jar"]
