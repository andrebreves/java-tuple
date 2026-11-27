# java-tuple

[![Maven Central](https://maven-badges.herokuapp.com/maven-central/com.andrebreves/java-tuple/badge.svg)](https://maven-badges.herokuapp.com/maven-central/com.andrebreves/java-tuple)

A lightweight, zero-dependency, Stream-friendly Tuple library for **Java 17+**.

---

## Design Philosophy

`java-tuple` 2.0 is built around four deliberate design principles:

1. **Single entry point (`Tuple`)**: Import and reference only `Tuple`. Concrete types (`Tuple1`–`Tuple8`) are nested `record`s inside `public sealed interface Tuple` and are meant to stay out of sight via `var`, lambda type inference, and `Tuple::...` method references.
2. **Ephemeral, local data only**: Tuples are intended strictly for transient intermediate transformations inside methods and Stream pipelines. For anything long-lived, domain-meaningful, or crossing method boundaries, materialize into a Java `record` (e.g., via `Tuple.mapValues(MyRecord::new)`).
3. **Symmetry across degrees 1–8**: Every polymorphic operation supports degrees 1 through 8 uniformly, so adding or removing a field mid-pipeline does not force rewrites downstream.
4. **Modern Java, zero dependencies**: Built as a single public source file (`Tuple.java`) leveraging `sealed interface`, `record`, and `Collectors::teeing`, with no runtime dependencies.

---

## Requirements

- **Java 17+** for `2.x` *(for Java 8+, use `1.x`)*.

## Maven

Add to `pom.xml`:

```xml
<dependencies>
    <dependency>
        <groupId>com.andrebreves</groupId>
        <artifactId>java-tuple</artifactId>
        <version>2.0.0</version>
    </dependency>
</dependencies>
```

---

## Usage

### Basics (`var` + `Tuple`)

```java
import com.andrebreves.tuple.Tuple;

var pair = Tuple.of("v1", 2);
System.out.println(pair.v1()); // "v1"
System.out.println(pair.v2()); // 2

var updated = pair.mapV2(n -> n * 10);       // ["v1", 20]
var triple  = updated.append(true);          // ["v1", 20, true]
var flipped = pair.reverse();                // [2, "v1"]

// Materialize into a record when leaving the local scope
record Item(String name, int qty, boolean active) {}
Item item = triple.mapValues(Item::new);
```

### Stream Pipelines

#### Carry-along & enrichment (`with`, `flatWith`, `appendFrom`, `flatAppendFrom`)

```java
record UserRanking(String name, int score, int rank) {}

List<UserRanking> topUsers = users.stream()
    .map(Tuple.with(this::fetchScore))                                 // (user, score)
    .map(Tuple.appendFrom((user, score) -> computeRank(user, score)))  // (user, score, rank)
    .filter(Tuple.testing(Tuple::v3, rank -> rank <= 10))              // filter by a single position
    .sorted(Comparator.comparing(Tuple::v2, Comparator.reverseOrder()))
    .map(t -> t.mapV1(User::name))                                     // transform a single position
    .map(Tuple.mapValues(UserRanking::new))                            // tuple -> record
    .toList();
```

Expand nested collections while keeping the parent element:

```java
var orderItems = orders.stream()
    .flatMap(Tuple.flatWith(order -> order.items().stream()))          // (order, item)
    .filter(Tuple.testValues((order, item) -> item.quantity() > 0))
    .toList();
```

#### Projecting objects (`extract`)

```java
var namesAndAges = users.stream()
    .map(Tuple.extract(User::name, User::age))                         // (name, age)
    .toList();
```

#### Method references (`Tuple::v1`..`Tuple::v8`, `Tuple::reverse`, `Tuple::from`)

```java
var tuples = List.of(
    Tuple.of("a", 1, "x"),
    Tuple.of("b", 2, "y"),
    Tuple.of("c", 3, "z")
);

tuples.stream()
    .map(Tuple::v3)
    .forEachOrdered(System.out::print); // "xyz"

tuples.stream()
    .map(Tuple::reverse)                // ("x", 1, "a"), ...
    .forEach(Tuple.consumeValues((v1, v2, v3) -> System.out.println(v1 + ":" + v2)));
```

> **Tip on sorting with `Comparator.comparing`**: Use `Comparator.comparing(Tuple::v2, Comparator.reverseOrder())` instead of `Comparator.comparing(Tuple::v2).reversed()`. Chaining `.reversed()` breaks target-type propagation in Java, preventing the compiler from resolving the overloaded `Tuple::v2` method reference.

### Stream Utilities (`withIndex`, `pairwise`, `zip`)

All stream utilities are lazy and propagate `Stream.close()` to their input stream(s):

```java
// Attach 0-based index
var indexed = Tuple.withIndex(names.stream().filter(s -> !s.isBlank()))
    .toList();                          // (0L, name0), (1L, name1), ...

// Consecutive sliding pairs (a, b), (b, c), ...
var deltas = Tuple.pairwise(prices.stream())
    .map(Tuple.mapValues((prev, curr) -> curr - prev))
    .toList();

// Zip 2 or 3 streams lazily
var paired = Tuple.zip(names.stream(), scores.stream())
    .collect(Tuple.toMap());
```

### Maps & Collectors

```java
// Stream a Map directly as (key, value) tuples
var inverted = Tuple.stream(map)
    .map(Tuple::reverse)
    .collect(Tuple.toMap((a, b) -> a));

// Or convert Map.Entry via method reference
var entries = map.entrySet().stream()
    .map(Tuple::from)
    .filter(Tuple.testValues((k, v) -> v > 0))
    .collect(Tuple.toMap());

// Multiple aggregations in a single pass
var stats = numbers.stream()
    .collect(Tuple.collecting(
        Collectors.counting(),
        Collectors.averagingInt(Integer::intValue)
    ));
System.out.println(stats.v1() + " items, avg " + stats.v2());
```

---

## API Overview

### Static methods on `Tuple`

| Category | Methods |
|---|---|
| **Creation & Projection** | `of(v1..v8)`, `from(Map.Entry)`, `with(fn)`, `flatWith(fn)`, `extract(f1..f8)` |
| **Access & Structure** | `v1(tuple)`..`v8(tuple)`, `reverse(tuple)` |
| **Stream Operators** | `mapValues(fn)`, `consumeValues(consumer)`, `testValues(predicate)`, `appendFrom(fn)`, `flatAppendFrom(fn)`, `testing(extractor, predicate)` |
| **Stream Utilities** | `withIndex(stream)`, `pairwise(stream)`, `zip(s1, s2)`, `zip(s1, s2, s3)` |
| **Maps & Collectors** | `stream(Map)`, `toMap(...)`, `collecting(c1..c4)` |

### Instance methods on `Tuple1`..`Tuple8` (via `var`)

- `v1()`..`vN()` — record component accessors
- `mapV1(fn)`..`mapVN(fn)` — transform a single position, keeping all others unchanged
- `append(value)` — return a `Tuple(N+1)` with the appended value *(for degrees 1–7)*
- `reverse()` — return a tuple with values in reversed order
- `mapValues(fn)` — destructure values into a result or `record`

---

## What Changed from 1.x

Version `2.0.0` is a focused redesign for modern Java and is **not binary/source compatible** with `1.x`.

### Architecture & Platform
- **Minimum Java version**: Raised from Java 8 to **Java 17 LTS** (compatible with Java 17, 21, and 25).
- **Single-file `sealed interface` + nested `record`s**: `Tuple1`..`Tuple8` are now `public record`s nested inside `public sealed interface Tuple` (replacing top-level `com.andrebreves.tuple.TupleN` classes).
- **No code generator**: Removed the `com.andrebreves.tuple.generator` package and build-time source generation.
- **JPMS support**: Added `Automatic-Module-Name: com.andrebreves.tuple`.

### Removed
- **`Tuple0` and degrees 9–15**: Max degree is now **8** (`Tuple1`–`Tuple8`). Beyond 8 unnamed values, prefer a `record`.
- **`Comparable` / `compareTo`**: Removed because tuples often hold non-`Comparable` domain objects, making unconditional `Comparable` a runtime `ClassCastException` hazard. Use `Comparator.comparing(Tuple::vN)` instead.
- **`degree()`**: Removed as tuples are not meant to be passed polymorphically as `Tuple`.
- **`concat(TupleM)`**: Removed to eliminate $O(N^2)$ method bloat; use `append` or `Tuple.appendFrom(...)`.
- **Public `TupleN.of(...)`**: Removed in favor of `Tuple.of(...)` as the single factory entry point.
- **Public instance `consumeValues` / `testValues`**: Exposed through `Tuple.consumeValues(...)` and `Tuple.testValues(...)` for Stream pipelines, keeping instance autocomplete focused on `v1..vN`, `mapV1..mapVN`, `append`, `reverse`, and `mapValues`.

### Added
- **Stream pipeline helpers**: `Tuple.with`, `Tuple.flatWith`, `Tuple.extract`, `Tuple.appendFrom`, `Tuple.flatAppendFrom`, `Tuple.testing`.
- **Stream utilities**: `Tuple.withIndex(stream)`, `Tuple.pairwise(stream)`, `Tuple.zip(...)`.
- **Map & Collector helpers**: `Tuple.from(Map.Entry)`, `Tuple.stream(Map)`, `Tuple.toMap(...)`, `Tuple.collecting(...)`.
- **Reversal**: `Tuple::reverse` and `tuple.reverse()` across all degrees `1..8`.
