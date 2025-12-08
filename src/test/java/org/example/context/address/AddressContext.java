package org.example.context.address;

import org.example.POJOs.address.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressContext {
    private static final ThreadLocal<List<Address>> currentAddresses = new ThreadLocal<>();

    public static void setAddresses(List<Address> addresses) {
        currentAddresses.set(addresses);
    }

    public static List<Address> getAddresses() {
        if (currentAddresses.get() == null) {
            currentAddresses.set(new ArrayList<>());
        }
        return currentAddresses.get();
    }

    public static Address createAddress() {
        Address address = new Address();
        getAddresses().add(address);
        return address;
    }

    public static void clear() {
        currentAddresses.remove();
    }
}