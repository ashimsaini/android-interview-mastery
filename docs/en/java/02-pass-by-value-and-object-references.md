# Java Pass-by-Value and Object References

[English](02-pass-by-value-and-object-references.md) · [Hinglish](../../hinglish/java/02-pass-by-value-and-object-references.md) · [Runnable example](../../../examples/java/ReferenceAndGcDemo.java)

## The central rule

**Java is always pass-by-value.** For an object argument, the value copied is the reference value.

This means:
- A method can mutate the object through its copied reference.
- Reassigning the method parameter does not reassign the caller's variable.

## Example: mutation is visible

```java
class Product {
    int price = 500;
}

static void changePrice(Product item) {
    item.price = 1000;
}

public static void main(String[] args) {
    Product product = new Product();
    changePrice(product);
    System.out.println(product.price); // 1000
}
```

The reference value held by `product` is copied into `item`. Both references point to the same Product object. The method changes that object's field.

## Example: reassignment is local

```java
static void replace(Product item) {
    item = new Product();
    item.price = 2000;
}

public static void main(String[] args) {
    Product product = new Product();
    product.price = 500;

    replace(product);

    System.out.println(product.price); // 500
}
```

The parameter `item` receives a copy of the caller's reference. Assigning a new object to `item` changes only the local parameter. The caller's `product` still points to the original object.

## Visual model

```text
Before the method call:

CALLER                    HEAP
product ----------------> Product A (price = 500)


Inside the method:

CALLER                    METHOD PARAMETER       HEAP
product ------------------------------+---------> Product A
                                      |
item ---------------------------------+


After item = new Product():

CALLER                    METHOD PARAMETER       HEAP
product ----------------------------------------> Product A
item -------------------------------------------> Product B
```

## Interview-ready answer

"Java uses pass-by-value for all method arguments. When we pass an object, Java copies the reference value into the method parameter. Therefore, the caller and the parameter can refer to the same object, so mutations to that object are visible to the caller. However, reassigning the parameter only changes the local copy and does not reassign the caller's variable."

## Check your understanding

1. Does changing `item.price` affect the caller's object? Why?
2. Does assigning `item = new Product()` change the caller's reference? Why not?
3. Is this pass-by-reference? Explain the exact value being copied.
4. What happens if the caller passes `null`?

