FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.2@sha256:334560685e2423c2d95f04fe606154ba4a0dd6f039a17f2514d10e8c8db0e0bf
LABEL maintainer="qubership"

COPY --chown=10001:0 target/consul-login-test-service-spring-*.jar /app/consul-login-test-service-spring.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

CMD ["/usr/bin/java", "-Xmx128m", "-jar", "/app/consul-login-test-service-spring.jar"]
