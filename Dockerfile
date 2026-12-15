FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-27@sha256:aecb1aa5e39cca1ab9f31f6c08caa0f7f3d7e07b799adbed37e244b78c5e11e2
ENV TZ="Europe/Oslo"
COPY target/*.jar app.jar
CMD ["-jar","app.jar"]