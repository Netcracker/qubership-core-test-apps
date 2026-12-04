package com.netcracker.it.spring;

import com.google.gson.Gson;
import com.netcracker.cloud.junit.cloudcore.extension.annotations.*;
import com.netcracker.it.common.model.TraceResponse;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Request;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URL;

import static com.netcracker.it.common.HttpClient.okHttpClient;
import static com.netcracker.it.spring.CommonOperations.ENVOY_ADMIN_PORT;
import static com.netcracker.it.spring.Const.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@EnableExtension
@Slf4j
@Tag("Mesh")
public class HttpIT {

    static String NAMESPACE = System.getenv("ENV_NAMESPACE");

    @PortForward(serviceName = @Value(PUBLIC_GW_SERVICE_NAME))
    private static URL publicGWServerUrl;

    @PortForward(serviceName = @Value(PRIVATE_GW_SERVICE_NAME))
    private static URL privateGWServerUrl;

    @PortForward(serviceName = @Value(INTERNAL_GW_SERVICE_NAME))
    private static URL internalGWServerUrl;

    @PortForward(serviceName = @Value(EGRESS_GW_SERVICE_NAME))
    private static URL egressGWServerUrl;

    @PortForward(serviceName = @Value(EGRESS_GW_SERVICE_NAME), port = @IntValue(value = ENVOY_ADMIN_PORT))
    private static URL egressGWAdminServerUrl;

    @Cloud
    private static KubernetesClient platformClient;

    @BeforeAll
    public static void init() throws Exception {
        assertNotNull(publicGWServerUrl);
        assertNotNull(internalGWServerUrl);
        assertNotNull(egressGWServerUrl);
        assertNotNull(platformClient);
    }

	@Test
	public void testRouteRegisteredByLib() throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/hello")
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			String jsonResponse = response.body().string();
			TraceResponse traceResponse = new Gson().fromJson(jsonResponse, TraceResponse.class);
			assertEquals(SERVICE_NAME, traceResponse.getFamilyName());
		}
	}

	@Test
	public void testRouteRegisteredDeclarative() throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/declarative_hello")
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			String stringResponse = response.body().string();
			assertEquals("Declarative hello from spring mesh test service", stringResponse);
		}
	}

	@Test
	public void testRouteRegisteredInCompositeGWWIthRoutingByHost() throws IOException {
		// via the spring proxy: on Istio host routing is done by the waypoint, which port-forward bypasses
		String stringResponse = getViaSpringProxy(SERVICE_NAME + ":8080/api/v1/mesh-test-service-spring/declarative_hello");
		assertEquals("Declarative hello from spring mesh test service", stringResponse);
	}

	@Test
	public void testRouteRegisteredInEgressGWtoCP() throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/egress")
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			String stringResponse = response.body().string();
			assertTrue(stringResponse.startsWith("Egress answered:"));
		}
	}

	@Test//Send not existed deployment version
	public void testContextPropagation() throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/hello/quarkus")
				.addHeader("X-Version","v999")
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			String jsonResponse = response.body().string();
			TraceResponse traceResponse = new Gson().fromJson(jsonResponse, TraceResponse.class);
			assertEquals("mesh-test-service-quarkus", traceResponse.getFamilyName());
			assertEquals("v999", traceResponse.getXversion());
		}
	}

	@Test
	public void testRouteToQuarkusService() throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/hello/quarkus")
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			String jsonResponse = response.body().string();
			TraceResponse traceResponse = new Gson().fromJson(jsonResponse, TraceResponse.class);
			assertEquals("mesh-test-service-quarkus", traceResponse.getFamilyName());
		}
	}

    @Test
    public void testCheckTrace() throws Exception {
        testCheckTrace("mesh-test-service-go:8080/api/v1/mesh-test-service-go/hello");
        testCheckTrace("mesh-test-service-go:1234/api/v1/mesh-test-service-go/1234/hello");
    }

    /**
     * The public gateway denies every request until an ALLOW matches. The test services permit
     * only {@code /api/v1/<service>/*}. A path outside those prefixes must be rejected. Core has
     * no such policy, so the case runs only when Istio is installed.
     */
    @Test
    public void testPublicGatewayDeniesPathOutsideServicePrefixes() throws IOException {
        boolean istioInstalled = platformClient.apps().deployments()
                .inNamespace("istio-system").withName("istiod").get() != null;
        assumeTrue(istioInstalled, "Istio is not installed; the public gateway does not deny by default");

        Request request = new Request.Builder()
                .url(publicGWServerUrl + "api/v1/not-a-mesh-test-service/hello")
                .get()
                .build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            String body = response.body().string();
            assertEquals(403, response.code(),
                    "public gateway allowed a path outside the mesh-test service prefixes: " + body);
        }
    }

	private void testCheckTrace(String url) throws Exception {
		log.info("testCheckTrace, url: {}", url);
		String jsonResponse = getViaSpringProxy(url);
		log.info("traceResponse: {}", jsonResponse);
	}

	private String getViaSpringProxy(String url) throws IOException {
		Request request = new Request.Builder()
				.url(publicGWServerUrl + "api/v1/mesh-test-service-spring/spring/proxy?url=" + url)
				.get()
				.build();
		try (Response response = okHttpClient.newCall(request).execute()) {
			assertEquals(200, response.code());
			return response.body().string();
		}
	}
}
