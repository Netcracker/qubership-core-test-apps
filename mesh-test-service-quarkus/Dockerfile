FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.4@sha256:9c9c9bca6ef56e67d19cbb6acbdb4e89b9822d4d6ed004703758cb166964a2f8
LABEL maintainer="qubership"

COPY --chown=10001:0 target/lib/* /app/lib/
COPY --chown=10001:0 target/mesh-test-service-quarkus-*-runner.jar /app/mesh-test-service-quarkus-runner.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

CMD ["/usr/bin/java", "-Xmx512m", "-jar", "/app/mesh-test-service-quarkus-runner.jar"]
