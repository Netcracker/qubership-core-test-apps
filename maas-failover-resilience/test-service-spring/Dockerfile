FROM ghcr.io/netcracker/qubership-java-base:21-alpine-2.6.3@sha256:9b4217610d46207e1fd6bf5a34b2bbf8af6553ab50c7184a8577f535eb06ab4b
LABEL maintainer="qubership"

COPY --chown=10001:0 target/maas-failover-test-service-spring-*.jar /app/maas-failover-test-service-spring.jar

EXPOSE 8080

WORKDIR /app

USER 10001:10001

# More heap than the mesh apps get: this one holds a connection pool and an operation timeline.
CMD ["/usr/bin/java", "-Xmx192m", "-jar", "/app/maas-failover-test-service-spring.jar"]
