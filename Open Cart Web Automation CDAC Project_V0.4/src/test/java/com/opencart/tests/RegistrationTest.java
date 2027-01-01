package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 2: User Registration positive, negative, boundary, and edge-case tests.
 */
public class RegistrationTest extends BaseTest {

    @Test(dataProvider = "registerData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "regression", "functional", "positive", "negative", "critical" })
    public void verifyRegistrationScenarios(Map<String, String> row) {
        pages.common.clickRegister();
        assertThat(pages.register.getHeadingLocator())
                .hasText(PageRoute.REGISTER.getExpectedTitle());

        String exactEmail = row.get("exactEmail");
        String emailPrefix = row.get("emailPrefix");
        String email = (exactEmail != null && !exactEmail.isBlank())
                ? exactEmail
                : ((emailPrefix == null || emailPrefix.isBlank())
                        ? ""
                        : RandomDataCreator.getUniqueEmail(emailPrefix));

        pages.register.registerUser(
                row.get("firstName"),
                row.get("lastName"),
                email,
                row.get("password"),
                Boolean.parseBoolean(row.get("newsletter")),
                Boolean.parseBoolean(row.get("agreePrivacy")));

        String expectedResult = row.get("expectedResult");
        switch (expectedResult) {
            case "SUCCESS" -> {
                assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
                assertThat(pages.register.getHeadingLocator())
                        .hasText(PageRoute.REGISTER_SUCCESS.getExpectedTitle());
                pages.register.clickSuccessContinue();
                assertThat(pages.account.getMyAccountHeadingLocator())
                        .hasText(PageRoute.ACCOUNT.getExpectedTitle());
            }
            case "ERROR_DUPLICATE" -> assertThat(pages.common.getDangerAlertLocator())
                    .containsText(AlertMessage.DUPLICATE_EMAIL.getText());
            case "ERROR_PRIVACY" -> assertThat(pages.common.getDangerAlertLocator())
                    .containsText(AlertMessage.PRIVACY_POLICY_REQUIRED.getText());
            case "ERROR_VALIDATION" -> {
                assertThat(pages.common.getDangerAlertLocator())
                        .containsText(AlertMessage.PRIVACY_POLICY_REQUIRED.getText());
                assertThat(pages.register.getFirstNameErrorLocator())
                        .hasText(AlertMessage.FIRSTNAME_ERROR.getText());
                assertThat(pages.register.getLastNameErrorLocator())
                        .hasText(AlertMessage.LASTNAME_ERROR.getText());
                assertThat(pages.register.getEmailErrorLocator())
                        .hasText(AlertMessage.EMAIL_ERROR.getText());
                assertThat(pages.register.getPasswordErrorLocator())
                        .hasText(AlertMessage.PASSWORD_ERROR.getText());
            }
            case "ERROR_PASSWORD" -> assertThat(pages.register.getPasswordErrorLocator())
                    .hasText(AlertMessage.PASSWORD_ERROR.getText());
            default -> throw new IllegalArgumentException("Unknown expectedResult: " + expectedResult);
        }
    }

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyInvalidEmailFormats() {
        pages.common.clickRegister();

        // HTML5 browser constraint blocks "invalid@" before AJAX submit
        pages.register.registerUser("Jane", "Doe", "invalid@", "ValidPass12!", false, true);
        Assert.assertTrue(pages.register.isEmailHtml5Invalid(),
                "HTML5 constraint should mark 'invalid@' as invalid");
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER.getRouteParam()));

        // "a@b" passes Chromium HTML5 validation and triggers OpenCart server-side #error-email
        pages.register.registerUser("Jane", "Doe", "a@b", "ValidPass12!", false, true);
        assertThat(pages.register.getEmailErrorLocator())
                .hasText(AlertMessage.EMAIL_ERROR.getText());
    }

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyIndividualMandatoryFieldValidation() {
        pages.common.clickRegister();
        String validEmail = RandomDataCreator.getUniqueEmail("indreg");

        // Missing First Name only
        pages.register.registerUser("", "Doe", validEmail, "ValidPass12!", false, true);
        assertThat(pages.register.getFirstNameErrorLocator())
                .hasText(AlertMessage.FIRSTNAME_ERROR.getText());

        // Missing Last Name only
        pages.register.registerUser("Jane", "", validEmail, "ValidPass12!", false, true);
        assertThat(pages.register.getLastNameErrorLocator())
                .hasText(AlertMessage.LASTNAME_ERROR.getText());

        // Missing Password only
        pages.register.registerUser("Jane", "Doe", validEmail, "", false, true);
        assertThat(pages.register.getPasswordErrorLocator())
                .hasText(AlertMessage.PASSWORD_ERROR.getText());
    }

    @Test(groups = { "regression", "functional", "boundary", "negative" })
    public void verifyRegistrationBoundaryLengths() {
        pages.common.clickRegister();
        String longName33 = RandomDataCreator.getString(33);
        String longPass45 = RandomDataCreator.getPassword(43);

        pages.register.registerUser(
                longName33,
                longName33,
                RandomDataCreator.getUniqueEmail("bnd"),
                longPass45,
                false,
                true);

        assertThat(pages.register.getFirstNameErrorLocator())
                .hasText(AlertMessage.FIRSTNAME_ERROR.getText());
        assertThat(pages.register.getLastNameErrorLocator())
                .hasText(AlertMessage.LASTNAME_ERROR.getText());
        assertThat(pages.register.getPasswordErrorLocator())
                .hasText(AlertMessage.PASSWORD_ERROR.getText());
    }

    @Test(groups = { "regression", "functional", "negative", "boundary" })
    public void verifyWhitespaceInRegistrationFields() {
        pages.common.clickRegister();
        pages.register.registerUser(
                "   ",
                "   ",
                RandomDataCreator.getUniqueEmail("ws"),
                "ValidPass12!",
                false,
                true);

        assertThat(pages.register.getFirstNameErrorLocator())
                .hasText(AlertMessage.FIRSTNAME_ERROR.getText());
        assertThat(pages.register.getLastNameErrorLocator())
                .hasText(AlertMessage.LASTNAME_ERROR.getText());
    }
}
