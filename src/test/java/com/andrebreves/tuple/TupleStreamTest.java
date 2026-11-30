/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.andrebreves.tuple;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Spliterator;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TupleStreamTest {

    record User(String name, int score) {}
    record UserRanking(String name, int score, int rank) {}

    @Test
    void attaching_and_flatAttaching() {
        var paired = Stream.of("a", "bb", "ccc")
                .map(Tuple.attaching(String::length))
                .toList();
        assertEquals(List.of(Tuple.of("a", 1), Tuple.of("bb", 2), Tuple.of("ccc", 3)), paired);

        var expanded = Stream.of("a", "b", "empty")
                .flatMap(Tuple.flatAttaching(s -> "empty".equals(s) ? null : Stream.of(1, 2)))
                .toList();
        assertEquals(List.of(
                Tuple.of("a", 1), Tuple.of("a", 2),
                Tuple.of("b", 1), Tuple.of("b", 2)
        ), expanded);

        assertThrows(NullPointerException.class, () -> Tuple.attaching(null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAttaching(null));
    }

    @Test
    void projecting_degrees1To8() {
        assertEquals(List.of(Tuple.of(1)), Stream.of(1).map(Tuple.projecting(x -> x)).toList());
        assertEquals(List.of(Tuple.of(1, 2)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3, 4)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2, x -> x + 3)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2, x -> x + 3, x -> x + 4)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5, 6)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2, x -> x + 3, x -> x + 4, x -> x + 5)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5, 6, 7)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2, x -> x + 3, x -> x + 4, x -> x + 5, x -> x + 6)).toList());
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5, 6, 7, 8)), Stream.of(1).map(Tuple.projecting(x -> x, x -> x + 1, x -> x + 2, x -> x + 3, x -> x + 4, x -> x + 5, x -> x + 6, x -> x + 7)).toList());
    }

    @Test
    void appending_degrees1To7() {
        var result = Stream.of(1)
                .map(Tuple::of)
                .map(Tuple.appending(a -> a + 1))
                .map(Tuple.appending((a, b) -> b + 1))
                .map(Tuple.appending((a, b, c) -> c + 1))
                .map(Tuple.appending((a, b, c, d) -> d + 1))
                .map(Tuple.appending((a, b, c, d, e) -> e + 1))
                .map(Tuple.appending((a, b, c, d, e, f) -> f + 1))
                .map(Tuple.appending((a, b, c, d, e, f, g) -> g + 1))
                .toList();
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5, 6, 7, 8)), result);
    }

    @Test
    void flatAppending_degrees1To7() {
        var result = Stream.of(1)
                .map(Tuple::of)
                .flatMap(Tuple.flatAppending(a -> Stream.of(a + 1)))
                .flatMap(Tuple.flatAppending((a, b) -> Stream.of(b + 1)))
                .flatMap(Tuple.flatAppending((a, b, c) -> Stream.of(c + 1)))
                .flatMap(Tuple.flatAppending((a, b, c, d) -> Stream.of(d + 1)))
                .flatMap(Tuple.flatAppending((a, b, c, d, e) -> Stream.of(e + 1)))
                .flatMap(Tuple.flatAppending((a, b, c, d, e, f) -> Stream.of(f + 1)))
                .flatMap(Tuple.flatAppending((a, b, c, d, e, f, g) -> Stream.of(g + 1)))
                .toList();
        assertEquals(List.of(Tuple.of(1, 2, 3, 4, 5, 6, 7, 8)), result);

        // null stream returned from mapper should produce empty stream
        assertEquals(List.of(), Stream.of(Tuple.of(1)).flatMap(Tuple.flatAppending(a -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2)).flatMap(Tuple.flatAppending((a, b) -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2, 3)).flatMap(Tuple.flatAppending((a, b, c) -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2, 3, 4)).flatMap(Tuple.flatAppending((a, b, c, d) -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2, 3, 4, 5)).flatMap(Tuple.flatAppending((a, b, c, d, e) -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2, 3, 4, 5, 6)).flatMap(Tuple.flatAppending((a, b, c, d, e, f) -> null)).toList());
        assertEquals(List.of(), Stream.of(Tuple.of(1, 2, 3, 4, 5, 6, 7)).flatMap(Tuple.flatAppending((a, b, c, d, e, f, g) -> null)).toList());
    }

    @Test
    void testing_filtersBySinglePosition() {
        var result = Stream.of(Tuple.of("a", (Integer) null), Tuple.of("b", 5), Tuple.of("c", 15))
                .filter(Tuple.testing(Tuple::v2, Objects::nonNull))
                .filter(Tuple.testing(Tuple::v2, n -> n > 10))
                .toList();
        assertEquals(List.of(Tuple.of("c", 15)), result);
    }

    @Test
    void zipWithIndex_emptyNormalNullsInfiniteAndClose() {
        assertEquals(List.of(), Tuple.zipWithIndex(Stream.<String>empty()).toList());

        var closed = new AtomicBoolean();
        var source = Arrays.asList("a", null, "c").stream().onClose(() -> closed.set(true));
        try (var indexed = Tuple.zipWithIndex(source)) {
            assertEquals(List.of(Tuple.of(0L, "a"), Tuple.of(1L, null), Tuple.of(2L, "c")), indexed.toList());
        }
        assertTrue(closed.get());

        // Unknown-size (infinite) stream + limit
        var limited = Tuple.zipWithIndex(Stream.iterate(10, n -> n + 10)).limit(3).toList();
        assertEquals(List.of(Tuple.of(0L, 10), Tuple.of(1L, 20), Tuple.of(2L, 30)), limited);

        assertThrows(NullPointerException.class, () -> Tuple.zipWithIndex(null));
    }

    @Test
    void pairwise_emptySingleMultipleNullsInfiniteAndClose() {
        assertEquals(List.of(), Tuple.pairwise(Stream.<Integer>empty()).toList());
        assertEquals(List.of(), Tuple.pairwise(Stream.of(1)).toList());

        var closed = new AtomicBoolean();
        var source = Stream.of(10, 15, 13, 20).onClose(() -> closed.set(true));
        try (var pairs = Tuple.pairwise(source)) {
            var deltas = pairs.map(Tuple.mapping((prev, curr) -> curr - prev)).toList();
            assertEquals(List.of(5, -2, 7), deltas);
        }
        assertTrue(closed.get());

        var withNulls = Tuple.pairwise(Arrays.asList(null, "a", null, "b").stream()).toList();
        assertEquals(List.of(
                Tuple.of(null, "a"),
                Tuple.of("a", null),
                Tuple.of(null, "b")
        ), withNulls);

        // Unknown-size (infinite) stream + limit
        var limited = Tuple.pairwise(Stream.iterate(1, n -> n + 1)).limit(2).toList();
        assertEquals(List.of(Tuple.of(1, 2), Tuple.of(2, 3)), limited);

        assertThrows(NullPointerException.class, () -> Tuple.pairwise(null));
    }

    @Test
    void mapInterop_stream_from_toMap() {
        var source = new LinkedHashMap<String, Integer>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        var fromEntries = source.entrySet().stream()
                .map(Tuple::from)
                .filter(Tuple.testing((k, v) -> v >= 2))
                .collect(Tuple.toMap());
        assertEquals(Map.of("b", 2, "c", 3), fromEntries);

        var merged = Tuple.stream(source)
                .map(t -> t.mapV1(k -> "same"))
                .collect(Tuple.toMap(Integer::sum));
        assertEquals(Map.of("same", 6), merged);

        var tree = Tuple.stream(source)
                .map(Tuple::reverse)
                .collect(Tuple.toMap((a, b) -> a, TreeMap::new));
        assertInstanceOf(TreeMap.class, tree);
        assertEquals(List.of(1, 2, 3), List.copyOf(tree.keySet()));

        assertThrows(NullPointerException.class, () -> Tuple.from(null));
        assertThrows(NullPointerException.class, () -> Tuple.stream(null));
    }

    @Test
    void zip_twoAndThreeStreams_lazyAndClosesAll() {
        var closed1 = new AtomicBoolean();
        var closed2 = new AtomicBoolean();
        var closed3 = new AtomicBoolean();

        var s1 = Stream.of("a", "b", "c").onClose(() -> closed1.set(true));
        var s2 = Stream.of(1, 2).onClose(() -> closed2.set(true));

        try (var zipped = Tuple.zip(s1, s2)) {
            assertEquals(List.of(Tuple.of("a", 1), Tuple.of("b", 2)), zipped.toList());
        }
        assertTrue(closed1.get());
        assertTrue(closed2.get());

        // 3 streams with unknown size (infinite stream) + lazy short-circuit
        closed1.set(false);
        closed2.set(false);
        var pulled = new AtomicInteger();
        var inf1 = Stream.iterate(1, n -> n + 1).peek(n -> pulled.incrementAndGet()).onClose(() -> closed1.set(true));
        var inf2 = Stream.iterate("s1", s -> s + "!").onClose(() -> closed2.set(true));
        var fin3 = Stream.of(true, false, true, false).onClose(() -> closed3.set(true));

        try (var zipped3 = Tuple.zip(inf1, inf2, fin3)) {
            var firstTwo = zipped3.limit(2).toList();
            assertEquals(List.of(Tuple.of(1, "s1", true), Tuple.of(2, "s1!", false)), firstTwo);
        }
        assertTrue(pulled.get() <= 3);
        assertTrue(closed1.get());
        assertTrue(closed2.get());
        assertTrue(closed3.get());

        // 2-stream: left shorter & unknown size branch
        assertEquals(List.of(Tuple.of("a", 1)), Tuple.zip(Stream.of("a"), Stream.of(1, 2)).toList());
        var unknown2 = Tuple.zip(Stream.iterate(0, n -> n + 1), Stream.of("x", "y")).toList();
        assertEquals(List.of(Tuple.of(0, "x"), Tuple.of(1, "y")), unknown2);

        // 3-stream: each input shorter in turn (sized branch)
        assertEquals(List.of(Tuple.of(1, "a", true)), Tuple.zip(Stream.of(1, 2), Stream.of("a", "b", "c"), Stream.of(true)).toList());
        assertEquals(List.of(Tuple.of(1, "a", true)), Tuple.zip(Stream.of(1), Stream.of("a", "b"), Stream.of(true, false)).toList());
        assertEquals(List.of(Tuple.of(1, "a", true)), Tuple.zip(Stream.of(1, 2), Stream.of("a"), Stream.of(true, false)).toList());
    }

    @Test
    void collecting_oneToEightCollectors() {
        var c1 = Stream.of(1, 2, 3).collect(Tuple.collecting(Collectors.counting()));
        assertEquals(Tuple.of(3L), c1);

        var c2 = Stream.of(1, 2, 3, 4).collect(Tuple.collecting(
                Collectors.counting(),
                Collectors.summingInt(Integer::intValue)
        ));
        assertEquals(Tuple.of(4L, 10), c2);

        var c3 = Stream.of(1, 2, 3, 4).collect(Tuple.collecting(
                Collectors.counting(),
                Collectors.summingInt(Integer::intValue),
                Collectors.averagingInt(Integer::intValue)
        ));
        assertEquals(Tuple.of(4L, 10, 2.5), c3);

        var c4 = Stream.of("a", "bb", "ccc").collect(Tuple.collecting(
                Collectors.counting(),
                Collectors.joining(","),
                Collectors.summingInt(String::length),
                Collectors.toList()
        ));
        assertEquals(Tuple.of(3L, "a,bb,ccc", 6, List.of("a", "bb", "ccc")), c4);

        var c8 = Stream.of("a", "bb").collect(Tuple.collecting(
                Collectors.counting(),
                Collectors.joining(),
                Collectors.summingInt(String::length),
                Collectors.toList(),
                Collectors.joining("-"),
                Collectors.averagingInt(String::length),
                Collectors.minBy(String::compareTo),
                Collectors.maxBy(String::compareTo)
        ));
        assertEquals(2L, c8.v1());
        assertEquals("abb", c8.v2());
        assertEquals(3, c8.v3());
        assertEquals(List.of("a", "bb"), c8.v4());
        assertEquals("a-bb", c8.v5());
        assertEquals(1.5, c8.v6());
        assertEquals("a", c8.v7().orElseThrow());
        assertEquals("bb", c8.v8().orElseThrow());
    }

    @Test
    void endToEndPipeline_toRecord() {
        var users = List.of(
                new User("Alice", 95),
                new User("Bob", 60),
                new User("Carol", 85)
        );

        List<UserRanking> ranking = users.stream()
                .map(Tuple.attaching(User::score))
                .map(Tuple.appending((user, score) -> score >= 90 ? 1 : score >= 80 ? 2 : 3))
                .filter(Tuple.testing(Tuple::v3, rank -> rank <= 2))
                .sorted(Comparator.comparing(Tuple::v2, Comparator.reverseOrder()))
                .map(t -> t.mapV1(User::name))
                .map(Tuple.mapping(UserRanking::new))
                .toList();

        assertEquals(List.of(
                new UserRanking("Alice", 95, 1),
                new UserRanking("Carol", 85, 2)
        ), ranking);
    }

    @Test
    void failFast_onNullStreamHelperArguments() {
        // with / flatWith / projecting fail fast even on empty streams
        assertThrows(NullPointerException.class, () -> Stream.<String>empty().map(Tuple.attaching(null)));
        assertThrows(NullPointerException.class, () -> Stream.<String>empty().flatMap(Tuple.flatAttaching(null)));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, x -> x, x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, x -> x, x -> x, x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, x -> x, x -> x, x -> x, x -> x, null));
        assertThrows(NullPointerException.class, () -> Tuple.projecting(x -> x, x -> x, x -> x, x -> x, x -> x, x -> x, x -> x, null));

        // appending / flatAppending fail fast
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple1.ValuesFunction<String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple2.ValuesFunction<String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple3.ValuesFunction<String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple4.ValuesFunction<String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple5.ValuesFunction<String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple6.ValuesFunction<String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.appending((Tuple.Tuple7.ValuesFunction<String, String, String, String, String, String, String, String>) null));

        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple1.ValuesFunction<String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple2.ValuesFunction<String, String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple3.ValuesFunction<String, String, String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple4.ValuesFunction<String, String, String, String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple5.ValuesFunction<String, String, String, String, String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple6.ValuesFunction<String, String, String, String, String, String, Stream<String>>) null));
        assertThrows(NullPointerException.class, () -> Tuple.flatAppending((Tuple.Tuple7.ValuesFunction<String, String, String, String, String, String, String, Stream<String>>) null));

        // toMap / zip / collecting fail fast
        assertThrows(NullPointerException.class, () -> Tuple.toMap(null));
        assertThrows(NullPointerException.class, () -> Tuple.toMap(null, TreeMap::new));
        assertThrows(NullPointerException.class, () -> Tuple.toMap((a, b) -> a, null));

        // zip(s1, null) and zip(s1, s2, null) must not consume earlier streams
        var unconsumed1 = Stream.of("ok");
        assertThrows(NullPointerException.class, () -> Tuple.zip(unconsumed1, null));
        assertEquals(List.of("ok"), unconsumed1.toList());

        var unconsumed2a = Stream.of("a");
        var unconsumed2b = Stream.of(1);
        assertThrows(NullPointerException.class, () -> Tuple.zip(unconsumed2a, unconsumed2b, null));
        assertEquals(List.of("a"), unconsumed2a.toList());
        assertEquals(List.of(1), unconsumed2b.toList());

        assertThrows(NullPointerException.class, () -> Tuple.zip(null, Stream.of(1)));
        assertThrows(NullPointerException.class, () -> Tuple.zip(null, Stream.of(1), Stream.of(2)));
        assertThrows(NullPointerException.class, () -> Tuple.zip(Stream.of(1), null, Stream.of(2)));

        var count = Collectors.counting();
        assertThrows(NullPointerException.class, () -> Tuple.collecting(null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(null, count));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, count, count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, count, count, count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, count, count, count, count, null));
        assertThrows(NullPointerException.class, () -> Tuple.collecting(count, count, count, count, count, count, count, null));
    }

    @Test
    void spliteratorCharacteristics_and_estimateSize() {
        var set3 = new TreeSet<>(List.of(1, 2, 3));
        var set2 = new TreeSet<>(List.of(10, 20));
        var set4 = new TreeSet<>(List.of(100, 200, 300, 400));

        // zipWithIndex: drops SORTED, sets NONNULL | DISTINCT, preserves SIZED
        var spIdx = Tuple.zipWithIndex(set3.stream()).spliterator();
        assertTrue(spIdx.hasCharacteristics(Spliterator.SIZED | Spliterator.NONNULL | Spliterator.DISTINCT));
        assertFalse(spIdx.hasCharacteristics(Spliterator.SORTED));
        assertEquals(3L, spIdx.estimateSize());

        var spIdxUnknown = Tuple.zipWithIndex(Stream.iterate(0, n -> n + 1)).spliterator();
        assertFalse(spIdxUnknown.hasCharacteristics(Spliterator.SIZED));
        assertEquals(Long.MAX_VALUE, spIdxUnknown.estimateSize());

        // pairwise: drops DISTINCT | SORTED, sets NONNULL, size = max(0, n - 1)
        var spPair = Tuple.pairwise(set3.stream()).spliterator();
        assertTrue(spPair.hasCharacteristics(Spliterator.SIZED | Spliterator.NONNULL));
        assertFalse(spPair.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(spPair.hasCharacteristics(Spliterator.SORTED));
        assertEquals(2L, spPair.estimateSize());
        assertEquals(0L, Tuple.pairwise(Stream.empty()).spliterator().estimateSize());

        // zip(2): intersects characteristics, drops DISTINCT | SORTED, sets NONNULL
        var spZip2 = Tuple.zip(set3.stream(), set2.stream()).spliterator();
        assertTrue(spZip2.hasCharacteristics(Spliterator.SIZED | Spliterator.NONNULL));
        assertFalse(spZip2.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(spZip2.hasCharacteristics(Spliterator.SORTED));
        assertEquals(2L, spZip2.estimateSize());

        var spZip2Unknown = Tuple.zip(set3.stream(), Stream.iterate(0, n -> n + 1)).spliterator();
        assertFalse(spZip2Unknown.hasCharacteristics(Spliterator.SIZED));
        assertEquals(Long.MAX_VALUE, spZip2Unknown.estimateSize());

        // zip(3): intersects all 3, drops DISTINCT | SORTED, sets NONNULL
        var spZip3 = Tuple.zip(set3.stream(), set2.stream(), set4.stream()).spliterator();
        assertTrue(spZip3.hasCharacteristics(Spliterator.SIZED | Spliterator.NONNULL));
        assertFalse(spZip3.hasCharacteristics(Spliterator.DISTINCT));
        assertFalse(spZip3.hasCharacteristics(Spliterator.SORTED));
        assertEquals(2L, spZip3.estimateSize());

        var spZip3Unknown = Tuple.zip(set3.stream(), set2.stream(), Stream.iterate(0, n -> n + 1)).spliterator();
        assertFalse(spZip3Unknown.hasCharacteristics(Spliterator.SIZED));
        assertEquals(Long.MAX_VALUE, spZip3Unknown.estimateSize());
        assertFalse(Tuple.zip(set3.stream(), Stream.iterate(0, n -> n + 1), set4.stream()).spliterator().hasCharacteristics(Spliterator.SIZED));
    }

    @Test
    void pecsWildcards_acceptSupertypeFunctionalVariables() {
        Tuple.Tuple2.ValuesFunction<Object, Object, String> formatter = (a, b) -> a + ":" + b;
        Tuple.Tuple2.ValuesPredicate<Object, Object> nonNullBoth = (a, b) -> a != null && b != null;
        var log = new StringBuilder();
        Tuple.Tuple2.ValuesConsumer<Object, Object> recorder = (a, b) -> log.append(a).append('=').append(b);

        var pair = Tuple.of("a", 1);
        assertEquals("a:1", pair.map(formatter));
        assertTrue(pair.test(nonNullBoth));
        pair.consume(recorder);
        assertEquals("a=1", log.toString());

        var mapped = Stream.of(pair)
                .filter(Tuple.testing(nonNullBoth))
                .map(Tuple.appending(formatter))
                .map(Tuple::v3)
                .toList();
        assertEquals(List.of("a:1"), mapped);

        Tuple.Tuple2.ValuesFunction<Object, Object, Stream<String>> flatFormatter = (a, b) -> Stream.of(a + ":" + b);
        var flatMapped = Stream.of(pair)
                .flatMap(Tuple.flatAppending(flatFormatter))
                .map(Tuple::v3)
                .toList();
        assertEquals(List.of("a:1"), flatMapped);
    }
}
