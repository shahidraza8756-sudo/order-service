FROM rockylinux:8

# Install Java 8
RUN dnf install -y java-1.8.0-openjdk \
    && dnf clean all

WORKDIR /app

COPY target/order-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
