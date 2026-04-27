//package ru.elizsir.dealershipSystem;
//
//import org.springframework.http.*;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.Map;
//
//public class AuthHelper {
//
//    private static final String AUTH_SERVER_URL = "http://localhost:8180/realms/dealership-system/protocol/openid-connect/token";
//    private static final String CLIENT_ID = "dealership-system";
//
//    public static String getAdminToken() {
//        return getToken("system_admin", "1");
//    }
//
//    public static String getUserToken() {
//        return getToken("user", "1");
//    }
//
//    public static String getManagerToken() {
//        return getToken("manager", "1");
//    }
//
//    public static String getWarehouseAdminToken() {
//        return getToken("warehouse_admin", "1");
//    }
//
//    private static String getToken(String username, String password) {
//        RestTemplate restTemplate = new RestTemplate();
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
//        body.add("client_id", CLIENT_ID);
//        body.add("grant_type", "password");
//        body.add("username", username);
//        body.add("password", password);
//
//        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
//
//        try {
//            ResponseEntity<Map> response = restTemplate.postForEntity(AUTH_SERVER_URL, request, Map.class);
//            return "Bearer " + response.getBody().get("access_token");
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to get token for user: " + username, e);
//        }
//    }
//}