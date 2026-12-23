FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-27@sha256:284c0bb9ddf1674e0bb65fff20134d6af4796a09ff6cd969da0b0a0d6dbc73f8
ENV TZ="Europe/Oslo"
COPY target/*.jar app.jar
CMD ["-jar","app.jar"]