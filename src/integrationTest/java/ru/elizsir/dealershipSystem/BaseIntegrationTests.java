//package ru.elizsir.dealershipSystem;
//
//import org.junit.jupiter.api.AfterAll;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.client.TestRestTemplate;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.http.HttpHeaders;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//import ru.elizsir.dealershipSystem.orderService.domain.storages.*;
//import ru.elizsir.dealershipSystem.storageService.domain.storages.CarModelsStorage;
//import ru.elizsir.dealershipSystem.storageService.domain.storages.CarsStorage;
//import ru.elizsir.dealershipSystem.storageService.domain.storages.SparePartsStorage;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Testcontainers
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
//public abstract class BaseIntegrationTests {
//
//    @Container
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
//            .withDatabaseName("dealershipSystem")
//            .withUsername("postgres")
//            .withPassword("postgres");
//
//    protected List<UUID> createdCar = new ArrayList<>();
//    protected List<UUID> createdSparePart = new ArrayList<>();
//    protected List<UUID> createdCarModel = new ArrayList<>();
//    protected List<UUID> createdOrder = new ArrayList<>();
//    protected List<UUID> createdTestDriveRequest = new ArrayList<>();
//
//    @Autowired
//    protected CarsStorage carsStorage;
//
//    @Autowired
//    protected SparePartsStorage sparePartsStorage;
//
//    @Autowired
//    protected CarModelsStorage carModelsStorage;
//
//    @Autowired
//    protected OrdersStorage ordersStorage;
//
//    @Autowired
//    protected TestDrivesStorage testDrivesStorage;
//
//    @LocalServerPort
//    protected int port;
//
//    @Autowired
//    protected TestRestTemplate restTemplate;
//
//    protected String adminToken;
//    protected String userToken;
//    protected String managerToken;
//    protected String warehouseAdminToken;
//
//    @DynamicPropertySource
//    static void properties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//        registry.add("spring.liquibase.enabled", () -> "true");
//        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
//    }
//
//    @BeforeEach
//    void setUpAuth() {
//        adminToken = AuthHelper.getAdminToken();
//        userToken = AuthHelper.getUserToken();
//        managerToken = AuthHelper.getManagerToken();
//        warehouseAdminToken = AuthHelper.getWarehouseAdminToken();
//    }
//
//    protected HttpHeaders createAuthHeaders(String token) {
//        HttpHeaders headers = new HttpHeaders();
//        headers.set("Authorization", token);
//        return headers;
//    }
//
//    @AfterEach
//    void cleanUpTestData() {
//        createdTestDriveRequest.forEach(testDrivesStorage::deleteById);
//        createdOrder.forEach(ordersStorage::deleteById);
//        createdCar.forEach(carsStorage::deleteById);
//        createdSparePart.forEach(sparePartsStorage::deleteById);
//        createdCarModel.forEach(carModelsStorage::deleteById);
//
//        createdCar.clear();
//        createdSparePart.clear();
//        createdCarModel.clear();
//        createdOrder.clear();
//        createdTestDriveRequest.clear();
//    }
//
//    @AfterAll
//    static void tearDown() {
//        if (postgres != null && postgres.isRunning()) {
//            postgres.stop();
//        }
//    }
//}