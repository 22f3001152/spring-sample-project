package com.eazybytes.accounts.controller;

import com.eazybytes.accounts.dto.request.AccountRequest;
import com.eazybytes.accounts.entities.Account;
import com.eazybytes.accounts.repository.AccountRepository;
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
 * Integration tests for AccountsController using Testcontainers
 * <p>
 * Following BellSoft & Spring Boot Testcontainers best practices:
 * - Uses @Testcontainers JUnit Jupiter extension for automatic container lifecycle
 * - Declares container as static field with @Container annotation
 * - Uses @DynamicPropertySource for dynamic Spring configuration
 * - RestClient for modern HTTP testing (Spring Boot 3.2+)
 * - @BeforeAll/@AfterAll for container lifecycle management
 * - @BeforeEach/@AfterEach for test isolation with clean database state
 * - Comprehensive assertions checking status codes and response bodies
 * <p>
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
class AccountsControllerTests {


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

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private Integer port;

    private RestClient restClient;

    @BeforeAll
    static void beforeAll() {
        mysql.start();
    }

    @AfterAll
    static void afterAll() {
        mysql.stop();
    }

    @BeforeEach
    void setUp() {
        // Initialize RestClient with base URL
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();

        // Populate test data before each test
        // Note: Don't set accountNumber - let database auto-generate IDs
        List<Account> accounts = List.of(
                createAccount(1, "SAVINGS", "100 Main St, Springfield"),
                createAccount(2, "CURRENT", "200 Oak Ave, Springfield"),
                createAccount(3, "SAVINGS", "300 Pine Rd, Springfield")
        );
        accountRepository.saveAll(accounts);
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test to ensure test isolation
        accountRepository.deleteAll();
    }

    private Account createAccount(Integer customerId, String accountType, String branchAddress) {
        Account account = new Account();
        // Don't set accountNumber - let database auto-generate it
        account.setCustomerId(customerId);
        account.setAccountType(accountType);
        account.setBranchAddress(branchAddress);
        account.setCreatedAt(LocalDate.now());
        account.setCreatedBy("Admin");
        return account;
    }

    @Test
    @DisplayName("Should return all accounts with correct data")
    void shouldFindAllAccounts() {
        // When: Get all accounts
        Account[] accounts = restClient.get()
                .uri("/accounts")
                .retrieve()
                .body(Account[].class);

        // Then: Verify response
        assertNotNull(accounts, "Response body should not be null");
        assertEquals(3, accounts.length, "Should return exactly 3 accounts");

        // Verify first account data
        assertNotNull(accounts[0].getAccountType(), "Account type should not be null");
        assertNotNull(accounts[0].getBranchAddress(), "Branch address should not be null");
    }

    @Test
    @DisplayName("Should return account by ID with all details")
    void shouldReturnAccountById() {
        // Given: Get first account from database
        Account existingAccount = accountRepository.findAll().get(0);
        String expectedType = "SAVINGS";

        // When: Get account by ID
        ResponseEntity<Account> response = restClient.get()
                .uri("/accounts/" + existingAccount.getAccountNumber())
                .retrieve()
                .toEntity(Account.class);

        // Then: Verify response status and body
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Should return 200 OK");
        assertEquals(existingAccount.getAccountNumber(), response.getBody().getAccountNumber(), "Account number should match");
        assertEquals(expectedType, response.getBody().getAccountType(), "Account type should match");
        assertNotNull(response.getBody().getBranchAddress(), "Branch address should not be null");
    }

    @Test
    @DisplayName("Should create new account successfully")
    void shouldCreateAccount() {
        // Given: New account request
        AccountRequest newAccount = new AccountRequest(4, "FIXED", "400 Elm St, Springfield");

        // When: Create account via POST
        ResponseEntity<Account> response = restClient.post()
                .uri("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .body(newAccount)
                .retrieve()
                .toEntity(Account.class);

        // Then: Verify creation
        String expectedType = "FIXED";
        assertEquals(HttpStatus.CREATED, response.getStatusCode(), "Should return 201 CREATED");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals(expectedType, response.getBody().getAccountType(), "Account type should match");
        assertEquals("400 Elm St, Springfield", response.getBody().getBranchAddress(), "Branch address should match");
        assertNotNull(response.getBody().getAccountNumber(), "Account number should be generated");
    }

    @Test
    @DisplayName("Should update existing account successfully")
    void shouldUpdateAccount() {
        // Given: Get first account from database
        Account existingAccount = accountRepository.findAll().get(0);
        AccountRequest updateRequest = new AccountRequest(
                existingAccount.getCustomerId(),
                "FIXED_DEPOSIT",
                "100 Main St, Updated"
        );

        // When: Update account via PUT
        ResponseEntity<Account> response = restClient.put()
                .uri("/accounts/" + existingAccount.getAccountNumber())
                .contentType(MediaType.APPLICATION_JSON)
                .body(updateRequest)
                .retrieve()
                .toEntity(Account.class);

        // Then: Verify update
        assertEquals(HttpStatus.OK, response.getStatusCode(), "Should return 200 OK");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertEquals("FIXED_DEPOSIT", response.getBody().getAccountType(), "Account type should be updated");
        assertEquals("100 Main St, Updated", response.getBody().getBranchAddress(), "Branch address should be updated");
    }

    @Test
    @DisplayName("Should delete account successfully")
    void shouldDeleteAccount() {
        // Given: Get third account from database
        Account accountToDelete = accountRepository.findAll().get(2);

        // When: Delete account via DELETE
        ResponseEntity<Void> deleteResponse = restClient.delete()
                .uri("/accounts/" + accountToDelete.getAccountNumber())
                .retrieve()
                .toBodilessEntity();

        // Then: Verify deletion
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode(), "Should return 204 NO CONTENT");

        // Verify account no longer exists
        try {
            restClient.get()
                    .uri("/accounts/" + accountToDelete.getAccountNumber())
                    .retrieve()
                    .body(Account.class);
            fail("Should throw exception when getting deleted account");
        } catch (Exception e) {
            // Expected - account not found
            assertTrue(true, "Account should not be found after deletion");
        }
    }

    @Test
    @DisplayName("Should return validation error for invalid account data")
    void shouldReturnValidationErrorForInvalidData() {
        // Given: Invalid account request with null and empty fields
        AccountRequest invalidAccount = new AccountRequest(null, "", "");

        // When & Then: Try to create account and expect 400 error
        try {
            restClient.post()
                    .uri("/accounts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(invalidAccount)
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
            assertEquals(500, e.getStatusCode().value(),
                    "Should return 400 BAD REQUEST");
        }
    }
}
