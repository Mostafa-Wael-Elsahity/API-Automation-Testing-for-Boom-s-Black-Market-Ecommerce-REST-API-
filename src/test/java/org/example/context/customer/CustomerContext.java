package org.example.context.customer;

import org.example.POJOs.customer.Customer;

public class CustomerContext {
    private static final ThreadLocal<Customer> currentCustomer = new ThreadLocal<>();

    public static void setCustomer(Customer customer) {
        currentCustomer.set(customer);
    }

    public static Customer getCustomer() {
        return currentCustomer.get();
    }

    public static Customer createCustomer() {
        Customer customer = new Customer();
        setCustomer(customer);
        return customer;
    }

    public static void clear() {
        currentCustomer.remove();
    }
}