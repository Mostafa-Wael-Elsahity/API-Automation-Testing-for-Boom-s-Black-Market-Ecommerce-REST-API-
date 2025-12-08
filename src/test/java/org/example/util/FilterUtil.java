package org.example.util;

import org.example.POJOs.product.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * A fluent builder and validator utility for API filter parameters.
 */
public class FilterUtil {

    private final Map<String, Object> filters;

    private FilterUtil() {
        this.filters = new HashMap<>();
    }

    public static FilterUtil create() {
        return new FilterUtil();
    }

    public FilterUtil withPage(int page) {
        if (page > 0) {
            filters.put("page", page);
        }
        return this;
    }

    public FilterUtil withLimit(int limit) {
        if (limit > 0) {
            filters.put("limit", limit);
        }
        return this;
    }

    public FilterUtil withCategory(String category) {
        if (category != null && !category.isEmpty()) {
            filters.put("category", category);
        }
        return this;
    }

    public FilterUtil withSupplier(String supplier) {
        if (supplier != null && !supplier.isEmpty()) {
            filters.put("supplier", supplier);
        }
        return this;
    }

    public FilterUtil withOrderBy(String orderBy, String order) {
        if (orderBy != null && !orderBy.isEmpty()) {
            filters.put("orderBy", orderBy);
            if (order != null && !order.isEmpty()) {
                filters.put("order", order);
            }
        }
        return this;
    }

    public FilterUtil withPriceRange(double minPrice, double maxPrice) {
        if (minPrice > 0) {
            filters.put("minPrice", minPrice);
        }
        if (maxPrice > 0) {
            filters.put("maxPrice", maxPrice);
        }
        return this;
    }

    public FilterUtil withHideOutOfStock(boolean hide) {
        if (hide) {
            filters.put("hideOutOfStock", true);
        }
        return this;
    }

    public Map<String, Object> build() {
        return this.filters;
    }

    /**
     * Validates a list of products against a map of applied filters.
     * Throws an AssertionError if any validation fails.
     *
     * @param products The list of products from the API response.
     * @param filters  The map of filters that were sent in the request.
     */
    public static void checkFilters(List<Product> products, Map<String, Object> filters) {
        // Assert Content and Stock
        for (Product product : products) {
            if (filters.containsKey("category")) {
                String category = (String) filters.get("category");
                assertThat("Product category (ID: " + product.getId() + ") should match the filter.", product.getCategoryName(), equalTo(category));
            }
            if (filters.containsKey("supplier")) {
                String supplier = (String) filters.get("supplier");
                assertThat("Product supplier (ID: " + product.getId() + ") should match the filter.", product.getSupplierName(), equalTo(supplier));
            }
            if (filters.containsKey("minPrice") || filters.containsKey("maxPrice")) {
                double minPrice = (double) filters.getOrDefault("minPrice", 0.0);
                double maxPrice = (double) filters.getOrDefault("maxPrice", Double.MAX_VALUE);
                assertThat("Product price (ID: " + product.getId() + ") should be within the specified range.", product.getPrice(), is(both(greaterThanOrEqualTo(minPrice)).and(lessThanOrEqualTo(maxPrice))));
            }
            if (filters.containsKey("hideOutOfStock")) {
                assertThat("Product stock (ID: " + product.getId() + ") should be greater than 0 when hiding out-of-stock items.", product.getStock(), greaterThan(0));
            }
        }

        // Assert Sorting
        if (filters.containsKey("orderBy") && products.size() > 1) {
            String orderBy = (String) filters.get("orderBy");
            String order = (String) filters.getOrDefault("order", "asc");

            if (orderBy.equalsIgnoreCase("price")) {
                List<Double> prices = products.stream().map(Product::getPrice).collect(Collectors.toList());
                if (order.equalsIgnoreCase("asc")) {
                    for (int i = 0; i < prices.size() - 1; i++) {
                        assertThat("Products should be in ascending order by price. Failed at index " + i, prices.get(i), lessThanOrEqualTo(prices.get(i + 1)));
                    }
                } else if (order.equalsIgnoreCase("desc")) {
                    for (int i = 0; i < prices.size() - 1; i++) {
                        assertThat("Products should be in descending order by price. Failed at index " + i, prices.get(i), greaterThanOrEqualTo(prices.get(i + 1)));
                    }
                }
            }
        }
    }
}