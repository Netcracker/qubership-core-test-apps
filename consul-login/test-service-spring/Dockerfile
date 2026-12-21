FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.3@sha256:9b4217610d46207e1fd6bf5a34b2bbf8af6553ab50c7184a8577f535eb06ab4b
LABEL maintainer="qubership"

COPY --chown=10001:0 target/consul-login-test-service-spring-*.jar /app/consul-login-test-service-spring.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

CMD ["/usr/bin/java", "-Xmx128m", "-jar", "/app/consul-login-test-service-spring.jar"]
