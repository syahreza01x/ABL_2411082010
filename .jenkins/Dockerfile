FROM maven:3.9-eclipse-temurin-21-alpine AS maven
FROM jenkins/jenkins:lts-jdk21
COPY --from=maven /usr/share/maven /opt/maven
ENV PATH="/opt/maven/bin:${PATH}"
RUN jenkins-plugin-cli --plugins github workflow-aggregator junit
COPY init.groovy /usr/share/jenkins/ref/init.groovy.d/abl.groovy.override
