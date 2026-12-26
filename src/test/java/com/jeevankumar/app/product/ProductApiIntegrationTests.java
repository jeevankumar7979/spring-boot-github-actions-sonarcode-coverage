package com.jeevankumar.app.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jeevankumar.app.repository.ProductRepository;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductApiIntegrationTests {

	private static final Pattern PRODUCT_ID = Pattern.compile("\"id\":(\\d+)");

	private final HttpClient httpClient = HttpClient.newHttpClient();

	@Autowired
	private ProductRepository productRepository;

	@LocalServerPort
	private int port;

	@BeforeEach
	void clearProducts() {
		productRepository.deleteAll();
	}

	@Test
	void supportsProductCreateReadUpdateAndDelete() throws Exception {
		HttpResponse<String> created = request("POST", "/api/products",
				"{\"name\":\"Desk lamp\",\"description\":\"Adjustable LED lamp\",\"price\":29.99}");

		assertEquals(HttpStatus.CREATED.value(), created.statusCode());
		assertTrue(created.headers().firstValue("Location").isPresent());
		Matcher idMatcher = PRODUCT_ID.matcher(created.body());
		assertTrue(idMatcher.find());
		String id = idMatcher.group(1);
		assertTrue(created.body().contains("Desk lamp"));

		HttpResponse<String> fetched = request("GET", "/api/products/" + id, null);
		assertEquals(HttpStatus.OK.value(), fetched.statusCode());
		assertTrue(fetched.body().contains("Desk lamp"));

		HttpResponse<String> updated = request("PUT", "/api/products/" + id,
				"{\"name\":\"Reading lamp\",\"description\":\"Warm light\",\"price\":34.50}");
		assertEquals(HttpStatus.OK.value(), updated.statusCode());
		assertTrue(updated.body().contains("Reading lamp"));
		assertTrue(updated.body().contains("34.50"));

		HttpResponse<String> listed = request("GET", "/api/products", null);
		assertEquals(HttpStatus.OK.value(), listed.statusCode());
		assertTrue(listed.body().contains("Reading lamp"));

		assertEquals(HttpStatus.NO_CONTENT.value(),
				request("DELETE", "/api/products/" + id, null).statusCode());
		assertEquals(HttpStatus.NOT_FOUND.value(),
				request("GET", "/api/products/" + id, null).statusCode());
	}

	@Test
	void returnsNotFoundForMissingProductOperations() throws Exception {
		String path = "/api/products/987654321";
		assertEquals(HttpStatus.NOT_FOUND.value(), request("GET", path, null).statusCode());
		assertEquals(HttpStatus.NOT_FOUND.value(), request("PUT", path,
				"{\"name\":\"Missing\",\"description\":\"\",\"price\":1.00}").statusCode());
		assertEquals(HttpStatus.NOT_FOUND.value(), request("DELETE", path, null).statusCode());
	}

	@Test
	void rejectsInvalidProductRequests() throws Exception {
		HttpResponse<String> response = request("POST", "/api/products",
				"{\"name\":\" \",\"description\":\"Invalid name\",\"price\":-1.00}");

		assertEquals(HttpStatus.BAD_REQUEST.value(), response.statusCode());
	}

	@Test
	void listsNoProductsWhenDatabaseIsEmpty() throws Exception {
		HttpResponse<String> response = request("GET", "/api/products", null);

		assertEquals(HttpStatus.OK.value(), response.statusCode());
		assertEquals("[]", response.body());
	}

	private HttpResponse<String> request(String method, String path, String body)
			throws IOException, InterruptedException {
		HttpRequest.Builder builder = HttpRequest.newBuilder()
				.uri(URI.create("http://localhost:" + port + path))
				.header("Content-Type", "application/json");
		HttpRequest.BodyPublisher publisher = body == null
				? HttpRequest.BodyPublishers.noBody()
				: HttpRequest.BodyPublishers.ofString(body);
		return httpClient.send(builder.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
	}
}
