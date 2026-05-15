package ru.elizsir;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.elizsir.domain.storages.ProductionOrdersStorage;
import ru.elizsir.domain.storages.StockOrdersStorage;
import ru.elizsir.domain.storages.TestDrivesStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class BaseIntegrationTests {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("production_service_test")
                    .withUsername("postgres")
                    .withPassword("postgres");

    protected final List<UUID> createdProductionOrder = new ArrayList<>();

    protected final List<UUID> createdStockOrder = new ArrayList<>();

    protected final List<UUID> createdTestDriveRequest = new ArrayList<>();

    @Autowired
    protected ProductionOrdersStorage productionOrdersStorage;

    @Autowired
    protected StockOrdersStorage stockOrdersStorage;

    @Autowired
    protected TestDrivesStorage testDrivesStorage;

    @LocalServerPort
    protected int port;

    @Autowired
    protected TestRestTemplate restTemplate;

    protected String adminToken;
    protected String userToken;
    protected String managerToken;
    protected String warehouseAdminToken;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                postgres::getUsername
        );

        registry.add(
                "spring.datasource.password",
                postgres::getPassword
        );

        registry.add(
                "spring.liquibase.enabled",
                () -> "true"
        );

        registry.add(
                "spring.jpa.hibernate.ddl-auto",
                () -> "validate"
        );
    }

    @BeforeEach
    void setUpAuth() {

        adminToken = AuthHelper.getAdminToken();
        userToken = AuthHelper.getUserToken();
        managerToken = AuthHelper.getManagerToken();
        warehouseAdminToken = AuthHelper.getWarehouseAdminToken();
    }

    protected HttpHeaders createAuthHeaders(String token) {

        HttpHeaders headers = new HttpHeaders();

        headers.set("Authorization", token);

        return headers;
    }

    @AfterEach
    void cleanUpTestData() {

        createdProductionOrder.forEach(productionOrdersStorage::deleteById);
        createdProductionOrder.clear();

        createdStockOrder.forEach(id -> {
            if (stockOrdersStorage.findById(id).isPresent()) {
                ru.elizsir.domain.entities.orders.StockOrder order = stockOrdersStorage.findById(id).get();
                order.setDeleted(true);
                stockOrdersStorage.save(order);
            }
        });
        createdStockOrder.clear();

        createdTestDriveRequest.forEach(id -> {
            if (testDrivesStorage.findById(id).isPresent()) {
                ru.elizsir.domain.entities.testDrive.TestDriveRequest testDrive = testDrivesStorage.findById(id).get();
                testDrive.setDeleted(true);
                testDrivesStorage.save(testDrive);
            }
        });
        createdTestDriveRequest.clear();
    }

    @AfterAll
    static void tearDown() {

        if (postgres != null && postgres.isRunning()) {
            postgres.stop();
        }
    }
}