package com.mobiletest.utils;

import com.mobiletest.constants.AppConstants;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates Jira bug tickets automatically when tests fail.
 * Uses Jira REST API v3 with Basic Auth (email:token).
 *
 * Set in config.properties:
 *   jira.baseUrl   = https://your-org.atlassian.net
 *   jira.userEmail = your@email.com
 *   jira.token     = your_api_token
 */
public class JiraUtils {

    private static final Logger log = LogManager.getLogger(JiraUtils.class);

    private JiraUtils() {}

    /**
     * Creates a Jira Bug for the failed test.
     *
     * @param testName       name of the failing test
     * @param errorMessage   exception or assertion message
     * @param screenshotPath path to the failure screenshot (optional)
     * @return Jira issue key (e.g. "MTF-42") or empty string if creation failed / Jira not configured
     */
    public static String createBug(String testName, String errorMessage, String screenshotPath) {

        String baseUrl   = ConfigReader.getJiraBaseUrl();
        String email     = ConfigReader.getJiraUserEmail();
        String token     = ConfigReader.getJiraToken();

        if (baseUrl == null || baseUrl.isBlank() ||
            email  == null || email.isBlank()  ||
            token  == null || token.isBlank()) {
            log.warn("Jira not configured; skipping bug creation for: {}", testName);
            return "";
        }

        String auth = Base64.getEncoder()
                .encodeToString((email + ":" + token).getBytes());

        String summary     = "[Automation] " + testName + " failed";
        String description = buildDescription(testName, errorMessage, screenshotPath);

        Map<String, Object> fields = new HashMap<>();
        fields.put("summary", summary);
        fields.put("issuetype", Map.of("name", AppConstants.JIRA_ISSUE_TYPE));
        fields.put("project",   Map.of("key",  AppConstants.JIRA_PROJECT_KEY));
        fields.put("priority",  Map.of("name", "High"));
        fields.put("description", Map.of(
                "type",    "doc",
                "version", 1,
                "content", java.util.List.of(
                        Map.of("type", "paragraph",
                               "content", java.util.List.of(
                                       Map.of("type", "text", "text", description)
                               ))
                )
        ));
        fields.put("labels", java.util.List.of("automation", "regression"));

        Map<String, Object> payload = Map.of("fields", fields);

        try {
            Response response = RestAssured
                    .given()
                        .baseUri(baseUrl)
                        .header("Authorization", "Basic " + auth)
                        .contentType(ContentType.JSON)
                        .body(payload)
                    .when()
                        .post("/rest/api/3/issue")
                    .then()
                        .extract().response();

            int statusCode = response.getStatusCode();
            if (statusCode == 201) {
                String issueKey = response.jsonPath().getString("key");
                log.info("Jira bug created: {} for test: {}", issueKey, testName);
                return issueKey;
            } else {
                log.error("Jira bug creation failed. Status: {} Body: {}",
                        statusCode, response.asString());
                return "";
            }

        } catch (Exception e) {
            log.error("Exception while creating Jira bug: {}", e.getMessage());
            return "";
        }
    }

    // ── Add a comment to an existing issue ───────────────────────────────

    public static void addComment(String issueKey, String comment) {
        String baseUrl = ConfigReader.getJiraBaseUrl();
        String email   = ConfigReader.getJiraUserEmail();
        String token   = ConfigReader.getJiraToken();

        if (baseUrl == null || baseUrl.isBlank()) return;

        String auth = Base64.getEncoder()
                .encodeToString((email + ":" + token).getBytes());

        Map<String, Object> body = Map.of(
                "body", Map.of(
                        "type", "doc", "version", 1,
                        "content", java.util.List.of(
                                Map.of("type", "paragraph",
                                       "content", java.util.List.of(
                                               Map.of("type", "text", "text", comment)
                                       ))
                        )
                )
        );

        try {
            RestAssured.given()
                    .baseUri(baseUrl)
                    .header("Authorization", "Basic " + auth)
                    .contentType(ContentType.JSON)
                    .body(body)
                    .post("/rest/api/3/issue/" + issueKey + "/comment");
            log.info("Comment added to Jira issue: {}", issueKey);
        } catch (Exception e) {
            log.error("Failed to add comment to Jira: {}", e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private static String buildDescription(String testName, String errorMessage, String screenshotPath) {
        StringBuilder sb = new StringBuilder();
        sb.append("Test Name: ").append(testName).append("\n\n");
        sb.append("Environment: ").append(ConfigReader.getPlatform().toUpperCase())
          .append(" | ").append(ConfigReader.getDeviceName()).append("\n\n");
        sb.append("Error:\n").append(errorMessage).append("\n\n");
        if (screenshotPath != null && !screenshotPath.isBlank()) {
            sb.append("Screenshot: ").append(screenshotPath).append("\n");
        }
        return sb.toString();
    }
}
