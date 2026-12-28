# Java Collections: Lists, Sets, Maps, Ordering aur Concurrency

[English](../../en/java/04-java-collections-and-map-internals.md) · [Hinglish](04-java-collections-and-map-internals.md) · [Repository home](../../../README.md)

## 1. Requirement ke basis par collection choose karo

Collection choose karte waqt ye dekho ki application ko kya chahiye:

- Ordered elements aur duplicates allowed: `List`.
- Unique elements: `Set`.
- Unique keys ke saath values associate karni hain: `Map`.
- Insertion/access order maintain karna hai: `LinkedHashMap`.
- Keys sorted chahiye: `TreeMap`.

Sirf familiar hone ki wajah se collection mat choose karo. Lookup, ordering, duplicates, mutation aur concurrency requirements dekho.

## 2. ArrayList aur LinkedList

### ArrayList

`ArrayList` internally resizable array use karta hai. Backing array mein elements ke references store hote hain; actual element objects alag objects hote hain.

- `size` = currently stored elements ki count.
- `capacity` = backing array ki length.
- `get(index)` aur `set(index, value)`: O(1).
- Value search: O(n).
- End par append: amortized O(1); agar array grow karna pade toh woh insertion O(n) ho sakta hai.
- Index par insert/remove: O(n), kyunki baaki references shift ho sakte hain.
- Remove karne se normally capacity shrink nahi hoti. `trimToSize()` trim request kar sakta hai.

Common OpenJDK implementations mein backing array roughly 1.5x grow hota hai. Ye implementation detail hai, API guarantee nahi.

### LinkedList

Java ki `LinkedList` doubly linked list hai. Har node item aur previous/next node ke references rakhta hai.

- Start/end par add/remove: O(1).
- Index se access aur search: O(n), kyunki traversal karna padta hai.
- Index-based insert/remove overall O(n), kyunki pehle node locate karna padta hai. Node milne ke baad links change karna O(1) hai.
- Har node mein extra link references hote hain, isliye per-element memory ArrayList se zyada hoti hai.

Normal list use cases, especially indexed reads ke liye, ArrayList usually better default hai. LinkedList tab useful ho sakti hai jab ends par operations dominant hon.

## 3. HashSet, HashMap, LinkedHashMap aur TreeMap

| Type | Kya store karta hai | Ordering | Typical get/contains/put |
|---|---|---|---|
| HashSet | Unique elements | Guaranteed order nahi | Average O(1) |
| HashMap | Key-value mappings; keys unique | Guaranteed order nahi | Average O(1) |
| LinkedHashMap | Key-value mappings; keys unique | Default insertion order ya access order | Average O(1) |
| TreeMap | Key-value mappings; comparison ke basis par unique keys | Sorted key order | O(log n) |

Ye typical complexities hain, hard guarantees nahi.

### HashMap

HashMap key se hash derive karke bucket find karta hai. Uske baad candidate keys ko identity ya equality se check karta hai.

- Agar `a.equals(b)` true hai, toh `a.hashCode()` aur `b.hashCode()` same hone chahiye.
- Same hash code ka matlab ye nahi ki objects equal hain.
- Hash code unique ID nahi hai aur zaroori nahi ki memory address ho.
- Insertion ke baad key ki equality-relevant state mutate karoge toh lookup/remove fail ho sakta hai. Isliye immutable keys prefer karo.

Java 8+ OpenJDK mein bucket linked nodes rakh sakta hai aur kuch collision/capacity conditions mein treeify ho sakta hai. Default capacity, load factor, growth aur treeification thresholds implementation/version details hain; Map interface ki guarantee nahi.

Existing key par `put(existingKey, newValue)` existing mapping ki value update karta hai. New key add nahi hoti aur size increase nahi hota.

### LinkedHashMap

LinkedHashMap, HashMap ke hash-based lookup ke saath linked ordering structure maintain karta hai.

- `new LinkedHashMap<>()` insertion order maintain karta hai.
- `new LinkedHashMap<>(16, 0.75f, true)` access-order mode enable karta hai.
- Access-order mode mein successful access, jaise `get(key)`, entry ko most-recently-accessed end par move karta hai.
- Existing mapping par `put(key, value)` bhi access count hota hai aur entry ko end par move karta hai.
- LRU-style cache ke liye useful hai. Maximum size enforce karne ke liye `removeEldestEntry()` override kar sakte hain.

### TreeMap

TreeMap keys ko natural ordering (`Comparable`) ya supplied `Comparator` se sort karta hai. Internally balanced search tree use hota hai.

- Basic `get`, `put`, `remove`: O(log n).
- `firstKey()` aur `lastKey()`: worst-case O(log n), kyunki tree traverse karna pad sakta hai.
- Comparison result zero ho toh TreeMap dono keys ko map-key purpose ke liye equivalent treat karta hai. Ye tab bhi ho sakta hai jab `equals()` false ho. Jahan practical ho, ordering ko equals ke consistent rakho.
- Natural ordering mein null key supported nahi. Custom comparator null ko explicitly handle kare toh support kar sakta hai.

## 4. Comparable aur Comparator

- `Comparable<T>` class ke andar `compareTo()` se natural ordering define karta hai.
- `Comparator<T>` external sorting strategy define karta hai. Model class change kiye bina multiple strategies bana sakte hain.
- Negative result: first value pehle sort hogi; zero: is ordering ke liye equivalent; positive: baad mein.

Example: rating descending, phir name ascending:

```java
Comparator<Restaurant> byRatingThenName =
    Comparator.comparingDouble((Restaurant r) -> r.rating)
              .reversed()
              .thenComparing(r -> r.name);
```

`reversed()` ki position important hai. Agar chained combined comparator ke end mein reverse lagaya, toh pehle se chained saare criteria reverse ho jayenge. Sirf secondary criterion reverse karna ho toh us secondary comparator ko `thenComparing()` mein pass karne se pehle reverse karo.

## 5. Set uniqueness aur comparison

HashSet hash/equality rules use karta hai. TreeSet natural ordering ya Comparator use karta hai.

TreeSet mein comparison result zero ka matlab element already present maana jayega. TreeMap mein same result ka matlab key existing key ke equivalent hai, isliye existing mapping ki value update hoti hai.

Set mein rejected insertion ka matlab ye nahi ki rejected object heap se delete ho gaya. Jab tak koi reference us object ko point karta hai, woh reachable rahega; warna GC-eligible ho jayega.

## 6. Null handling

| Collection | Null key/element | Null values |
|---|---|---|
| HashMap | Ek null key | Allowed |
| LinkedHashMap | Ek null key | Allowed |
| Natural-order TreeMap | Null key supported nahi | Allowed |
| HashSet | Ek null element | Applicable nahi |
| Natural-order TreeSet | Null generally supported nahi | Applicable nahi |
| ConcurrentHashMap | Allowed nahi | Allowed nahi |

TreeMap/TreeSet ka custom comparator null ko explicitly handle kare toh null support possible hai.

## 7. Iteration aur structural modification

Structural modification ka matlab collection ka structure change hona, jaise mapping/element add ya remove karna. Existing HashMap key ki value replace karna structural modification nahi hai.

- HashMap iterators best-effort fail-fast hote hain. Iterator ke bahar unexpected structural modification se `ConcurrentModificationException` aa sakta hai, even same thread mein.
- Iterator traversal ke dauran current element remove karne ke liye `Iterator.remove()` use karo.
- HashMap mein `entry.setValue()` aur existing key ki value replace karna non-structural operation hai.
- Fail-fast iterator thread-safety mechanism nahi hai.

## 8. SynchronizedMap aur ConcurrentHashMap

### Collections.synchronizedMap

`Collections.synchronizedMap(new HashMap<>())` synchronized wrapper return karta hai. Individual map operations wrapper ke mutex par synchronize hote hain.

Iteration ke time returned map par manually synchronization karni hoti hai:

```java
Map<Integer, String> map =
    Collections.synchronizedMap(new HashMap<>());

synchronized (map) {
    for (Map.Entry<Integer, String> entry : map.entrySet()) {
        System.out.println(entry);
    }
}
```

External synchronized block ke bina iteration ek continuous synchronized operation ke roop mein automatically protected nahi hoti.

### ConcurrentHashMap

ConcurrentHashMap concurrent access aur updates support karta hai. Iske iterators weakly consistent hote hain:

- Concurrent map updates ki wajah se ConcurrentModificationException nahi throw karte.
- Iteration ke dauran kuch updates reflect ho sakte hain, lekin har update reflect hone ki guarantee nahi.
- Null keys aur values allowed nahi.
- `putIfAbsent`, `compute` aur `merge` jaise individual operations per-key atomic behavior provide karte hain.

Individual calls thread-safe hone ka matlab ye nahi ki multiple calls ka read-modify-write sequence atomic ho gaya:

```java
map.put(101, map.get(101) + 1); // Whole sequence atomic nahi
map.merge(101, 1, Integer::sum); // Per-key atomic update
```

Pehle example mein dono threads 10 read karke 11 write kar sakte hain (lost update). Doosre example mein do successful increments se 12 milega, assuming koi aur update nahi hai.

Java 7 ConcurrentHashMap segment-based design use karta tha. Java 8+ implementations mein Segments remove ho gaye aur CAS plus synchronized coordination ka different combination use hota hai. Historical difference ka overview rakho, lekin current concurrency concepts aur API behavior par zyada focus karo.

## 9. Practical selection guide

| Requirement | Suitable choice |
|---|---|
| ID se fast average lookup, ordering nahi chahiye | HashMap |
| Unique elements, order nahi chahiye | HashSet |
| Insertion order preserve karna | LinkedHashMap |
| Recent access track karke eldest entry evict karna | Access-order LinkedHashMap + `removeEldestEntry()` |
| Sorted keys | TreeMap |
| Sorted unique elements | TreeSet |
| Frequent indexed reads | ArrayList |
| List ke ends par frequent add/remove | LinkedList |
| Concurrent key-value access | ConcurrentHashMap |
| Existing map ka synchronized wrapper | Collections.synchronizedMap |

## 10. Runnable example

Shared example run karo:

```bash
javac examples/java/CollectionsMasteryDemo.java
java -cp examples/java CollectionsMasteryDemo
```

Example duplicate-key update, Comparator sorting, size-limited access-order LinkedHashMap, TreeMap ordering, TreeSet comparison-based uniqueness, list operations aur atomic ConcurrentHashMap updates demonstrate karta hai.

## 11. Interview checkpoints

1. Do unequal objects ka hash code same kyun ho sakta hai?
2. Equal objects ke hash codes same kyun hone chahiye?
3. HashMap key mutate karne se lookup fail kyun ho sakta hai?
4. Chained Comparator mein `reversed()` kya reverse karta hai?
5. TreeMap aur TreeSet comparison result zero ko kaise treat karte hain?
6. synchronizedMap iteration mein external synchronization kyun chahiye?
7. Fail-fast aur weakly consistent iterator mein kya difference hai?
8. ConcurrentHashMap mein `get() + 1 + put()` atomic increment kyun nahi hai?
9. ArrayList kab LinkedList se better choice hai?

## 12. Key takeaways

- Collection ko requirement ke basis par choose karo, habit se nahi.
- HashMap keys unique hoti hain; existing key par put karne se value replace hoti hai.
- LinkedHashMap insertion order ya access order provide karta hai.
- TreeMap Comparable/Comparator se keys sort karta hai, hashCode se nahi.
- HashSet aur TreeSet apne equality/comparison rules ke basis par duplicates reject karte hain.
- ArrayList indexed access ke liye fast hai; LinkedList ends par operations ke liye useful hai.
- Fail-fast best-effort detection hai, thread safety nahi.
- ConcurrentHashMap concurrent operations support karta hai, lekin compound logic ke liye `merge` ya `compute` jaise atomic methods use karo.
