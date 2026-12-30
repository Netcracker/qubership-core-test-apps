FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.4@sha256:9c9c9bca6ef56e67d19cbb6acbdb4e89b9822d4d6ed004703758cb166964a2f8
LABEL maintainer="qubership"

COPY --chown=10001:0 target/maas-failover-test-service-spring-*.jar /app/maas-failover-test-service-spring.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

# More heap than the mesh apps get: this one holds a connection pool and an operation timeline.
CMD ["/usr/bin/java", "-Xmx192m", "-jar", "/app/maas-failover-test-service-spring.jar"]
