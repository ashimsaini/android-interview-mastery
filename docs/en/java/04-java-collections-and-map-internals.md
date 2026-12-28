# Java Collections: Lists, Sets, Maps, Ordering, and Concurrency

[English](04-java-collections-and-map-internals.md) · [Hinglish](../../hinglish/java/04-java-collections-and-map-internals.md) · [Repository home](../../../README.md)

## 1. Start with the requirement

Choose a collection based on the operations and guarantees the application needs:

- Keep ordered elements and allow duplicates: `List`.
- Keep unique elements: `Set`.
- Associate unique keys with values: `Map`.
- Preserve insertion/access order: `LinkedHashMap`.
- Keep keys sorted: `TreeMap`.

Do not choose a collection only because it is familiar. Consider lookup patterns, ordering, duplicate rules, mutation, and concurrency.

## 2. ArrayList and LinkedList

### ArrayList

An `ArrayList` is backed by a resizable array. Its backing array stores references to elements; the element objects are separate objects.

- `size` is the number of elements currently stored.
- `capacity` is the length of the backing array.
- `get(index)` and `set(index, value)`: O(1).
- Search by value: O(n).
- Append: amortized O(1); an append that grows the array is O(n).
- Insert/remove at an index: O(n), because later references may need to shift.
- Removing an element does not normally shrink capacity. `trimToSize()` can request a trim.

In common OpenJDK implementations, the backing array grows by roughly 1.5x. This is an implementation detail, not a general API guarantee.

### LinkedList

Java's `LinkedList` is a doubly linked list. Each node stores an item and references to the previous and next nodes.

- Add/remove at either end: O(1).
- Access by index and search: O(n), because traversal is needed.
- Insert/remove by index: O(n) overall because locating the node takes time; relinking the known node is O(1).
- It uses more per-element memory than ArrayList because each node stores link references.

For most ordinary list workloads, especially frequent indexed reads, ArrayList is usually the better default. LinkedList is useful when operations at the ends dominate.

## 3. HashSet, HashMap, LinkedHashMap, and TreeMap

| Type | Stores | Ordering | Typical get/contains/put |
|---|---|---|---|
| HashSet | Unique elements | No guaranteed order | Average O(1) |
| HashMap | Key-value mappings; keys unique | No guaranteed order | Average O(1) |
| LinkedHashMap | Key-value mappings; keys unique | Insertion order by default, or access order | Average O(1) |
| TreeMap | Key-value mappings; keys unique by comparison | Sorted key order | O(log n) |

These are typical complexities, not hard real-time guarantees.

### HashMap

A HashMap uses a hash derived from the key to find a bucket. It then checks candidate keys using identity or equality. The key contract is essential:

- If `a.equals(b)` is true, `a.hashCode()` and `b.hashCode()` must be equal.
- Equal hash codes do not imply equal objects.
- A hash code is not a unique ID or necessarily a memory address.
- If a key's equality-relevant state changes after insertion, lookup/removal can fail. Prefer immutable keys.

In Java 8+ OpenJDK, buckets can contain linked nodes and can be treeified under certain collision/capacity conditions. Details such as the default capacity, load factor, growth policy, and treeification thresholds are implementation/version details, not promises made by the Map interface.

A repeated `put(existingKey, newValue)` updates the existing mapping; it does not add another key or increase the map size.

### LinkedHashMap

LinkedHashMap adds a linked ordering structure to HashMap's hash-based lookup.

- `new LinkedHashMap<>()` uses insertion order.
- `new LinkedHashMap<>(16, 0.75f, true)` enables access-order mode.
- In access-order mode, a successful access such as `get(key)` moves the entry to the most-recently-accessed end.
- Updating an existing mapping with `put(key, value)` also counts as an access in access-order mode and moves the entry.
- It is useful for LRU-style caches. Override `removeEldestEntry()` to impose a maximum size.

### TreeMap

TreeMap keeps keys sorted using their natural ordering (`Comparable`) or a supplied `Comparator`. It is based on a balanced search tree.

- Basic `get`, `put`, and `remove`: O(log n).
- `firstKey()` and `lastKey()`: O(log n) worst case because the tree may need to be traversed.
- If comparison returns zero, TreeMap treats the keys as equivalent for map-key purposes. This can happen even when `equals()` returns false. Make the ordering consistent with equals where practical.
- With natural ordering, null keys are not supported. A custom comparator that explicitly handles null can support them.

## 4. Comparable and Comparator

- `Comparable<T>` defines a type's natural ordering inside the class through `compareTo()`.
- `Comparator<T>` defines an external ordering strategy through `compare()`. Multiple strategies can be created without changing the model class.
- A negative result means the first value sorts before the second; zero means equivalent for that ordering; positive means after.

Example: rating descending, then name ascending:

```java
Comparator<Restaurant> byRatingThenName =
    Comparator.comparingDouble((Restaurant r) -> r.rating)
              .reversed()
              .thenComparing(r -> r.name);
```

The position of `reversed()` matters. Reversing the combined comparator reverses every criterion already chained. To reverse only a secondary criterion, reverse that secondary comparator before passing it to `thenComparing()`.

## 5. Set uniqueness and comparison

HashSet uses hash/equality semantics. TreeSet uses its natural ordering or comparator.

For TreeSet, a comparison result of zero means the element is considered already present. For TreeMap, the same comparison result means the key is considered equivalent to an existing key and its value is updated.

A rejected Set insertion does not delete the rejected object from the heap. The object remains reachable while some reference still points to it; otherwise it becomes eligible for garbage collection.

## 6. Null handling

| Collection | Null key/element | Null values |
|---|---|---|
| HashMap | One null key | Allowed |
| LinkedHashMap | One null key | Allowed |
| TreeMap with natural ordering | Null key not supported | Allowed |
| HashSet | One null element | Not applicable |
| TreeSet with natural ordering | Null generally not supported | Not applicable |
| ConcurrentHashMap | Not allowed | Not allowed |

A TreeMap/TreeSet comparator can support null if it explicitly defines how null compares.

## 7. Iteration and structural modification

A structural modification changes the collection's structure, for example adding/removing a mapping or element. Replacing the value for an existing HashMap key is not structural.

- HashMap iterators are fail-fast on a best-effort basis. Unexpected structural modification outside the iterator can result in `ConcurrentModificationException`, even in a single thread.
- Use `Iterator.remove()` to remove the current element during iterator traversal.
- `entry.setValue()` and replacing the value for an existing key are non-structural operations in HashMap.
- A fail-fast iterator is not a thread-safety mechanism.

## 8. SynchronizedMap and ConcurrentHashMap

### Collections.synchronizedMap

`Collections.synchronizedMap(new HashMap<>())` returns a synchronized wrapper. Individual map operations synchronize on the wrapper's mutex.

Iteration must be manually synchronized on the returned map:

```java
Map<Integer, String> map =
    Collections.synchronizedMap(new HashMap<>());

synchronized (map) {
    for (Map.Entry<Integer, String> entry : map.entrySet()) {
        System.out.println(entry);
    }
}
```

Without the external synchronized block, iteration is not automatically protected as one compound operation.

### ConcurrentHashMap

ConcurrentHashMap supports concurrent access and updates. Its iterators are weakly consistent:

- They do not throw ConcurrentModificationException because of concurrent map updates.
- They may reflect some updates made during iteration, but are not guaranteed to reflect every update.
- Null keys and values are not allowed.
- Individual operations such as `putIfAbsent`, `compute`, and `merge` provide atomic per-key behavior.

Thread-safe individual calls do not make a multi-call read-modify-write sequence atomic:

```java
map.put(101, map.get(101) + 1); // Not atomic as a whole
map.merge(101, 1, Integer::sum); // Atomic per-key update
```

Two threads can both read 10 and both write 11 in the first example (a lost update). With the second, two successful increments produce 12, assuming no other updates.

Java 7 ConcurrentHashMap used a segment-based design. Java 8+ implementations moved away from Segments and use a different combination of CAS and synchronized coordination. Know the historical distinction, but focus on current concurrency concepts and API behavior.

## 9. Practical selection guide

| Requirement | Suitable choice |
|---|---|
| Fast average lookup by ID, no order requirement | HashMap |
| Unique elements, no order requirement | HashSet |
| Preserve insertion order | LinkedHashMap |
| Track recent access and evict eldest entry | Access-order LinkedHashMap + `removeEldestEntry()` |
| Keep keys sorted | TreeMap |
| Sorted unique elements | TreeSet |
| Frequent indexed reads | ArrayList |
| Frequent add/remove at list ends | LinkedList |
| Concurrent key-value access | ConcurrentHashMap |
| Synchronized wrapper around an existing map | Collections.synchronizedMap |

## 10. Runnable example

Run the shared example:

```bash
javac examples/java/CollectionsMasteryDemo.java
java -cp examples/java CollectionsMasteryDemo
```

The example demonstrates duplicate-key updates, sorting with Comparator, access-order LinkedHashMap with a size limit, TreeMap ordering, TreeSet comparison-based uniqueness, list operations, and atomic ConcurrentHashMap updates.

## 11. Interview checkpoints

1. Why can two unequal objects have the same hash code?
2. Why must equal objects have equal hash codes?
3. Why can mutating a HashMap key make lookup fail?
4. What does `reversed()` reverse in a chained Comparator?
5. How do TreeMap and TreeSet treat a comparison result of zero?
6. Why does synchronizedMap iteration require external synchronization?
7. What is the difference between fail-fast and weakly consistent iterators?
8. Why is `get() + 1 + put()` not an atomic increment in ConcurrentHashMap?
9. When would ArrayList be preferable to LinkedList?

## 12. Key takeaways

- Choose a collection from its required semantics, not habit.
- HashMap keys are unique; putting an existing key replaces its value.
- LinkedHashMap provides insertion order or access order.
- TreeMap sorts keys using Comparable or Comparator, not hashCode.
- HashSet and TreeSet reject duplicates according to their respective equality/comparison rules.
- ArrayList offers fast indexed access; LinkedList offers efficient end operations.
- Fail-fast is best-effort detection, not thread safety.
- ConcurrentHashMap supports concurrent operations, but compound logic must use atomic methods such as `merge` or `compute`.
