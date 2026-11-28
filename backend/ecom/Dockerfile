FROM eclipse-temurin:21-jre
VOLUME /ecom
COPY target/ecom-0.0.1-SNAPSHOT.jar my-ecom.jar
EXPOSE 9090
ENTRYPOINT ["java","-jar","/my-ecom.jar"]
