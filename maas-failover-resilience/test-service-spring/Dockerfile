FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.2@sha256:334560685e2423c2d95f04fe606154ba4a0dd6f039a17f2514d10e8c8db0e0bf
LABEL maintainer="qubership"

COPY --chown=10001:0 target/maas-failover-test-service-spring-*.jar /app/maas-failover-test-service-spring.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

# More heap than the mesh apps get: this one holds a connection pool and an operation timeline.
CMD ["/usr/bin/java", "-Xmx192m", "-jar", "/app/maas-failover-test-service-spring.jar"]
