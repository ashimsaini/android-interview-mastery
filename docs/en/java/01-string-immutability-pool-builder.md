# Java String: Immutability, String Pool, Equality, and Mutable Alternatives

[English](01-string-immutability-pool-builder.md) · [Hinglish](../../hinglish/java/01-string-immutability-pool-builder.md) · [Runnable examples](../../../examples/java/)

## Learning goals

By the end of this lesson, you should be able to explain:

- Why Java `String` is immutable and what that does — and does not — mean.
- How String literals are shared through the String Pool.
- The difference between reference identity (`==`) and content equality (`.equals()`).
- What `String.intern()` returns.
- Compile-time constant concatenation versus runtime concatenation.
- When to choose `String`, `StringBuilder`, or `StringBuffer`.

## 1. String is a class, not a primitive

```java
String restaurantName = "Pizza Palace";
```

`String` is a Java class. The variable `restaurantName` holds a reference to a String object; it does not contain the String object itself.

A simplified mental model:

```text
STACK (conceptual)             STRING OBJECT
restaurantName --------------> "Pizza Palace"
```

The String object may be a pooled literal or a separately created object, depending on how it was obtained.

## 2. What immutability means

A String object is immutable: once constructed, its character sequence cannot be changed through the String API.

```java
String status = "Placed";
status.concat(" - Confirmed");

System.out.println(status); // Placed
```

`concat()` returns a String representing the combined content. It does not modify the original object, and the result is ignored in this example.

To keep the result:

```java
status = status.concat(" - Confirmed");
System.out.println(status); // Placed - Confirmed
```

The reference variable is reassigned. The original String object remains unchanged.

### Reference reassignment is not object mutation

```text
BEFORE:
status --------------------> String A: "Placed"

AFTER status = "Confirmed":
status --------------------> String B: "Confirmed"

String A remains "Placed"; it was not edited.
```

### Why is String immutability useful?

1. **Safe sharing:** Multiple parts of an application or multiple threads can share the same String content without another thread mutating that object's characters.
2. **String Pool:** Equal literals can reuse a canonical pooled String object.
3. **Stable hash-based keys:** A String's content and hash code do not change after construction, so it is suitable as a HashMap key.
4. **Reliability at API boundaries:** Code can safely retain a String value without worrying that another caller will mutate its contents behind its back.

Important: String immutability does not mean a reference variable can never change. A variable can be reassigned to another String. Also, immutable Strings are safe to share for reading; it is not correct to say that threads can change a String's content safely.

## 3. String Pool

String literals are interned. The runtime maintains canonical String references so equal interned values can share one String object.

```java
String first = "Pizza Palace";
String second = "Pizza Palace";

System.out.println(first == second); // true
```

Conceptually:

```text
first  ---------+
                |
                v
             String Pool
             "Pizza Palace"
                ^
                |
second ---------+
```

There are two references but one shared String object in this example.

The String Pool is a canonicalization mechanism; do not imagine it as a separate region outside the Java heap. In modern HotSpot JVMs, interned String objects are stored on the Java heap.

## 4. `==` versus `.equals()`

For reference values:

- `==` checks whether both references identify the same object.
- `.equals()` checks logical equality according to the class implementation. String overrides `equals()` to compare content.

```java
String a = "Pizza";
String b = "Pizza";
String c = new String("Pizza");

System.out.println(a == b);       // true
System.out.println(a == c);       // false
System.out.println(a.equals(c));  // true
```

Conceptual object relationships:

```text
a -----------+
             +--------> pooled String A: "Pizza"
b -----------+

c -------------------> separate String B: "Pizza"
```

Prefer `.equals()` when comparing String content.

A null-safe constant-first comparison is also common:

```java
if ("ACTIVE".equals(apiStatus)) {
    // Handle active restaurant.
}
```

This avoids calling a method on a possibly-null `apiStatus`.

## 5. `String.intern()`

`intern()` returns the canonical pooled reference for a String's content.

- If the pool already contains an equal String, `intern()` returns that existing pooled reference.
- If no equal String is present, the current String is added to the pool and its reference is returned.

```java
String pooled = "ABC";
String separate = new String("ABC");

String canonical = separate.intern();

System.out.println(pooled == separate);  // false
System.out.println(pooled == canonical); // true
System.out.println(separate == canonical); // false
System.out.println(separate.equals(canonical)); // true
```

`intern()` checks String content equality, not memory addresses. It does not change the reference stored in `separate`; it returns a reference, which is assigned to `canonical`.

### A method call is not the same as `intern()`

```java
static String getValue() {
    return "ABC";
}

String a = "ABC";
String b = getValue();
System.out.println(a == b); // true
```

The method executes at runtime, but it returns the literal `"ABC"`, whose reference is pooled.

Now change the method:

```java
static String getValue() {
    return new String("ABC");
}

String a = "ABC";
String b = getValue();
System.out.println(a == b); // false
System.out.println(a.equals(b)); // true
```

The method now explicitly returns a separate String object.

A normal method call simply returns whatever reference its implementation produces. `intern()` specifically obtains the canonical pooled reference.

## 6. Compile-time constants versus runtime concatenation

A String-valued constant expression can be evaluated at compile time and is interned.

```java
String a = "Android";
String b = "And" + "roid";

System.out.println(a == b); // true
```

The compiler can fold the literal expression `"And" + "roid"` into `"Android"`.

### A final String can be a constant variable

```java
final String x = "And"; // constant variable
String a = "Android";
String b = x + "roid";

System.out.println(a == b); // true
```

But `final` alone does not make a variable a compile-time constant:

```java
static String getPart() {
    return "And";
}

final String y = getPart(); // final, but NOT a constant variable
String c = y + "roid";
System.out.println(a == c); // false
```

Why?
- `x` is initialized with a compile-time constant expression.
- `y` is initialized by a method invocation, which is not a constant expression.
- Therefore concatenation with `x` can be folded at compile time, but concatenation with `y` happens at runtime.

A subtle but important point: `getPart()` can return the pooled literal `"And"`. That does not make the variable `y` a compile-time constant. Compile-time constant status is about the initializer expression, not merely the eventual object identity.

### Runtime concatenation

```java
String first = "And";
String second = "roid";

String a = "Android";
String result = first + second;

System.out.println(a == result);      // false
System.out.println(a.equals(result)); // true
```

For ordinary runtime concatenation, expect a resulting String value rather than assuming the result is pooled. Compilers and JVMs may optimize concatenation internally; do not build program correctness around object allocation details.

## 7. StringBuilder: mutable text construction

`StringBuilder` is a mutable character sequence. Its `append()` method updates the builder's content.

```java
StringBuilder summary = new StringBuilder();
summary.append("Order Details:");
summary.append("\\nBurger - ₹150");
summary.append("\\nPizza - ₹300");
summary.append("\\nTotal - ₹450");

String result = summary.toString();
System.out.println(result);
```

Repeated concatenation in a loop can create many intermediate String results:

```java
String summary = "";
for (String item : items) {
    summary = summary + item;
}
```

For repeated construction, use a builder:

```java
StringBuilder summary = new StringBuilder();
for (String item : items) {
    summary.append(item);
}
String result = summary.toString();
```

### Builder identity and internal buffer

```java
StringBuilder sb = new StringBuilder("Order");
StringBuilder alias = sb;
String snapshot = sb.toString();

alias.append(" #123");

System.out.println(sb);       // Order #123
System.out.println(alias == sb); // true
System.out.println(snapshot); // Order
```

- `alias` and `sb` refer to the same mutable Builder object.
- `append()` changes the builder's content; it does not replace the Builder object.
- The builder may grow its internal buffer and allocate a larger array when capacity is insufficient. Its object identity remains the same.
- `toString()` gives an immutable String representation. Later builder modifications do not change that String's content.

Do not rely on the identity of the String returned by `toString()`; rely on its content.

For a large, known output, an estimated initial capacity can reduce buffer growth:

```java
StringBuilder summary = new StringBuilder(estimatedCharacters);
```

## 8. StringBuilder versus StringBuffer

| Property | String | StringBuilder | StringBuffer |
|---|---|---|---|
| Content mutable? | No | Yes | Yes |
| Methods synchronized? | Not needed for immutable content | No | Yes, relevant methods |
| Shared concurrent mutation | Content cannot be mutated | Requires external coordination | Individual synchronized methods |
| Typical use | Store and pass text | Repeated local text construction | Shared mutable buffer when synchronized methods are specifically useful |

### StringBuilder

- Mutable.
- Not synchronized.
- Usually preferred for local repeated concatenation.
- Not safe for unsynchronized concurrent mutation of the same instance.

### StringBuffer

- Mutable.
- Its relevant methods are synchronized.
- Can be used when multiple threads share and mutate the same buffer and method-level synchronization is appropriate.
- Synchronization can add overhead.
- Multiple method calls are not automatically one atomic transaction.

String is safe to share because its content is immutable. This does not mean a shared variable holding a String reference cannot be reassigned without coordination.

## 9. Interview-ready answers

### Why is String immutable in Java?

"String is immutable because its character content cannot be changed after construction. This allows String objects to be safely shared, supports String Pool reuse, and provides stable values for hash-based collections. A variable can still be reassigned to another String; immutability applies to the object content, not to the reference variable."

### String versus StringBuilder versus StringBuffer?

"String is immutable and is appropriate for normal text values. StringBuilder is mutable and is usually preferred for repeated text construction in a single-threaded context because its methods are not synchronized. StringBuffer is also mutable, but its relevant methods are synchronized, which can help when the same buffer is concurrently shared. I choose based on mutability and concurrency requirements."

### Why use StringBuilder for 500 order items?

"I would use StringBuilder because repeated String concatenation can create intermediate String results. A builder lets me append items to one mutable character sequence and convert it to a String at the end. If I can estimate the output size, I may set an initial capacity to reduce buffer growth."

## 10. Common misconceptions

| Misconception | Correct understanding |
|---|---|
| String is immutable because its Pool address cannot change. | The String object's content cannot be modified. |
| A final String is always a compile-time constant. | Its initializer must also be a compile-time constant expression. |
| Runtime method execution always creates a new String. | A method may return an existing pooled literal or a new object. |
| `intern()` compares memory addresses. | It finds an equal String value and returns the canonical pooled reference. |
| `append()` replaces the StringBuilder object. | It mutates the builder's content; its internal buffer may grow. |
| `toString()` means the builder and result share mutable content. | The resulting String content is immutable and independent of later builder changes. |
| StringBuffer makes a multi-call workflow atomic. | Synchronization is at method level unless the caller coordinates a larger operation. |
| Every use of `+` creates a new object. | Compile-time constants and runtime optimizations complicate that simplification. |

## 11. Practice questions

Try these without checking the earlier examples:

1. Why can two String literals with equal content satisfy `a == b`?
2. Why can a final String initialized through a method call fail to be a constant variable?
3. If a method returns the literal `"ABC"`, does that mean it created a new String object?
4. What exactly does `intern()` return, and does it change the caller's variable?
5. Why does `alias.append(...)` affect another reference to the same StringBuilder?
6. Why does a String returned by `toString()` not change when its builder is modified?
7. What concurrency guarantee does StringBuffer offer, and what does it not guarantee?
8. Why is StringBuilder a suitable choice for building a 500-item order summary?

## Runnable examples

- [String concepts and String Pool](../../../examples/java/StringConceptsDemo.java)
- [StringBuilder order summary](../../../examples/java/StringBuilderOrderSummaryDemo.java)
