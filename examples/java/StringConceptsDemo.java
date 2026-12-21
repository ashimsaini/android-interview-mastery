/**
 * Runnable examples for String immutability, pooling, equality,
 * intern(), compile-time constants, and runtime concatenation.
 *
 * Run:
 *   javac StringConceptsDemo.java
 *   java StringConceptsDemo
 */
public class StringConceptsDemo {

    static String getLiteralPart() {
        return "And";
    }

    static String getNewPart() {
        return new String("And");
    }

    static String getNewAbc() {
        return new String("ABC");
    }

    public static void main(String[] args) {
        // Immutability and reference reassignment.
        String status = "Placed";
        status.concat(" - Confirmed"); // returned value is ignored
        System.out.println("Ignored concat: " + status);

        status = status.concat(" - Confirmed");
        System.out.println("Assigned concat: " + status);

        // Literal pooling and identity versus content equality.
        String literalA = "Pizza";
        String literalB = "Pizza";
        String separate = new String("Pizza");

        System.out.println("Same pooled literal: " + (literalA == literalB));
        System.out.println("Literal vs new object: " + (literalA == separate));
        System.out.println("Same content: " + literalA.equals(separate));

        // intern() returns the canonical pooled reference.
        String canonical = separate.intern();
        System.out.println("Separate vs canonical: " + (separate == canonical));
        System.out.println("Literal vs canonical: " + (literalA == canonical));

        // Compile-time constant variable versus a final variable
        // initialized by a method invocation.
        final String constantPart = "And";
        final String runtimePart = getLiteralPart();

        String full = "Android";
        String compileTimeConcat = constantPart + "roid";
        String runtimeConcat = runtimePart + "roid";

        System.out.println("Compile-time concat identity: "
                + (full == compileTimeConcat));
        System.out.println("Runtime concat identity: "
                + (full == runtimeConcat));

        // A runtime method can return the pooled literal or a new object.
        String fromLiteralMethod = getLiteralPart();
        String fromNewMethod = getNewPart();
        System.out.println("Literal returned by method: "
                + ("And" == fromLiteralMethod));
        System.out.println("New String returned by method: "
                + ("And" == fromNewMethod));

        // Two independently-created Strings intern to one canonical reference.
        String first = getNewAbc();
        String second = getNewAbc();
        String firstCanonical = first.intern();
        String secondCanonical = second.intern();

        System.out.println("Two new objects are identical: " + (first == second));
        System.out.println("Interned references are identical: "
                + (firstCanonical == secondCanonical));
        System.out.println("Same content after interning: "
                + first.equals(firstCanonical));
    }
}
