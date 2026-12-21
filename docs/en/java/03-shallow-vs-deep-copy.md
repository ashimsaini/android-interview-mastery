# Shallow Copy vs Deep Copy in Java

[English](03-shallow-vs-deep-copy.md) · [Hinglish](../../hinglish/java/03-shallow-vs-deep-copy.md) · [Runnable example](../../../examples/java/ShallowDeepCopyDemo.java)

## The problem

Suppose a User object contains an Address object. You want to create a copy of the User.

Should the copied User share the original Address, or should it have an independent Address object too?

The answer depends on whether you need a shallow copy or a deep copy.

## Example model

```java
class Address {
    String city;

    Address(String city) {
        this.city = city;
    }
}

class User {
    String name;
    Address address;

    User(String name, Address address) {
        this.name = name;
        this.address = address;
    }
}
```

## Shallow copy

A shallow copy creates a new outer object but copies the values of its fields as they are. If a field contains a reference to another mutable object, the reference value is copied, so both outer objects can refer to the same nested object.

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

There are two User objects but only one shared Address object.

## Deep copy

A deep copy also creates independent copies of the nested mutable objects that need independent ownership.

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

## Comparison

| Shallow copy | Deep copy |
|---|---|
| Creates a new outer object | Creates a new outer object |
| Nested references are copied as values | Nested mutable objects are copied as needed |
| Nested objects may be shared | Copied nested objects are independent |
| Usually cheaper and simpler | Usually requires more work and careful rules |

## Important nuance

A deep copy is not automatically the right choice. Some nested values are immutable and can safely be shared. Other objects may represent resources that cannot or should not be duplicated. Define what "independent copy" means for the particular domain model.

Shallow/deep copy is not the same as inheritance or composition. These terms describe copying behavior and object ownership, not class relationships.

## Android relevance

Copying UI state or domain models can help avoid accidental shared mutation. For example, when updating a cart item or nested user profile, an intentional copy strategy helps control which parts of state are shared and which are independent.

Kotlin data-class `copy()` is shallow: nested references are copied, not recursively duplicated.

## Interview-ready answer

"A shallow copy creates a new outer object but copies its field values directly. If a field contains a reference to a mutable nested object, both copies may share that nested object. A deep copy creates independent copies of the nested objects that need independent ownership. The choice depends on mutability, ownership, and the semantics of the model."

## Check your understanding

1. In the example, how many User objects and Address objects exist after the shallow copy?
2. Why does changing `shallow.address.city` also affect `original.address.city`?
3. Does Kotlin data-class `copy()` perform a deep copy?
4. Give an Android scenario where sharing a nested object could cause an unintended state change.

