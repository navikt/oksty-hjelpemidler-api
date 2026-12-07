FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-27@sha256:96846ea498c7aa4de6d0baff0534addd3b97a7c6ac84cfd2d85e9de512030ca3
ENV TZ="Europe/Oslo"
COPY target/*.jar app.jar
CMD ["-jar","app.jar"]