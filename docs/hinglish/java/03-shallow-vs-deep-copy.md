# Java Shallow Copy vs Deep Copy

[English](../../en/java/03-shallow-vs-deep-copy.md) · [Hinglish](03-shallow-vs-deep-copy.md) · [Runnable example](../../../examples/java/ShallowDeepCopyDemo.java)

## Problem samjho

Maan lo tumhare paas ek User object hai aur uske andar Address object bhi hai. Ab tum User ka copy banana chahte ho.

Question ye hai: Kya copied User original Address ko share karega, ya uska apna independent Address object bhi hoga?

Isi difference ko shallow copy aur deep copy kehte hain.

## Shallow copy

Shallow copy mein ek naya outer object create hota hai, lekin fields ki values directly copy hoti hain. Agar kisi field mein nested mutable object ka reference hai, toh reference value copy hoti hai. Isliye dono outer objects same nested object ko refer kar sakte hain.

```java
User original = new User("Ashim", new Address("Delhi"));
User shallow = new User(original.name, original.address);

shallow.address.city = "Mumbai";
System.out.println(original.address.city); // Mumbai
```

Visual model:

```text
original User -----------+
                         |
                         v
                    Address A
                    city = Mumbai
                         ^
                         |
shallow User ------------+
```

Yahan do User objects hain, lekin ek hi shared Address object hai.

## Deep copy

Deep copy mein outer object ke saath un nested mutable objects ki bhi independent copies create hoti hain jinki independent ownership required hai.

```java
User original = new User("Ashim", new Address("Delhi"));
User deep = new User(
    original.name,
    new Address(original.address.city)
);

deep.address.city = "Mumbai";

System.out.println(original.address.city); // Delhi
System.out.println(deep.address.city);     // Mumbai
```

Visual model:

```text
original User ----------> Address A (city = Delhi)

deep User --------------> Address B (city = Mumbai)
```

Ab dono User objects ke Address objects independent hain.

## Comparison

| Shallow copy | Deep copy |
|---|---|
| Naya outer object create hota hai | Naya outer object create hota hai |
| Nested reference values copy hoti hain | Required nested mutable objects ki copies banti hain |
| Nested object shared ho sakta hai | Copied nested objects independent hote hain |
| Usually simple aur cheap | Usually zyada work aur careful design |

## Important nuance

Deep copy hamesha best choice nahi hota. Kuch nested values immutable hoti hain aur safely share ki ja sakti hain. Kuch objects external resources represent karte hain jinhe duplicate karna possible ya correct nahi hota. Isliye domain ke hisaab se define karo ki independent copy ka actual meaning kya hai.

Shallow/deep copy ka inheritance ya composition se direct relation nahi hai. Ye copying behavior aur object ownership ko describe karte hain.

## Android mein iska use

UI state ya domain models ko copy karna accidental shared mutation se bachata hai. Example ke liye cart item ya nested user profile update karte waqt decide karna important hai ki kaunsa state shared hoga aur kaunsa independent.

Kotlin data class ka `copy()` shallow copy banata hai. Nested references recursively duplicate nahi hote.

## Interview-ready answer

"A shallow copy creates a new outer object but copies its field values directly. If a field contains a reference to a mutable nested object, both copies may share that nested object. A deep copy creates independent copies of the nested objects that need independent ownership. The choice depends on mutability, ownership, and the semantics of the model."

## Apni understanding test karo

1. Shallow copy ke baad kitne User objects aur kitne Address objects hain?
2. `shallow.address.city` change karne se `original.address.city` bhi kyun change hota hai?
3. Kya Kotlin data class ka `copy()` deep copy karta hai?
4. Android app ka koi scenario batao jahan nested object share hone se unintended state change ho sakta hai?

