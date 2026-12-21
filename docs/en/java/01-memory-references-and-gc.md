# Java Memory, References, Object Lifecycle, and Garbage Collection

[English](01-memory-references-and-gc.md) · [Hinglish](../../hinglish/java/01-memory-references-and-gc.md) · [Runnable examples](../../../examples/java/)

## Learning goals

After this lesson, you should be able to explain:

- The difference between a reference variable and the object it refers to.
- What a method stack frame represents and when it is removed.
- Why an object can outlive the method that created it.
- The difference between mutating an object and reassigning a reference.
- Why Java is pass-by-value even when an object is passed to a method.
- When an object becomes eligible for garbage collection.

## 1. Stack and Heap

A useful conceptual model of Java runtime memory separates thread stacks from the heap.

### Stack

Each Java thread has its own JVM stack. Method invocations use stack frames. A frame holds the data needed for that invocation, including local variables and execution state.

When a method returns, its invocation frame is popped.

### Heap

Objects and arrays are conceptually allocated in the heap, which is shared by threads. An object can remain reachable after the method that created it has returned.

A local variable that contains an object reference is not the object itself.

| Stack frame (conceptual) | Heap (conceptual) |
|---|---|
| Method invocation state | Objects and arrays |
| Local primitive values | Object instance fields |
| Local reference values | Objects may outlive a method |

> Runtime note: These are teaching models. JVM implementations and JIT optimizations may change physical representation or eliminate allocations while preserving observable behavior.

## 2. Method frame lifetime

```java
static void calculateTotal() {
    int quantity = 2;
    int price = 150;
    int total = quantity * price;
}

public static void main(String[] args) {
    calculateTotal();
}
```

Calling `calculateTotal()` creates a new method invocation frame. When the method returns, that frame is popped and execution resumes in `main()`. When `main()` itself returns, its frame is also popped.

**Common misconception:** `main()` is not a permanent stack frame. It is a method invocation like other methods.

## 3. Returning an object

```java
class Product {
    int price = 500;
}

static Product createProduct() {
    Product p = new Product();
    p.price = 1000;
    return p;
}

public static void main(String[] args) {
    Product product = createProduct();
    System.out.println(product.price); // 1000
}
```

Conceptually, while `createProduct()` is running, its local reference `p` refers to a Product object. The method returns the reference value. The caller assigns that returned reference to `product`.

After the method returns:

- The `createProduct()` frame is popped.
- Its local variable `p` is no longer part of that invocation.
- The Product object remains reachable through `main()`'s `product` reference.

The object does not disappear merely because its creating method returned.

### Conceptual diagram

```text
WHILE createProduct() RUNS

STACK                                  HEAP
+--------------------------+          +----------------------+
| main()                   |          | Product object A     |
| product (not assigned)   |          | price = 1000         |
+--------------------------+          +----------------------+
| createProduct()          |                    ^
| p -----------------------+--------------------+
+--------------------------+


AFTER createProduct() RETURNS

STACK                                  HEAP
+--------------------------+          +----------------------+
| main()                   |          | Product object A     |
| product ----------------+----------> | price = 1000         |
+--------------------------+          +----------------------+
```

## 4. Java is pass-by-value

Java always passes arguments by value. When an object is passed, the value copied is the reference value.

```java
class Product {
    int price = 500;
}

static void update(Product parameter) {
    parameter.price = 1000;
}

public static void main(String[] args) {
    Product product = new Product();
    update(product);
    System.out.println(product.price); // 1000
}
```

The caller's reference value is copied into the parameter. Both references initially refer to the same object, so mutating the object through the parameter is visible through the caller's reference.

This is not pass-by-reference. The reference value itself was passed by value.

## 5. Mutation versus reassignment

```java
static void change(Product p1) {
    Product p2 = p1;
    p2.price = 1000;

    p1 = new Product();
    p1.price = 2000;
}
```

- `p2 = p1` copies the reference value. Both local references point to the same original object.
- `p2.price = 1000` mutates that shared object.
- `p1 = new Product()` changes only the local parameter's reference.
- The caller's variable is not reassigned by this statement.

## 6. Garbage-collection eligibility

An object is eligible for garbage collection when it is no longer reachable from GC roots through references considered live by the runtime.

### Case A: another reference still points to the object

```java
Product product1 = new Product();
Product product2 = product1;

product1 = null;
```

The Product object is still reachable through `product2`. Setting `product1` to null does not make the object eligible for collection.

```text
STACK                         HEAP
product1 = null
product2 -------------------> Product object A
```

### Case B: no other live reference exists

```java
Product product = new Product();
product = null;
```

If no other live reference reaches the object, it becomes eligible for garbage collection.

Important distinctions:

- A variable can contain `null` while the variable itself is still in scope.
- The object and the reference variable are different things.
- Eligibility is not the same as immediate collection.
- Java does not guarantee when the garbage collector will reclaim an eligible object.
- A compiler/JIT may determine that a local is no longer live before the end of its lexical scope.

## 7. A method that creates an object but returns nothing

```java
static void createWithoutReturning() {
    Product p = new Product();
    p.price = 1000;
}
```

When the method returns, its local reference `p` is no longer available from that invocation. If no other reference to the object was stored, the object becomes unreachable and eligible for collection.

However, if the method stores the reference somewhere else — for example, in a reachable static field or collection — the object may remain reachable.

## 8. Interview-ready answer

**Question: What happens when a method returns an object?**

"When a method creates an object and returns it, the caller receives the reference value to that object. The local variable inside the method belongs to that method invocation and is no longer available after its stack frame is popped. However, the object can remain reachable through the caller's reference, so it is not eligible for garbage collection just because the method returned. An object becomes eligible for collection when it is no longer reachable from live references."

## 9. Common mistakes

| Incorrect statement | Correct understanding |
|---|---|
| The object is stored inside the local reference variable. | The reference value and the object are distinct. |
| The object is deleted when the method returns. | The frame returns; the object may remain reachable. |
| Java passes objects by reference. | Java copies the reference value: pass-by-value. |
| Setting one reference to null makes the object eligible. | Other live references may still reach it. |
| GC runs as soon as an object becomes eligible. | Collection timing is not guaranteed. |
| `main()` has a permanent frame. | Its frame is popped when the invocation returns. |

## 10. Practice

Try these before checking the examples:

1. If a method returns a newly created object, which reference can keep it reachable after the method returns?
2. If two local variables refer to the same object and one is set to null, what happens to the object?
3. What is the difference between `p.price = 2000` and `p = new Product()`?
4. Can an object created in a void method remain reachable after the method returns? Give one example.
5. Does GC eligibility guarantee that an object is immediately deleted?

