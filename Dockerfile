FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-27@sha256:9b4eb75ed5c4b0d177f01f8c7100d06f60fa3c5ffe34d1c1069afb63a3e999c0
ENV TZ="Europe/Oslo"
COPY target/*.jar app.jar
CMD ["-jar","app.jar"]