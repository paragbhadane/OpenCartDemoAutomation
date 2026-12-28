package com.opencart.api;

import io.restassured.RestAssured;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OpenCartAddressCrudTest {

    private static final String BASE_URL = "http://127.0.0.1:8081";
    private static final String VALID_EMAIL = "pwtest_1797391640970@example.com";
    private static final String VALID_PASSWORD = "TestPassword123!";
    private static final String INVALID_EMAIL = "invalid_oc_user@example.com";
    private static final String INVALID_PASSWORD = "WrongPassword99!";

    private CookieFilter cookies;
    private final List<Map<String, Object>> apiResponses = new ArrayList<>();
    private String customerToken;
    private String addressId;
    private String editUrl;
    private String deleteUrl;

    @BeforeClass
    public void configureRestAssured() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        cookies = new CookieFilter();
        apiResponses.clear();
        RestAssured.filters(cookies, responseRecorder());
    }

    @AfterClass
    public void writeApiResponses() throws Exception {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("baseUrl", BASE_URL);
        report.put("hitCount", apiResponses.size());
        report.put("hits", apiResponses);

        File responseFile = new File(
                System.getProperty("user.dir") + File.separator + "Rest Api"
                        + File.separator + "responses.json");
        responseFile.getParentFile().mkdirs();
        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(responseFile, report);
    }

    private Filter responseRecorder() {
        return new Filter() {
            @Override
            public io.restassured.response.Response filter(
                    FilterableRequestSpecification requestSpec,
                    FilterableResponseSpecification responseSpec,
                    FilterContext context) {
                io.restassured.response.Response response = context.next(requestSpec, responseSpec);

                Map<String, Object> hit = new LinkedHashMap<>();
                hit.put("sequence", apiResponses.size() + 1);
                hit.put("method", requestSpec.getMethod());
                hit.put("url", requestSpec.getURI());
                hit.put("statusCode", response.statusCode());
                hit.put("statusLine", response.getStatusLine());
                hit.put("contentType", response.getContentType());
                hit.put("responseBody", response.getBody().asString());
                apiResponses.add(hit);

                return response;
            }
        };
    }

    @Test(priority = 1)
    public void verifyLoginPageAndInvalidCredentials() {
        Response loginPage = RestAssured.given()
                .filter(cookies)
                .accept(ContentType.HTML)
                .get("/index.php?route=account/login")
                .then()
                .extract()
                .response();

        Assert.assertEquals(loginPage.statusCode(), 200);

        String loginAction = extractLoginAction(loginPage.body().asString());
        Assert.assertNotNull(loginAction);

        Response invalidLogin = RestAssured.given()
                .filter(cookies)
                .contentType(ContentType.URLENC)
                .formParam("email", INVALID_EMAIL)
                .formParam("password", INVALID_PASSWORD)
                .post(loginAction)
                .then()
                .extract()
                .response();

        Assert.assertEquals(invalidLogin.statusCode(), 200);
        Assert.assertTrue(invalidLogin.body().asString().contains("No match"));
    }

    @Test(priority = 2)
    public void verifyValidLoginAndCustomerSession() {
        Response loginPage = RestAssured.given()
                .filter(cookies)
                .accept(ContentType.HTML)
                .get("/index.php?route=account/login")
                .then()
                .extract()
                .response();

        String loginAction = extractLoginAction(loginPage.body().asString());

        Response validLogin = RestAssured.given()
                .filter(cookies)
                .contentType(ContentType.URLENC)
                .formParam("email", VALID_EMAIL)
                .formParam("password", VALID_PASSWORD)
                .post(loginAction)
                .then()
                .extract()
                .response();

        Assert.assertEquals(validLogin.statusCode(), 200);
        String redirect = JsonPath.from(validLogin.body().asString()).getString("redirect");
        Assert.assertNotNull(redirect);

        redirect = normalizeUrl(redirect);
        Matcher tokenMatch = Pattern.compile("customer_token=([^&]+)").matcher(redirect);
        Assert.assertTrue(tokenMatch.find());
        customerToken = tokenMatch.group(1);

        Response accountPage = RestAssured.given()
                .filter(cookies)
                .get(redirect)
                .then()
                .extract()
                .response();

        Assert.assertEquals(accountPage.statusCode(), 200);
        Assert.assertTrue(accountPage.body().asString().contains("My Account"));
    }

    @Test(priority = 3)
    public void createAddress() {
        String addressFormUrl = BASE_URL
                + "/index.php?route=account/address.form&language=en-gb&customer_token="
                + customerToken;

        Response addressForm = RestAssured.given()
                .filter(cookies)
                .get(addressFormUrl)
                .then()
                .extract()
                .response();

        String saveUrl = extractFormAction(addressForm.body().asString(), "form-address");
        Assert.assertNotNull(saveUrl);

        Response createResponse = RestAssured.given()
                .filter(cookies)
                .contentType(ContentType.URLENC)
                .formParams(createAddressParams(false))
                .post(saveUrl)
                .then()
                .extract()
                .response();

        Assert.assertEquals(createResponse.statusCode(), 200);
        String redirect = normalizeUrl(
                JsonPath.from(createResponse.body().asString()).getString("redirect"));
        Assert.assertTrue(redirect.contains("route=account/address"));
    }

    @Test(priority = 4)
    public void readAddress() {
        Response addressList = getAddressList();
        Assert.assertEquals(addressList.statusCode(), 200);

        Matcher rowMatcher = Pattern.compile("<tr[^>]*>(.*?)</tr>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(addressList.body().asString());
        while (rowMatcher.find()) {
            String row = rowMatcher.group(1);
            if (!row.contains("123 API Street")) {
                continue;
            }

            String editHref = extractHref(row, "account/address.form");
            String deleteHref = extractHref(row, "account/address.delete");
            editUrl = editHref == null ? null : normalizeUrl(editHref);
            deleteUrl = deleteHref == null ? null : normalizeUrl(deleteHref);

            if (editUrl != null) {
                Matcher idMatch = Pattern.compile("address_id=(\\d+)").matcher(editUrl);
                if (idMatch.find()) {
                    addressId = idMatch.group(1);
                }
            }
            break;
        }

        Assert.assertNotNull(addressId);
        Assert.assertNotNull(editUrl);
        Assert.assertNotNull(deleteUrl);
    }

    @Test(priority = 5)
    public void updateAddress() {
        Response updateForm = RestAssured.given()
                .filter(cookies)
                .get(editUrl)
                .then()
                .extract()
                .response();

        String updateUrl = extractFormAction(updateForm.body().asString(), "form-address");
        Assert.assertNotNull(updateUrl);

        Response updateResponse = RestAssured.given()
                .filter(cookies)
                .contentType(ContentType.URLENC)
                .formParams(updateAddressParams())
                .post(updateUrl)
                .then()
                .extract()
                .response();

        Assert.assertEquals(updateResponse.statusCode(), 200);
        Assert.assertFalse(updateResponse.body().asString().contains("Default address required"));

        Response addressList = getAddressList();
        Assert.assertTrue(addressList.body().asString().contains("456 Updated API Street"));
    }

    @Test(priority = 6)
    public void deleteAddress() {
        ensureAnotherAddressIsDefault();

        Response deleteResponse = RestAssured.given()
                .filter(cookies)
                .get(deleteUrl)
                .then()
                .extract()
                .response();

        Assert.assertEquals(deleteResponse.statusCode(), 200);

        Response addressList = getAddressList();
        boolean deletedFromList = !addressList.body().asString().contains("456 Updated API Street");
        boolean deleteConfirmed = deleteResponse.body().asString().contains("successfully deleted");
        Assert.assertTrue(deleteConfirmed || deletedFromList);
    }

    private Response getAddressList() {
        return RestAssured.given()
                .filter(cookies)
                .get(BASE_URL + "/index.php?route=account/address&language=en-gb&customer_token="
                        + customerToken)
                .then()
                .extract()
                .response();
    }

    private void ensureAnotherAddressIsDefault() {
        Response addressList = getAddressList();
        Matcher rowMatcher = Pattern.compile("<tr[^>]*>(.*?)</tr>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(addressList.body().asString());

        while (rowMatcher.find()) {
            String row = rowMatcher.group(1);
            if (row.contains("456 Updated API Street")) {
                continue;
            }

            Matcher fallbackEdit = Pattern.compile(
                    "href=\"([^\"]*account/address\\.form[^\"]*)\"",
                    Pattern.CASE_INSENSITIVE).matcher(row);
            if (!fallbackEdit.find()) {
                continue;
            }

            String fallbackEditUrl = normalizeUrl(html(fallbackEdit.group(1)));
            Response fallbackForm = RestAssured.given()
                    .filter(cookies)
                    .get(fallbackEditUrl)
                    .then()
                    .extract()
                    .response();
            String fallbackSaveUrl = extractFormAction(
                    fallbackForm.body().asString(), "form-address");
            if (fallbackSaveUrl == null) {
                continue;
            }

            RestAssured.given()
                    .filter(cookies)
                    .contentType(ContentType.URLENC)
                    .formParams(createFallbackAddressParams(true))
                    .post(fallbackSaveUrl)
                    .then()
                    .extract()
                    .response();
            return;
        }
    }

    private static String extractLoginAction(String html) {
        Matcher matcher = Pattern.compile(
                "<form[^>]*action=\"([^\"]*account/login\\.login[^\"]*)\"",
                Pattern.CASE_INSENSITIVE).matcher(html);
        return matcher.find() ? normalizeUrl(html(matcher.group(1))) : null;
    }

    private static String extractFormAction(String html, String formId) {
        Matcher formMatcher = Pattern.compile("<form\\b[^>]*>", Pattern.CASE_INSENSITIVE)
                .matcher(html);
        while (formMatcher.find()) {
            String formTag = formMatcher.group();
            if (!Pattern.compile("id=\"" + Pattern.quote(formId) + "\"",
                    Pattern.CASE_INSENSITIVE).matcher(formTag).find()) {
                continue;
            }

            Matcher actionMatcher = Pattern.compile("action=\"([^\"]+)\"",
                    Pattern.CASE_INSENSITIVE).matcher(formTag);
            if (actionMatcher.find()) {
                return normalizeUrl(html(actionMatcher.group(1)));
            }
        }
        return null;
    }

    private static String extractHref(String html, String route) {
        Matcher matcher = Pattern.compile(
                "href=\"([^\"]*" + Pattern.quote(route) + "[^\"]*)\"",
                Pattern.CASE_INSENSITIVE).matcher(html);
        return matcher.find() ? html(matcher.group(1)) : null;
    }

    private static Map<String, Object> createAddressParams(boolean isDefault) {
        return Map.of(
                "firstname", "Crud",
                "lastname", "Tester",
                "company", "QA",
                "address_1", "123 API Street",
                "address_2", "",
                "city", "London",
                "postcode", "NW1 6XE",
                "country_id", "222",
                "zone_id", "3553",
                "default", isDefault ? "1" : "0");
    }

    private static Map<String, Object> updateAddressParams() {
        return Map.of(
                "firstname", "Crud",
                "lastname", "Updated",
                "company", "QA",
                "address_1", "456 Updated API Street",
                "address_2", "",
                "city", "London",
                "postcode", "SW1A 1AA",
                "country_id", "222",
                "zone_id", "3553",
                "default", "1");
    }

    private static Map<String, Object> createFallbackAddressParams(boolean isDefault) {
        return Map.of(
                "firstname", "Fallback",
                "lastname", "Address",
                "company", "",
                "address_1", "123 Fallback Street",
                "address_2", "",
                "city", "London",
                "postcode", "NW1 6XE",
                "country_id", "222",
                "zone_id", "3553",
                "default", isDefault ? "1" : "0");
    }

    private static String normalizeUrl(String url) {
        url = html(url);
        return url.replace("localhost:8081", "127.0.0.1:8081");
    }

    private static String html(String value) {
        return value
                .replace("&amp;", "&")
                .replace("&#038;", "&")
                .replace("&#38;", "&")
                .replace("&quot;", "\"")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&#x2F;", "/");
    }
}
