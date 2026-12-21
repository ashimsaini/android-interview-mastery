# Java Memory, References, Object Lifecycle aur Garbage Collection

[English](../../en/java/01-memory-references-and-gc.md) · [Hinglish](01-memory-references-and-gc.md) · [Runnable examples](../../../examples/java/)

## Is lesson ke baad tumhe kya samajh aana chahiye?

- Reference variable aur actual object mein difference.
- Method ka stack frame kya hota hai aur kab remove hota hai.
- Object create karne wala method finish hone ke baad bhi object kaise exist kar sakta hai.
- Object mutate karna aur reference reassign karna alag kyun hai.
- Java objects pass karte waqt bhi pass-by-value kyun hota hai.
- Object kab Garbage Collection (GC) ke liye eligible hota hai.

## 1. Stack aur Heap

Java memory ko samajhne ke liye ek useful conceptual model hai: har thread ka apna Stack hota hai aur Heap objects ke liye shared area hota hai.

### Stack

Har Java thread ka apna JVM Stack hota hai. Jab method call hota hai, us invocation ke liye ek stack frame create hota hai. Conceptually, frame mein local variables aur method execution ke liye required state hoti hai.

Method return hota hai toh uska invocation frame pop ho jata hai.

### Heap

Objects aur arrays ko samajhne ke liye hum unhe Heap mein allocated model karte hain. Heap threads ke beech shared hota hai. Object us method ke finish hone ke baad bhi reachable reh sakta hai jisne use create kiya tha.

Local reference variable object nahi hota. Woh object ko refer karne wali reference value rakhta hai.

| Stack frame (conceptual) | Heap (conceptual) |
|---|---|
| Method invocation state | Objects aur arrays |
| Local primitive values | Object ke instance fields |
| Local reference values | Objects method se zyada time tak reh sakte hain |

> Runtime note: Ye diagrams understanding ke liye simplified model hain. JVM/JIT optimizations physical memory representation ko change ya allocation eliminate kar sakti hain, lekin observable Java behavior same rehna chahiye.

## 2. Method frame kab remove hota hai?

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

Jab `calculateTotal()` call hota hai, uska method invocation frame create hota hai. Method return hone par frame pop ho jata hai aur execution wapas `main()` mein continue hota hai. Jab `main()` return karta hai, uska frame bhi pop ho jata hai.

**Common misconception:** `main()` ka stack frame permanent nahi hota. Ye bhi ek normal method invocation hi hai.

## 3. Method se object return karna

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

Jab `createProduct()` execute ho raha hai, tab uska local reference `p`, Product object ko refer kar raha hai. Method `return p` karta hai, yani reference value caller ko milti hai. Caller us reference ko `product` variable mein assign karta hai.

Method return hone ke baad:

- `createProduct()` ka stack frame pop ho jata hai.
- Us invocation ka local variable `p` ab available nahi hota.
- Product object abhi bhi reachable hai kyunki `main()` ka `product` reference use point kar raha hai.

Object sirf isliye disappear nahi hota kyunki uska creating method return ho gaya.

### Conceptual diagram

```text
JAB createProduct() EXECUTE HO RAHA HAI

STACK                                  HEAP
+--------------------------+          +----------------------+
| main()                   |          | Product object A     |
| product (not assigned)   |          | price = 1000         |
+--------------------------+          +----------------------+
| createProduct()          |                    ^
| p -----------------------+--------------------+
+--------------------------+


createProduct() RETURN HONE KE BAAD

STACK                                  HEAP
+--------------------------+          +----------------------+
| main()                   |          | Product object A     |
| product ----------------+----------> | price = 1000         |
+--------------------------+          +----------------------+
```

## 4. Java pass-by-value kyun hai?

Java hamesha arguments ko pass-by-value karta hai. Jab object method mein pass hota hai, tab copy hone wali value object reference ki value hoti hai.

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

Caller ke reference ki value copy hokar method parameter mein aati hai. Dono references same object ko point karte hain. Isliye parameter se object mutate karoge toh caller ko bhi change dikhega.

Lekin iska matlab pass-by-reference nahi hai. Reference value khud pass-by-value se copy hui hai.

## 5. Object mutation vs reference reassignment

```java
static void change(Product p1) {
    Product p2 = p1;
    p2.price = 1000;

    p1 = new Product();
    p1.price = 2000;
}
```

- `p2 = p1` reference value ki copy banata hai. Dono local references same original object ko point karte hain.
- `p2.price = 1000` shared object ko mutate karta hai.
- `p1 = new Product()` sirf local parameter `p1` ka reference change karta hai.
- Caller ka variable is assignment se reassign nahi hota.

Runnable example: [ReferenceAndGcDemo.java](../../../examples/java/ReferenceAndGcDemo.java).

## 6. Garbage Collection ke liye object kab eligible hota hai?

Jab object kisi live reference ke through reachable nahi rehta, tab object GC ke liye eligible ho sakta hai.

### Case A: doosra reference abhi bhi object ko point kar raha hai

```java
Product product1 = new Product();
Product product2 = product1;

product1 = null;
```

Product object abhi bhi `product2` ke through reachable hai. Isliye sirf `product1 = null` karne se object GC eligible nahi hota.

```text
STACK                         HEAP
product1 = null
product2 -------------------> Product object A
```

### Case B: koi aur live reference nahi hai

```java
Product product = new Product();
product = null;
```

Agar object tak pahunchne wala koi aur live reference nahi hai, toh object GC eligible ho sakta hai.

Important differences:

- Variable scope mein ho sakta hai, lekin uski value `null` ho sakti hai.
- Object aur reference variable alag cheezein hain.
- GC eligibility ka matlab immediate collection nahi hai.
- Java guarantee nahi karta ki eligible object exactly kab collect hoga.
- Compiler/JIT local variable ko uske lexical scope ke end se pehle bhi no-longer-live determine kar sakta hai.

## 7. Void method object create kare aur return na kare

```java
static void createWithoutReturning() {
    Product p = new Product();
    p.price = 1000;
}
```

Method return hone par us invocation ka local reference `p` available nahi rahega. Agar object ka reference kahin aur store nahi kiya gaya, toh object unreachable ho jayega aur GC eligible ho sakta hai.

Lekin agar method reference ko kisi reachable static field ya collection mein save kar deta hai, toh object reachable reh sakta hai.

## 8. Interview-ready answer

**Question: What happens when a method returns an object?**

"When a method creates an object and returns it, the caller receives the reference value to that object. The local variable inside the method belongs to that method invocation and is no longer available after its stack frame is popped. However, the object can remain reachable through the caller's reference, so it is not eligible for garbage collection just because the method returned. An object becomes eligible for collection when it is no longer reachable from live references."

## 9. Common mistakes

| Incorrect statement | Correct understanding |
|---|---|
| Object local reference variable ke andar stored hota hai. | Reference value aur object alag hote hain. |
| Method return hote hi object delete ho jata hai. | Frame return hota hai; object reachable reh sakta hai. |
| Java objects ko pass-by-reference karta hai. | Java reference value ki copy pass karta hai: pass-by-value. |
| Ek reference null karne se object eligible ho jata hai. | Doosre live references object tak pahunch sakte hain. |
| GC eligibility ke turant baad GC run hota hai. | Collection timing guaranteed nahi hai. |
| `main()` ka frame permanent hota hai. | `main()` return hone par uska frame bhi pop hota hai. |

## 10. Practice questions

Solutions dekhne se pehle khud reason karo:

1. Method ek naya object return karta hai. Method return hone ke baad kaunsa reference object ko reachable rakh sakta hai?
2. Do variables same object ko point karte hain. Ek ko null karne par object ka kya hoga?
3. `p.price = 2000` aur `p = new Product()` mein kya difference hai?
4. Kya void method mein create hua object method return hone ke baad bhi reachable reh sakta hai? Example do.
5. Kya GC eligibility guarantee karti hai ki object immediately delete ho jayega?

