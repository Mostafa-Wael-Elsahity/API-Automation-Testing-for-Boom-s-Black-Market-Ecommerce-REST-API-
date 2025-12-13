package org.example.listeners;

import io.qameta.allure.Attachment;
import io.restassured.RestAssured;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayOutputStream;

public class TestListener implements ITestListener {

    private final ByteArrayOutputStream request = new ByteArrayOutputStream();
    private final ByteArrayOutputStream response = new ByteArrayOutputStream();

    @Override
    public void onStart(ITestContext iTestContext) {
        RestAssured.filters(new CustomLogFilter());
    }

    @Override
    public void onTestSuccess(ITestResult iTestResult) {
        logRequest(request);
        logResponse(response);
    }

    @Override
    public void onTestFailure(ITestResult iTestResult) {
        logRequest(request);
        logResponse(response);
    }

    @Attachment(value = "Request", type = "text/plain")
    public byte[] logRequest(ByteArrayOutputStream stream) {
        return attach(stream);
    }

    @Attachment(value = "Response", type = "text/plain")
    public byte[] logResponse(ByteArrayOutputStream stream) {
        return attach(stream);
    }

    public byte[] attach(ByteArrayOutputStream log) {
        byte[] array = log.toByteArray();
        log.reset();
        return array;
    }

    @Override
    public void onTestStart(ITestResult iTestResult) {
        request.reset();
        response.reset();
    }

    @Override
    public void onTestSkipped(ITestResult iTestResult) {
        // Not implemented
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult iTestResult) {
        // Not implemented
    }

    @Override
    public void onFinish(ITestContext iTestContext) {
        // Not implemented
    }
}
