package org.example.context.product;

import org.example.POJOs.product.Product;

import java.util.List;

public class ProductContext {
    private static final ThreadLocal<Product> currentProduct = new ThreadLocal<>();
    private static final ThreadLocal<List<Product>> currentProducts = new ThreadLocal<>();

    public static void setProduct(Product product) {
        currentProduct.set(product);
    }

    public static Product getProduct() {
        return currentProduct.get();
    }

    public static Product createProduct() {
        Product product = new Product();
        setProduct(product);
        return product;
    }

    public static void setProducts(List<Product> products) {
        currentProducts.set(products);
    }

    public static List<Product> getProducts() {
        return currentProducts.get();
    }

    public static void clear() {
        currentProduct.remove();
        currentProducts.remove();
    }
}