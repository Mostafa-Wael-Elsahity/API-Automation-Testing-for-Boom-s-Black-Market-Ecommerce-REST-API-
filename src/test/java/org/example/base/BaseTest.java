package org.example.base;

import org.testng.annotations.BeforeSuite;

import java.util.Map;

public class BaseTest {

    protected static Map<String, String> cookies;
    @BeforeSuite
    public void setup() {

    }
}