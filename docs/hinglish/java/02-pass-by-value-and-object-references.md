# Java Pass-by-Value aur Object References

[English](../../en/java/02-pass-by-value-and-object-references.md) · [Hinglish](02-pass-by-value-and-object-references.md) · [Runnable example](../../../examples/java/ReferenceAndGcDemo.java)

## Sabse important rule

**Java hamesha pass-by-value use karta hai.** Jab object argument pass hota hai, toh copy hone wali value object reference ki value hoti hai.

Iska matlab:
- Method copied reference ke through object mutate kar sakta hai.
- Method parameter ko reassign karne se caller ka variable reassign nahi hota.

## Example: object mutation caller ko dikhega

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

`product` mein jo reference value hai, uski copy `item` parameter mein aati hai. Dono references same Product object ko point karte hain. Method usi object ka field change karta hai.

## Example: reassignment sirf local hota hai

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

Parameter `item` ko caller ke reference ki copy milti hai. Jab `item` ko new object assign karte hain, sirf local parameter change hota hai. Caller ka `product` abhi bhi original object ko point karta hai.

## Visual model

```text
Method call se pehle:

CALLER                    HEAP
product ----------------> Product A (price = 500)


Method ke andar:

CALLER                    METHOD PARAMETER       HEAP
product ------------------------------+---------> Product A
                                      |
item ---------------------------------+


item = new Product() ke baad:

CALLER                    METHOD PARAMETER       HEAP
product ----------------------------------------> Product A
item -------------------------------------------> Product B
```

## Interview-ready answer

"Java uses pass-by-value for all method arguments. When we pass an object, Java copies the reference value into the method parameter. Therefore, the caller and the parameter can refer to the same object, so mutations to that object are visible to the caller. However, reassigning the parameter only changes the local copy and does not reassign the caller's variable."

## Apni understanding test karo

1. Kya `item.price` change karne se caller ke object mein change dikhega? Kyun?
2. Kya `item = new Product()` caller ka reference change karega? Kyun nahi?
3. Kya ise pass-by-reference bolna sahi hai? Exact kaunsi value copy hui?
4. Agar caller `null` pass kare toh kya hoga?

