/**
 * Runnable examples for reference copying, mutation, reassignment,
 * returned objects, and garbage-collection eligibility.
 *
 * Run:
 *   javac ReferenceAndGcDemo.java
 *   java ReferenceAndGcDemo
 *
 * GC eligibility does not mean that collection happens immediately.
 */
public class ReferenceAndGcDemo {

    static class Product {
        int price = 500;
    }

    static void mutate(Product parameter) {
        parameter.price = 1000;
    }

    static void reassignLocalParameter(Product parameter) {
        parameter = new Product();
        parameter.price = 2000;
    }

    static Product createProduct() {
        Product p = new Product();
        p.price = 1500;
        return p;
    }

    static void createWithoutReturning() {
        Product local = new Product();
        local.price = 2500;
        // If no other reference is saved, the object may become
        // unreachable after this method returns.
    }

    public static void main(String[] args) {
        Product product = new Product();

        mutate(product);
        System.out.println("After mutation: " + product.price); // 1000

        reassignLocalParameter(product);
        System.out.println("After local reassignment: " + product.price); // 1000

        Product returned = createProduct();
        System.out.println("Returned object: " + returned.price); // 1500

        Product first = new Product();
        Product second = first;
        first = null;
        System.out.println("Second still has a reference: " + (second != null));

        Product onlyReference = new Product();
        onlyReference = null;
        // If no other live reference reaches the object, it is eligible
        // for garbage collection. Collection timing is not guaranteed.

        createWithoutReturning();
    }
}
