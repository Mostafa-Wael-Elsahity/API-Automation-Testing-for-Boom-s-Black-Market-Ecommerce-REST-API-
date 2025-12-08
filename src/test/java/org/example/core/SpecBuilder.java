package org.example.core;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.http.Cookies;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static org.apache.http.HttpHeaders.AUTHORIZATION;

public class SpecBuilder {

    private static RequestSpecification getRequestSpec(Cookies cookies) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigLoader.getInstance().getBaseUrl())
                .addHeader(AUTHORIZATION, "swagger ui")
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured());

        if (cookies != null) {
            builder.addCookies(cookies);
        }
        builder.log(LogDetail.ALL);

        return builder.build();
    }

    public static RequestSpecification getRequestSpec() {
        return getRequestSpec(null);
    }

    public static RequestSpecification getRequestSpecWithCookie(Cookies cookie) {
        return getRequestSpec(cookie);
    }

    public static ResponseSpecification getResponseSpec() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }
}