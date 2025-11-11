package com.bajaj.challenge.sqlchallenge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@SpringBootApplication
public class BajajSqlChallengeApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajSqlChallengeApplication.class, args);
    }

    @Override
    public void run(String... args) {
        RestTemplate restTemplate = new RestTemplate();

        try {
            // STEP 1: Generate Webhook and Access Token
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            String requestBody = """
                {
                  "name": "Veeresh Amaragatti",
                  "regNo": "PES1UG23CS847",
                  "email": "pes1ug23cs847@pesu.pes.edu"
                }
                """;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(generateUrl, entity, Map.class);

            if (response.getBody() == null) {
                System.err.println("❌ No response from generateWebhook API");
                return;
            }

            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            System.out.println("✅ Webhook: " + webhookUrl);
            System.out.println("✅ Access Token: " + accessToken);

            if (webhookUrl == null || accessToken == null) {
                System.err.println("❌ Missing webhook or token");
                return;
            }

            // STEP 2: SQL Solution (for Odd RegNo)
            String finalQuery = "SELECT p.amount AS SALARY, CONCAT(e.first_name, ' ', e.last_name) AS NAME, TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE, d.department_name AS DEPARTMENT_NAME FROM payments p JOIN employee e ON p.emp_id = e.emp_id JOIN department d ON e.department = d.department_id WHERE DAY(p.payment_time) != 1 ORDER BY p.amount DESC LIMIT 1";

            // STEP 3: Submit Solution
            submitSolution(restTemplate, webhookUrl, accessToken, finalQuery);

        } catch (Exception e) {
            System.err.println("⚠️ Unexpected Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void submitSolution(RestTemplate restTemplate, String webhookUrl, String accessToken, String finalQuery) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            // EXACTLY AS PER PROBLEM STATEMENT — no "Bearer"
            headers.set("Authorization", accessToken.trim());

            // Proper JSON body with escaped quotes
            String jsonBody = "{ \"finalQuery\": \"" + finalQuery.replace("\"", "\\\"") + "\" }";

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("✅ Submission Response: " + response.getBody());
        } catch (Exception e) {
            System.err.println("⚠️ Submission Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
