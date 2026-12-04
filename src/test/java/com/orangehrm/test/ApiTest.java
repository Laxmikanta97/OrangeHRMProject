package com.orangehrm.test;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.orangehrm.utilities.ApiUtility;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.RetryAnalyzer;

import io.restassured.response.Response;

public class ApiTest {

	@Test              //(retryAnalyzer = RetryAnalyzer.class) -- test level listner
	public void VerifyGetUserAPI() {
		SoftAssert softAssert = new SoftAssert();
		// step1 : Define API Endpoint
		String endPoint = "https://jsonplaceholder.typicode.com/users/1";
		ExtentManager.logStep("API Endpoint: " + endPoint);

		// Step2 : Send GET Request
		ExtentManager.logStep("Sending GET request to the API");
		Response response = ApiUtility.sendGetRequest(endPoint);

		// Step3 : Validate status code
		ExtentManager.logStep("Validating API Response status code");
		boolean isStatusCodeValid = ApiUtility.validateStatusCode(response, 201);
		softAssert.assertTrue(isStatusCodeValid, "Status code is not as Expectd");

		if (isStatusCodeValid) {
			ExtentManager.logStepValidationForAPI("Status code validation Passed");
		} else {
			ExtentManager.logFailureAPI("Status code validation failed");
		}

		// Step4 : Validate username
		ExtentManager.logStep("Validating response body for username");
		String userName = ApiUtility.getJsonValue(response, "username");
		boolean isUserNameValid = "Bret".equals(userName);
		softAssert.assertTrue(isUserNameValid, "Username is not valid");

		if (isUserNameValid) {
			ExtentManager.logStepValidationForAPI("Username validation Passed");
		} else {
			ExtentManager.logFailureAPI("Username validation failed");
		}
		// Step5: validate email
		ExtentManager.logStep("Validating responsebody for email");
		String userEmail = ApiUtility.getJsonValue(response, "email");
		boolean isEmailvalid = "Sincere@april.biz".equals(userEmail);
		softAssert.assertTrue(isEmailvalid, "Email is not valid");
		if (isEmailvalid) {
			ExtentManager.logStepValidationForAPI("Email validation passed");
		} else {
			ExtentManager.logFailureAPI("Email Validation Failed!");
		}
		softAssert.assertAll();

	}
}
