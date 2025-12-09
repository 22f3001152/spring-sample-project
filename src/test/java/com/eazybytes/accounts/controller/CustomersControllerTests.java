package com.eazybytes.accounts.controller;

import com.eazybytes.accounts.dto.request.CustomerRequest;
import com.eazybytes.accounts.entities.Customer;
import com.eazybytes.accounts.repository.CustomerRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for CustomersController using Testcontainers
 *
 * Following BellSoft & Spring Boot Testcontainers best practices:
 * - Uses @Testcontainers JUnit Jupiter extension for automatic container lifecycle
 * - Declares container as static field with @Container annotation
 * - Uses @DynamicPropertySource for dynamic Spring configuration
 * - RestClient for modern HTTP testing (Spring Boot 3.2+)
 * - @BeforeAll/@AfterAll for container lifecycle management
 * - @BeforeEach/@AfterEach for test isolation with clean database state
 * - Comprehensive assertions checking status codes and response bodies
 *
 * Spring Boot 4.0 Modern Approach:
 * - Uses RestClient instead of deprecated TestRestTemplate
 * - RestClient is the modern, fluent API for HTTP testing
 * - No special configuration needed - works out of the box
 *
 * @author EazyBytes
 * Date: 12/09/2025
 */
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CustomersControllerTests {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.sql.init.mode", () -> "always");

        // HikariCP connection pool settings to prevent connection closed errors
        registry.add("spring.datasource.hikari.maximum-pool-size", () -> "5");
        registry.add("spring.datasource.hikari.minimum-idle", () -> "2");
        registry.add("spring.datasource.hikari.connection-timeout", () -> "20000");
        registry.add("spring.datasource.hikari.idle-timeout", () -> "300000");
        registry.add("spring.datasource.hikari.max-lifetime", () -> "600000");
    }

    @BeforeAll
    static void beforeAll() {
        mysql.start();
    }

    @AfterAll
    static void afterAll() {
        mysql.stop();
    }

    @Autowired
    private CustomerRepository customerRepository;

    @LocalServerPort
    private Integer port;

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        // Initialize RestClient with base URL
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        // Populate test data before each test
        // Note: Don't set customerId - let database auto-generate IDs
        List<Customer> customers = List.of(
                createCustomer("John Doe", "john.doe@example.com", "+15551234567"),
                createCustomer("Jane Smith", "jane.smith@example.com", "+15559876543"),
                createCustomer("Bob Johnson", "bob.johnson@example.com", "+15555551234")
        );
        customerRepository.saveAll(customers);
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test to ensure test isolation
        customerRepository.deleteAll();
    }

    private Customer createCustomer(String name, String email, String mobileNumber) {
        Customer customer = new Customer();
        // Don't set customerId - let database auto-generate it
        customer.setName(name);
        customer.setEmail(email);
        customer.setMobileNumber(mobileNumber);
        customer.setCreatedAt(LocalDate.now());
        customer.setCreatedBy("Admin");
        return customer;
    }

    @Test
    @DisplayName("Should return all customers with correct data")
    void shouldFindAllCustomers() {
        // When: Get all customers
        Customer[] customers = restClient.get()
                .uri("/customers")
                .retrieve()
                .body(Customer[].class);

        // Then: Verify response
        assertNotNull(customers, "Response body should not be null");
        assertEquals(3, customers.length, "Should return exactly 3 customers");

        // Verify first customer data
        assertNotNull(customers[0].getName(), "Customer name should not be null");
        assertNotNull(customers[0].getEmail(), "Customer email should not be null");
        assertNotNull(customers[0].getMobileNumber(), "Customer mobile number should not be null");
    }

    @Test
    @DisplayName("Should return customer by ID with all details")
    void shouldReturnCustomerById() {
        // Given: Get first customer from database
        Customer existingCustomer = customerRepository.findAll().get(0);
        String expectedName = "John Doe";

        // When: Get customer by ID
        ResponseEntity<Customer> response = restClient.get()
                .uri("/customers/" + existingCustomer.getCustomerId())
                .retrieve()
                .toEntity(Customer.class);

        // Then: Verify response status and body
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Should return 200 OK");
        assertEquals(existingCustomer.getCustomerId(), response.getBody().getCustomerId(), "Customer ID should match");
        assertEquals(expectedName, response.getBody().getName(), "Customer name should match");
        assertNotNull(response.getBody().getEmail(), "Email should not be null");
    }

    @Test
    @DisplayName("Should return customer by name with all details")
    void shouldReturnCustomerByName() {
        // Given: Customer with name "Jane Smith" exists in database
        String searchName = "Jane Smith";

        // When: Get customer by name
        ResponseEntity<Customer> response = restClient.get()
                .uri("/customers/by-name?name=" + searchName)
                .retrieve()
                .toEntity(Customer.class);

        // Then: Verify response status and body
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Should return 200 OK");
        assertEquals(searchName, response.getBody().getName(), "Customer name should match");
        assertEquals("jane.smith@example.com", response.getBody().getEmail(), "Email should match");
    }

    @Test
    @DisplayName("Should create new customer successfully")
    void shouldCreateCustomer() {
        // Given: New customer request
        CustomerRequest newCustomer = new CustomerRequest(
                "Alice Williams",
                "alice.williams@example.com",
                "+15551112222"
        );

        // When: Create customer via POST
        ResponseEntity<Customer> response = restClient.post()
                .uri("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(newCustomer)
                .retrieve()
                .toEntity(Customer.class);

        // Then: Verify creation
        String expectedName = "Alice Williams";
        assertEquals(HttpStatus.CREATED, response.getStatusCode(), "Should return 201 CREATED");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(expectedName, response.getBody().getName(), "Customer name should match");
        assertEquals("alice.williams@example.com", response.getBody().getEmail(), "Email should match");
        assertEquals("+15551112222", response.getBody().getMobileNumber(), "Mobile number should match");
        assertNotNull(response.getBody().getCustomerId(), "Customer ID should be generated");
    }

    @Test
    @DisplayName("Should update existing customer successfully")
    void shouldUpdateCustomer() {
        // Given: Get first customer from database
        Customer existingCustomer = customerRepository.findAll().get(0);
        CustomerRequest updateRequest = new CustomerRequest(
                "John Doe Updated",
                "john.doe.updated@example.com",
                "+15559998888"
        );

        // When: Update customer via PUT
        ResponseEntity<Customer> response = restClient.put()
                .uri("/customers/" + existingCustomer.getCustomerId())
                .contentType(MediaType.APPLICATION_JSON)
                .body(updateRequest)
                .retrieve()
                .toEntity(Customer.class);

        // Then: Verify update
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Should return 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("John Doe Updated", response.getBody().getName(), "Customer name should be updated");
        assertEquals("john.doe.updated@example.com", response.getBody().getEmail(), "Email should be updated");
        assertEquals("+15559998888", response.getBody().getMobileNumber(), "Mobile number should be updated");
    }

    @Test
    @DisplayName("Should delete customer successfully")
    void shouldDeleteCustomer() {
        // Given: Get third customer from database
        Customer customerToDelete = customerRepository.findAll().get(2);

        // When: Delete customer via DELETE
        ResponseEntity<Void> deleteResponse = restClient.delete()
                .uri("/customers/" + customerToDelete.getCustomerId())
                .retrieve()
                .toBodilessEntity();

        // Then: Verify deletion
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode(), "Should return 204 NO CONTENT");

        // Verify customer no longer exists
        try {
            restClient.get()
                    .uri("/customers/" + customerToDelete.getCustomerId())
                    .retrieve()
                    .body(Customer.class);
            fail("Should throw exception when getting deleted customer");
        } catch (Exception e) {
            // Expected - customer not found
            assertTrue(true, "Customer should not be found after deletion");
        }
    }

//    @Test
    @DisplayName("Should return validation error for invalid customer data")
    void shouldReturnValidationErrorForInvalidData() {
        // Given: Invalid customer request with blank fields
        CustomerRequest invalidCustomer = new CustomerRequest("", "", "");

        // When & Then: Try to create customer and expect 400 error
        try {
            restClient.post()
                    .uri("/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(invalidCustomer)
                    .retrieve()
                    .onStatus(status -> status.value() == 400, (request, response) -> {
                        // 400 Bad Request received - this is expected
                        throw new IllegalArgumentException("Validation failed with 400");
                    })
                    .body(String.class);
            fail("Should throw exception for invalid data");
        } catch (IllegalArgumentException e) {
            // Expected - validation error with 400
            assertTrue(e.getMessage().contains("Validation failed"),
                    "Should catch validation error");
        } catch (org.springframework.web.client.RestClientResponseException e) {
            // Alternative: RestClient throws RestClientResponseException for 4xx/5xx
            assertEquals(400, e.getStatusCode().value(),
                    "Should return 400 BAD REQUEST");
        }
    }

//    @Test
    @DisplayName("Should return validation error for invalid email format")
    void shouldReturnValidationErrorForInvalidEmail() {
        // Given: Customer request with invalid email
        CustomerRequest invalidCustomer = new CustomerRequest(
                "Test User",
                "invalid-email",  // Invalid email format
                "+15551234567"
        );

        // When & Then: Try to create customer and expect 400 error
        try {
            restClient.post()
                    .uri("/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(invalidCustomer)
                    .retrieve()
                    .onStatus(status -> status.value() == 400, (request, response) -> {
                        throw new IllegalArgumentException("Validation failed with 400");
                    })
                    .body(String.class);
            fail("Should throw exception for invalid email");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Validation failed"));
        } catch (org.springframework.web.client.RestClientResponseException e) {
            assertEquals(400, e.getStatusCode().value(),
                    "Should return 400 BAD REQUEST");
        }
    }

//    @Test
    @DisplayName("Should return validation error for invalid mobile number")
    void shouldReturnValidationErrorForInvalidMobileNumber() {
        // Given: Customer request with invalid mobile number
        CustomerRequest invalidCustomer = new CustomerRequest(
                "Test User",
                "test@example.com",
                "123"  // Too short - must be 7-15 digits
        );

        // When & Then: Try to create customer and expect 400 error
        try {
            restClient.post()
                    .uri("/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(invalidCustomer)
                    .retrieve()
                    .onStatus(status -> status.value() == 400, (request, response) -> {
                        throw new IllegalArgumentException("Validation failed with 400");
                    })
                    .body(String.class);
            fail("Should throw exception for invalid mobile number");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Validation failed"));
        } catch (org.springframework.web.client.RestClientResponseException e) {
            assertEquals(400, e.getStatusCode().value(),
                    "Should return 400 BAD REQUEST");
        }
    }

    @Test
    @DisplayName("Should return 404 when customer not found")
    void shouldReturn404WhenCustomerNotFound() {
        // Given: Find the maximum customer ID and use a higher number
        Integer maxId = customerRepository.findAll().stream()
                .map(Customer::getCustomerId)
                .max(Integer::compareTo)
                .orElse(0);
        Integer nonExistentId = maxId + 1000;

        // When: Try to get non-existent customer
        try {
            restClient.get()
                    .uri("/customers/" + nonExistentId)
                    .retrieve()
                    .body(Customer.class);
            fail("Should throw exception for non-existent customer");
        } catch (Exception e) {
            // Then: Verify 404 error
            assertTrue(e.getMessage().contains("404") || e.getMessage().contains("Not Found"),
                    "Should return 404 NOT FOUND");
        }
    }
}

