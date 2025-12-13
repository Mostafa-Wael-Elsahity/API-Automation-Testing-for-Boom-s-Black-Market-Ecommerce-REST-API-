package org.example.listeners;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class CustomLogFilter implements Filter {

    private static final ThreadLocal<Boolean> logToConsole = ThreadLocal.withInitial(() -> false);

    public static void setLogToConsole(boolean log) {
        logToConsole.set(log);
    }

    @Override
    public Response filter(FilterableRequestSpecification requestSpec, FilterableResponseSpecification responseSpec, FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);
        if (logToConsole.get()) {
            System.out.println("Request: " + requestSpec.getMethod() + " " + requestSpec.getURI());
            System.out.println("Request Body: " + requestSpec.getBody());
            System.out.println("Response: " + response.getStatusLine());
            System.out.println("Response Body: " + response.getBody().asString());
        }
        return response;
    }
}
