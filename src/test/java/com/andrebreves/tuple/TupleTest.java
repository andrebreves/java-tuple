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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class TupleTest {

    @Test
    void tuple1_operations() {
        var t = Tuple.of("v1");
        assertEquals("v1", t.v1());
        assertEquals("v1", Tuple.v1(t));
        assertEquals("[v1]", t.toString());
        assertEquals(Tuple.of("v1"), t);
        assertEquals(Tuple.of("v1").hashCode(), t.hashCode());
        assertNotEquals(Tuple.of("x"), t);
        assertEquals(Tuple.of("v1M"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2"), t.append("v2"));
        assertSame(t, t.reverse());
        assertSame(t, Tuple.reverse(t));

        assertEquals("v1!", t.map(v1 -> v1 + "!"));
        assertEquals("v1!", Tuple.mapping((String v1) -> v1 + "!").apply(t));

        var log = new ArrayList<String>();
        Tuple.consuming((String v1) -> log.add(v1)).accept(t);
        assertEquals(List.of("v1"), log);

        assertTrue(Tuple.testing((String v1) -> "v1".equals(v1)).test(t));
        assertFalse(Tuple.testing((String v1) -> "x".equals(v1)).test(t));

        assertNull(Tuple.of(null).v1());
        assertEquals("[null]", Tuple.of(null).toString());
        assertThrows(NullPointerException.class, () -> t.mapV1(null));
        assertThrows(NullPointerException.class, () -> t.map(null));
        assertThrows(NullPointerException.class, () -> t.consume(null));
        assertThrows(NullPointerException.class, () -> t.test(null));
    }

    @Test
    void tuple2_operations() {
        var t = Tuple.of("v1", "v2");
        assertEquals("v1", t.v1());
        assertEquals("v2", t.v2());
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("[v1, v2]", t.toString());
        assertEquals(Tuple.of("v1M", "v2"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3"), t.append("v3"));
        assertEquals(Tuple.of("v2", "v1"), t.reverse());
        assertEquals(Tuple.of("v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2", t.map((v1, v2) -> v1 + v2));
        assertEquals("v1v2", Tuple.mapping((String v1, String v2) -> v1 + v2).apply(t));

        var sb = new StringBuilder();
        Tuple.consuming((String v1, String v2) -> sb.append(v1).append(v2)).accept(t);
        assertEquals("v1v2", sb.toString());

        assertTrue(Tuple.testing((String v1, String v2) -> "v1".equals(v1) && "v2".equals(v2)).test(t));
        assertFalse(Tuple.testing((String v1, String v2) -> "x".equals(v1) || "x".equals(v2)).test(t));

        assertEquals("[null, 2]", Tuple.of(null, 2).toString());
        assertThrows(NullPointerException.class, () -> t.mapV1(null));
        assertThrows(NullPointerException.class, () -> t.mapV2(null));
        assertThrows(NullPointerException.class, () -> t.map(null));
    }

    @Test
    void tuple3_operations() {
        var t = Tuple.of("v1", "v2", "v3");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("[v1, v2, v3]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4"), t.append("v4"));
        assertEquals(Tuple.of("v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3", t.map((a, b, c) -> a + b + c));
        assertEquals("v1v2v3", Tuple.mapping((String a, String b, String c) -> a + b + c).apply(t));

        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c) -> sb.append(a).append(b).append(c)).accept(t);
        assertEquals("v1v2v3", sb.toString());

        assertTrue(Tuple.testing((String a, String b, String c) -> "v1".equals(a) && "v2".equals(b) && "v3".equals(c)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c) -> false).test(t));
    }

    @Test
    void tuple4_operations() {
        var t = Tuple.of("v1", "v2", "v3", "v4");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("v4", Tuple.v4(t));
        assertEquals("[v1, v2, v3, v4]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3", "v4"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3", "v4"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M", "v4"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4M"), t.mapV4(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5"), t.append("v5"));
        assertEquals(Tuple.of("v4", "v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3v4", Tuple.mapping((String a, String b, String c, String d) -> a + b + c + d).apply(t));
        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c, String d) -> sb.append(a).append(b).append(c).append(d)).accept(t);
        assertEquals("v1v2v3v4", sb.toString());
        assertTrue(Tuple.testing((String a, String b, String c, String d) -> "v4".equals(d)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c, String d) -> false).test(t));
    }

    @Test
    void tuple5_operations() {
        var t = Tuple.of("v1", "v2", "v3", "v4", "v5");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("v4", Tuple.v4(t));
        assertEquals("v5", Tuple.v5(t));
        assertEquals("[v1, v2, v3, v4, v5]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3", "v4", "v5"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3", "v4", "v5"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M", "v4", "v5"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4M", "v5"), t.mapV4(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5M"), t.mapV5(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6"), t.append("v6"));
        assertEquals(Tuple.of("v5", "v4", "v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3v4v5", Tuple.mapping((String a, String b, String c, String d, String e) -> a + b + c + d + e).apply(t));
        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c, String d, String e) -> sb.append(a).append(b).append(c).append(d).append(e)).accept(t);
        assertEquals("v1v2v3v4v5", sb.toString());
        assertTrue(Tuple.testing((String a, String b, String c, String d, String e) -> "v5".equals(e)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c, String d, String e) -> false).test(t));
    }

    @Test
    void tuple6_operations() {
        var t = Tuple.of("v1", "v2", "v3", "v4", "v5", "v6");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("v4", Tuple.v4(t));
        assertEquals("v5", Tuple.v5(t));
        assertEquals("v6", Tuple.v6(t));
        assertEquals("[v1, v2, v3, v4, v5, v6]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3", "v4", "v5", "v6"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3", "v4", "v5", "v6"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M", "v4", "v5", "v6"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4M", "v5", "v6"), t.mapV4(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5M", "v6"), t.mapV5(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6M"), t.mapV6(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7"), t.append("v7"));
        assertEquals(Tuple.of("v6", "v5", "v4", "v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3v4v5v6", Tuple.mapping((String a, String b, String c, String d, String e, String f) -> a + b + c + d + e + f).apply(t));
        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c, String d, String e, String f) -> sb.append(a).append(b).append(c).append(d).append(e).append(f)).accept(t);
        assertEquals("v1v2v3v4v5v6", sb.toString());
        assertTrue(Tuple.testing((String a, String b, String c, String d, String e, String f) -> "v6".equals(f)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c, String d, String e, String f) -> false).test(t));
    }

    @Test
    void tuple7_operations() {
        var t = Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("v4", Tuple.v4(t));
        assertEquals("v5", Tuple.v5(t));
        assertEquals("v6", Tuple.v6(t));
        assertEquals("v7", Tuple.v7(t));
        assertEquals("[v1, v2, v3, v4, v5, v6, v7]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3", "v4", "v5", "v6", "v7"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3", "v4", "v5", "v6", "v7"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M", "v4", "v5", "v6", "v7"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4M", "v5", "v6", "v7"), t.mapV4(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5M", "v6", "v7"), t.mapV5(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6M", "v7"), t.mapV6(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7M"), t.mapV7(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8"), t.append("v8"));
        assertEquals(Tuple.of("v7", "v6", "v5", "v4", "v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3v4v5v6v7", Tuple.mapping((String a, String b, String c, String d, String e, String f, String g) -> a + b + c + d + e + f + g).apply(t));
        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c, String d, String e, String f, String g) -> sb.append(a).append(b).append(c).append(d).append(e).append(f).append(g)).accept(t);
        assertEquals("v1v2v3v4v5v6v7", sb.toString());
        assertTrue(Tuple.testing((String a, String b, String c, String d, String e, String f, String g) -> "v7".equals(g)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c, String d, String e, String f, String g) -> false).test(t));
    }

    @Test
    void tuple8_operations() {
        var t = Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8");
        assertEquals("v1", Tuple.v1(t));
        assertEquals("v2", Tuple.v2(t));
        assertEquals("v3", Tuple.v3(t));
        assertEquals("v4", Tuple.v4(t));
        assertEquals("v5", Tuple.v5(t));
        assertEquals("v6", Tuple.v6(t));
        assertEquals("v7", Tuple.v7(t));
        assertEquals("v8", Tuple.v8(t));
        assertEquals("[v1, v2, v3, v4, v5, v6, v7, v8]", t.toString());
        assertEquals(Tuple.of("v1M", "v2", "v3", "v4", "v5", "v6", "v7", "v8"), t.mapV1(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2M", "v3", "v4", "v5", "v6", "v7", "v8"), t.mapV2(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3M", "v4", "v5", "v6", "v7", "v8"), t.mapV3(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4M", "v5", "v6", "v7", "v8"), t.mapV4(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5M", "v6", "v7", "v8"), t.mapV5(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6M", "v7", "v8"), t.mapV6(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7M", "v8"), t.mapV7(v -> v + "M"));
        assertEquals(Tuple.of("v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8M"), t.mapV8(v -> v + "M"));
        assertEquals(Tuple.of("v8", "v7", "v6", "v5", "v4", "v3", "v2", "v1"), Tuple.reverse(t));

        assertEquals("v1v2v3v4v5v6v7v8", Tuple.mapping((String a, String b, String c, String d, String e, String f, String g, String h) -> a + b + c + d + e + f + g + h).apply(t));
        var sb = new StringBuilder();
        Tuple.consuming((String a, String b, String c, String d, String e, String f, String g, String h) -> sb.append(a).append(b).append(c).append(d).append(e).append(f).append(g).append(h)).accept(t);
        assertEquals("v1v2v3v4v5v6v7v8", sb.toString());
        assertTrue(Tuple.testing((String a, String b, String c, String d, String e, String f, String g, String h) -> "v8".equals(h)).test(t));
        assertFalse(Tuple.testing((String a, String b, String c, String d, String e, String f, String g, String h) -> false).test(t));
    }

    @Test
    void sealedInterface_permitsTupleRecords() {
        Tuple t = Tuple.of("hello", 42);
        assertTrue(t instanceof Tuple.Tuple2<?, ?>);
        var pair = (Tuple.Tuple2<?, ?>) t;
        assertEquals("hello", pair.v1());
        assertEquals(42, pair.v2());
    }

    @Test
    void failFast_onNullFunctionalArguments() {
        // Static adapters fail fast on construction (before any tuple is processed)
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple1.ValuesFunction<String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple2.ValuesFunction<String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple3.ValuesFunction<String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple4.ValuesFunction<String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple5.ValuesFunction<String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple6.ValuesFunction<String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple7.ValuesFunction<String, String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.mapping((Tuple.Tuple8.ValuesFunction<String, String, String, String, String, String, String, String, String>) null));

        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple1.ValuesConsumer<String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple2.ValuesConsumer<String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple3.ValuesConsumer<String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple4.ValuesConsumer<String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple5.ValuesConsumer<String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple6.ValuesConsumer<String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple7.ValuesConsumer<String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.consuming((Tuple.Tuple8.ValuesConsumer<String, String, String, String, String, String, String, String>) null));

        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple1.ValuesPredicate<String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple2.ValuesPredicate<String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple3.ValuesPredicate<String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple4.ValuesPredicate<String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple5.ValuesPredicate<String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple6.ValuesPredicate<String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple7.ValuesPredicate<String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing((Tuple.Tuple8.ValuesPredicate<String, String, String, String, String, String, String, String>) null));
        assertThrows(NullPointerException.class, () -> Tuple.testing(null, v -> true));
        assertThrows(NullPointerException.class, () -> Stream.<Tuple.Tuple1<String>>empty().filter(Tuple.testing(Tuple::v1, null)));

        // Instance methods fail fast on null
        var t3 = Tuple.of("a", "b", "c");
        assertThrows(NullPointerException.class, () -> t3.mapV1(null));
        assertThrows(NullPointerException.class, () -> t3.mapV2(null));
        assertThrows(NullPointerException.class, () -> t3.mapV3(null));
        assertThrows(NullPointerException.class, () -> t3.map(null));
        assertThrows(NullPointerException.class, () -> t3.consume(null));
        assertThrows(NullPointerException.class, () -> t3.test(null));
    }
}
