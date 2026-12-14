FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-27@sha256:d39b78f662fb775a97c43085463e96bcdde68e0c5314cdd2c3e9bfd308f3dc26
ENV TZ="Europe/Oslo"
COPY target/*.jar app.jar
CMD ["-jar","app.jar"]