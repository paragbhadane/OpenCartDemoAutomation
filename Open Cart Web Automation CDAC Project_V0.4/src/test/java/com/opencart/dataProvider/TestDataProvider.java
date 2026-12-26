package com.opencart.dataProvider;

import org.testng.annotations.DataProvider;

import com.fasterxml.jackson.databind.JsonNode;
import com.opencart.exceptions.TestDataException;
import com.opencart.utils.ExcelReader;
import com.opencart.utils.JsonReader;

/**
 * Centralized TestNG DataProviders reading OpenCart test data from Excel and JSON.
 */
public class TestDataProvider {

    private static final String EXCEL_FILE = "OpenCartTestData.xlsx";
    private static final String LOGIN_JSON = "loginData.json";

    @DataProvider(name = "validLoginData")
    public static Object[][] validLoginData() {
        JsonNode data = JsonReader.readJson(LOGIN_JSON);
        JsonNode validUser = data.get("validUser");
        if (validUser == null || validUser.get("email") == null || validUser.get("password") == null) {
            throw new TestDataException("Missing 'validUser' credentials in " + LOGIN_JSON);
        }
        return new Object[][] {
            { validUser.get("email").asText(), validUser.get("password").asText() }
        };
    }

    @DataProvider(name = "registerData")
    public static Object[][] registerData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "RegisterData");
    }

    @DataProvider(name = "invalidLoginData")
    public static Object[][] invalidLoginData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "InvalidLoginData");
    }

    @DataProvider(name = "forgotPasswordData")
    public static Object[][] forgotPasswordData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "ForgotPasswordData");
    }

    @DataProvider(name = "searchData")
    public static Object[][] searchData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "SearchData");
    }

    @DataProvider(name = "categoryData")
    public static Object[][] categoryData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "CategoryData");
    }

    @DataProvider(name = "productCartData")
    public static Object[][] productCartData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "ProductCartData");
    }

    @DataProvider(name = "cartCouponData")
    public static Object[][] cartCouponData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "CartCouponData");
    }

    @DataProvider(name = "wishlistData")
    public static Object[][] wishlistData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "WishlistData");
    }

    @DataProvider(name = "compareData")
    public static Object[][] compareData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "CompareData");
    }

    @DataProvider(name = "checkoutData")
    public static Object[][] checkoutData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "CheckoutData");
    }

    @DataProvider(name = "addressBookData")
    public static Object[][] addressBookData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "AddressBookData");
    }

    @DataProvider(name = "contactUsData")
    public static Object[][] contactUsData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "ContactUsData");
    }

    @DataProvider(name = "informationPagesData")
    public static Object[][] informationPagesData() {
        return ExcelReader.readSheetForDataProvider(EXCEL_FILE, "InformationPagesData");
    }
}
