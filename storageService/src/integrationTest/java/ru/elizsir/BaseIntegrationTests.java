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
import ru.elizsir.domain.storages.CarModelsStorage;
import ru.elizsir.domain.storages.CarsStorage;
import ru.elizsir.domain.storages.SparePartsInfoStorage;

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

    protected final List<UUID> createdCarModel = new ArrayList<>();

    protected final List<UUID> createdSparePart = new ArrayList<>();

    protected final List<UUID> createdCar = new ArrayList<>();

    @Autowired
    protected CarModelsStorage carModelsStorage;

    @Autowired
    protected SparePartsInfoStorage sparePartsInfoStorage;

    @Autowired
    protected CarsStorage carsStorage;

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

        createdCarModel.forEach(id -> {
            if (carModelsStorage.findById(id).isPresent()) {
                ru.elizsir.domain.entities.cars.CarModel carModel = carModelsStorage.findById(id).get();
                carModel.setDeleted(true);
                carModelsStorage.save(carModel);
            }
        });
        createdCarModel.clear();

        createdSparePart.forEach(id -> {
            if (sparePartsInfoStorage.findById(id).isPresent()) {
                ru.elizsir.domain.entities.spareParts.SparePartInfo sparePart = sparePartsInfoStorage.findById(id).get();
                sparePart.setDeleted(true);
                sparePartsInfoStorage.save(sparePart);
            }
        });
        createdSparePart.clear();

        createdCar.forEach(id -> {
            if (carsStorage.findById(id).isPresent()) {
                ru.elizsir.domain.entities.cars.Car car = carsStorage.findById(id).get();
                car.setDeleted(true);
                carsStorage.save(car);
            }
        });
        createdCar.clear();
    }

    @AfterAll
    static void tearDown() {

        if (postgres != null && postgres.isRunning()) {
            postgres.stop();
        }
    }
}