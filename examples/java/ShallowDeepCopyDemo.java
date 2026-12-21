/**
 * Runnable example showing shallow versus deep copy.
 *
 * Run:
 *   javac ShallowDeepCopyDemo.java
 *   java ShallowDeepCopyDemo
 */
public class ShallowDeepCopyDemo {

    static class Address {
        String city;

        Address(String city) {
            this.city = city;
        }
    }

    static class User {
        String name;
        Address address;

        User(String name, Address address) {
            this.name = name;
            this.address = address;
        }
    }

    public static void main(String[] args) {
        User original = new User("Ashim", new Address("Delhi"));

        // Shallow copy: new User, shared Address reference.
        User shallow = new User(original.name, original.address);
        shallow.address.city = "Mumbai";

        System.out.println("Original after shallow copy mutation: "
                + original.address.city); // Mumbai

        // Deep copy for this model: create an independent Address too.
        User deep = new User(
                original.name,
                new Address(original.address.city)
        );
        deep.address.city = "Pune";

        System.out.println("Original after deep copy mutation: "
                + original.address.city); // Mumbai
        System.out.println("Deep copy city: "
                + deep.address.city); // Pune
    }
}
