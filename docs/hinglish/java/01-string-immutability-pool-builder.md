# Java String: Immutability, String Pool, Equality aur Mutable Alternatives

[English](../../en/java/01-string-immutability-pool-builder.md) · [Hinglish](01-string-immutability-pool-builder.md) · [Runnable examples](../../../examples/java/)

## Is lesson ke baad tumhe kya samajh aana chahiye?

- Java `String` immutable kyun hai aur iska exact meaning kya hai.
- String literals String Pool ke through kaise share hote hain.
- `==` (reference identity) aur `.equals()` (content equality) mein difference.
- `String.intern()` kya return karta hai.
- Compile-time constant concatenation aur runtime concatenation ka difference.
- `String`, `StringBuilder` aur `StringBuffer` kab use karna chahiye.

## 1. String primitive nahi, class hai

```java
String restaurantName = "Pizza Palace";
```

`String` Java class hai. `restaurantName` variable ek reference hold karta hai. Woh actual String object ko apne andar store nahi karta.

Simplified model:

```text
STACK (conceptual)             STRING OBJECT
restaurantName --------------> "Pizza Palace"
```

String object pooled literal bhi ho sakta hai aur separately created object bhi. Ye depend karta hai ki String kaise obtain hua.

## 2. String immutable hone ka meaning

String object immutable hota hai. Ek baar String object construct ho gaya, uske character content ko String API se modify nahi kar sakte.

```java
String status = "Placed";
status.concat(" - Confirmed");

System.out.println(status); // Placed
```

`concat()` combined content represent karne wala String return karta hai. Woh original String ko modify nahi karta. Is example mein returned result ignore ho gaya.

Result store karna ho toh:

```java
status = status.concat(" - Confirmed");
System.out.println(status); // Placed - Confirmed
```

Yahan reference variable reassign hua. Original String object change nahi hua.

### Reference reassignment aur object mutation alag hain

```text
BEFORE:
status --------------------> String A: "Placed"

AFTER status = "Confirmed":
status --------------------> String B: "Confirmed"

String A ab bhi "Placed" hai; uska content edit nahi hua.
```

### String immutable hone ke practical benefits

1. **Safe sharing:** Multiple parts of application ya multiple threads same String content share kar sakte hain. Koi doosra thread us object ke characters modify nahi kar sakta.
2. **String Pool:** Equal literals ek canonical pooled String object reuse kar sakte hain.
3. **Stable HashMap keys:** String ka content aur hash code construct hone ke baad change nahi hota. Isliye String HashMap key ke liye suitable hai.
4. **API reliability:** Code String value ko safely retain kar sakta hai, bina is worry ke ki doosra caller uske content ko secretly modify kar dega.

Important: Immutability ka matlab reference variable kabhi change nahi ho sakta, aisa nahi hai. Variable ko kisi doosre String par reassign kar sakte hain. Aur thread safety ka benefit ye nahi hai ki multiple threads String ko modify kar sakte hain; benefit ye hai ki woh same immutable content safely read/share kar sakte hain.

## 3. String Pool

String literals interned hote hain. Runtime canonical String references maintain karta hai taaki equal interned values same String object share kar saken.

```java
String first = "Pizza Palace";
String second = "Pizza Palace";

System.out.println(first == second); // true
```

Conceptual diagram:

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

Is example mein do references hain, lekin ek shared String object hai.

String Pool ek canonicalization mechanism hai. Ise Java Heap ke bahar koi separate memory region mat samajhna. Modern HotSpot JVM mein interned String objects Java Heap par stored hote hain.

## 4. `==` vs `.equals()`

References ke case mein:

- `==` check karta hai ki dono references same object ko identify karte hain ya nahi.
- `.equals()` logical equality check karta hai. String class ne `equals()` override kiya hai taaki content compare ho.

```java
String a = "Pizza";
String b = "Pizza";
String c = new String("Pizza");

System.out.println(a == b);       // true
System.out.println(a == c);       // false
System.out.println(a.equals(c));  // true
```

Conceptual relationship:

```text
a -----------+
             +--------> pooled String A: "Pizza"
b -----------+

c -------------------> separate String B: "Pizza"
```

String content compare karna ho toh `.equals()` use karo.

Null-safe constant-first comparison bhi common hai:

```java
if ("ACTIVE".equals(apiStatus)) {
    // Handle active restaurant.
}
```

Agar `apiStatus` null hua, toh bhi NullPointerException nahi aayega.

## 5. `String.intern()`

`intern()` String ke content ke liye canonical pooled reference return karta hai.

- Agar pool mein equal String already hai, toh existing pooled reference return hota hai.
- Agar equal String available nahi hai, toh current String pool mein add hota hai aur uska reference return hota hai.

```java
String pooled = "ABC";
String separate = new String("ABC");

String canonical = separate.intern();

System.out.println(pooled == separate);  // false
System.out.println(pooled == canonical); // true
System.out.println(separate == canonical); // false
System.out.println(separate.equals(canonical)); // true
```

`intern()` String content equality check karta hai, memory address nahi. Ye `separate` variable ka reference change nahi karta; ek reference return karta hai jo `canonical` mein assign hota hai.

### Normal method call aur `intern()` same nahi hain

```java
static String getValue() {
    return "ABC";
}

String a = "ABC";
String b = getValue();
System.out.println(a == b); // true
```

Method runtime par execute hua, lekin usne literal `"ABC"` return kiya, jiska reference pooled hota hai.

Ab method change karo:

```java
static String getValue() {
    return new String("ABC");
}

String a = "ABC";
String b = getValue();
System.out.println(a == b); // false
System.out.println(a.equals(b)); // true
```

Ab method explicitly separate String object return kar raha hai.

Normal method call wahi reference return karta hai jo uski implementation produce karti hai. `intern()` specially canonical pooled reference obtain karta hai.

## 6. Compile-time constants vs runtime concatenation

String-valued constant expression ko compile-time par evaluate kiya ja sakta hai aur woh interned hota hai.

```java
String a = "Android";
String b = "And" + "roid";

System.out.println(a == b); // true
```

Compiler literal expression `"And" + "roid"` ko fold karke `"Android"` bana sakta hai.

### Final String compile-time constant ho sakta hai

```java
final String x = "And"; // constant variable
String a = "Android";
String b = x + "roid";

System.out.println(a == b); // true
```

Lekin sirf `final` hone se variable compile-time constant nahi ban jata:

```java
static String getPart() {
    return "And";
}

final String y = getPart(); // final, but NOT a constant variable
String c = y + "roid";
System.out.println(a == c); // false
```

Reason:

- `x` compile-time constant expression se initialize hua hai.
- `y` method invocation se initialize hua hai, jo constant expression nahi hai.
- Isliye `x` ke saath concatenation compile-time par fold ho sakti hai, lekin `y` ke saath concatenation runtime par hoti hai.

Subtle point: `getPart()` pooled literal `"And"` return kar sakta hai. Isse variable `y` compile-time constant nahi ban jata. Compile-time constant status initializer expression par depend karta hai, sirf final object identity par nahi.

### Runtime concatenation

```java
String first = "And";
String second = "roid";

String a = "Android";
String result = first + second;

System.out.println(a == result);      // false
System.out.println(a.equals(result)); // true
```

Normal runtime concatenation mein resulting String value expect karo, lekin ye assume mat karo ki result automatically pooled hoga. Compiler aur JVM internally concatenation optimize kar sakte hain; program correctness ko object allocation assumptions par depend nahi karna chahiye.

## 7. StringBuilder: mutable text construction

`StringBuilder` ek mutable character sequence hai. Iska `append()` method builder ke content ko update karta hai.

```java
StringBuilder summary = new StringBuilder();
summary.append("Order Details:");
summary.append("\\nBurger - ₹150");
summary.append("\\nPizza - ₹300");
summary.append("\\nTotal - ₹450");

String result = summary.toString();
System.out.println(result);
```

Loop mein repeated concatenation multiple intermediate String results create kar sakti hai:

```java
String summary = "";
for (String item : items) {
    summary = summary + item;
}
```

Repeated construction ke liye Builder use karo:

```java
StringBuilder summary = new StringBuilder();
for (String item : items) {
    summary.append(item);
}
String result = summary.toString();
```

### Builder identity aur internal buffer

```java
StringBuilder sb = new StringBuilder("Order");
StringBuilder alias = sb;
String snapshot = sb.toString();

alias.append(" #123");

System.out.println(sb);       // Order #123
System.out.println(alias == sb); // true
System.out.println(snapshot); // Order
```

- `alias` aur `sb` same mutable Builder object ko refer karte hain.
- `append()` builder ka content change karta hai; Builder object replace nahi hota.
- Capacity insufficient hone par builder ka internal buffer grow ho sakta hai aur larger array allocate ho sakta hai. Builder object ki identity same rehti hai.
- `toString()` immutable String representation deta hai. Baad mein builder modify hone par String ka content change nahi hota.

`toString()` se return hone wale String ki identity par depend mat karo; uske content par rely karo.

Agar expected output size pata hai, toh initial capacity specify karne se buffer growth kam ho sakti hai:

```java
StringBuilder summary = new StringBuilder(estimatedCharacters);
```

## 8. StringBuilder vs StringBuffer

| Property | String | StringBuilder | StringBuffer |
|---|---|---|---|
| Content mutable? | No | Yes | Yes |
| Methods synchronized? | Immutable content ke liye required nahi | No | Yes, relevant methods |
| Concurrent sharing and mutation | Content mutate nahi ho sakta | External coordination chahiye | Individual synchronized methods |
| Typical use | Normal text | Repeated local text construction | Shared mutable buffer jab synchronized methods useful hon |

### StringBuilder

- Mutable hai.
- Synchronized nahi hai.
- Local repeated concatenation ke liye usually preferred hai.
- Same instance ko multiple threads simultaneously modify karein toh safe nahi hai without coordination.

### StringBuffer

- Mutable hai.
- Iske relevant methods synchronized hain.
- Jab multiple threads same buffer share aur mutate karte hain aur method-level synchronization appropriate hoti hai, tab use kar sakte hain.
- Synchronization overhead ho sakta hai.
- Multiple method calls automatically ek atomic transaction nahi ban jaati.

String immutable content ke karan safely share ki ja sakti hai. Lekin iska matlab ye nahi ki String reference store karne wale shared variable ko bina coordination reassign kar sakte ho.

## 9. Interview-ready answers

### Why is String immutable in Java?

"String is immutable because its character content cannot be changed after construction. This allows String objects to be safely shared, supports String Pool reuse, and provides stable values for hash-based collections. A variable can still be reassigned to another String; immutability applies to the object content, not to the reference variable."

### String vs StringBuilder vs StringBuffer?

"String is immutable and is appropriate for normal text values. StringBuilder is mutable and is usually preferred for repeated text construction in a single-threaded context because its methods are not synchronized. StringBuffer is also mutable, but its relevant methods are synchronized, which can help when the same buffer is concurrently shared. I choose based on mutability and concurrency requirements."

### 500 order items ka summary banana ho toh StringBuilder kyun?

"I would use StringBuilder because repeated String concatenation can create intermediate String results. A builder lets me append items to one mutable character sequence and convert it to a String at the end. If I can estimate the output size, I may set an initial capacity to reduce buffer growth."

## 10. Common misconceptions

| Misconception | Correct understanding |
|---|---|
| String immutable hai kyunki Pool ka address change nahi hota. | String object ka content modify nahi ho sakta. |
| Final String hamesha compile-time constant hai. | Initializer bhi compile-time constant expression hona chahiye. |
| Runtime method execution hamesha new String create karta hai. | Method pooled literal ya new object, dono mein se kuch bhi return kar sakta hai. |
| `intern()` memory address compare karta hai. | Equal String content find karke canonical pooled reference return karta hai. |
| `append()` StringBuilder object replace karta hai. | Builder ka content mutate hota hai; internal buffer grow ho sakta hai. |
| `toString()` aur Builder mutable content share karte hain. | Returned String immutable hai aur later builder changes se change nahi hota. |
| StringBuffer multiple calls ko atomic banata hai. | Synchronization method-level hoti hai; larger operation ko caller coordinate kare. |
| Har `+` operation new object create karta hai. | Compile-time constants aur runtime optimizations is simplification ko complex banate hain. |

## 11. Practice questions

Pehle khud solve karo:

1. Equal content wale do String literals ke liye `a == b` true kyun ho sakta hai?
2. Method call se initialize hua final String constant variable kyun nahi hota?
3. Agar method literal `"ABC"` return karta hai, kya iska matlab hai usne new String object create kiya?
4. `intern()` exactly kya return karta hai, aur kya ye caller ka variable change karta hai?
5. Same StringBuilder ke `alias.append(...)` se doosre reference ko updated content kyun dikhta hai?
6. `toString()` se returned String builder modify hone ke baad change kyun nahi hoti?
7. StringBuffer ka concurrency guarantee kya hai aur kya guarantee nahi hai?
8. 500 order items ka summary banane ke liye StringBuilder suitable kyun hai?

## Runnable examples

- [String concepts aur String Pool](../../../examples/java/StringConceptsDemo.java)
- [StringBuilder order summary](../../../examples/java/StringBuilderOrderSummaryDemo.java)
