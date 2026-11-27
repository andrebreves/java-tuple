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
package com.andrebreves.tuple.usage;

import com.andrebreves.tuple.Tuple;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that external callers only ever need to import {@link Tuple}
 * and can rely on {@code var}, method references, Gatherers, and {@code record}s.
 */
class ExternalUsageTest {

    record Summary(String label, int total) {}

    @Test
    void fullWorkflowImportingOnlyTuple() {
        var pair = Tuple.of("apples", 3);
        var tripled = pair.mapV2(n -> n * 3);
        Summary summary = tripled.map(Summary::new);
        assertEquals(new Summary("apples", 9), summary);
        assertTrue(tripled.test((label, total) -> total > 5));
        var consumed = new StringBuilder();
        tripled.consume((label, total) -> consumed.append(label).append('=').append(total));
        assertEquals("apples=9", consumed.toString());

        var items = List.of("pear", "apple", "fig");
        Map<String, Integer> map = items.stream()
                .map(Tuple.attaching(String::length))
                .filter(Tuple.testing(Tuple::v2, len -> len >= 4))
                .sorted(Comparator.comparing(Tuple::v2, Comparator.reverseOrder()))
                .collect(Tuple.toMap());
        assertEquals(Map.of("apple", 5, "pear", 4), map);

        var indexed = Tuple.zipWithIndex(items.stream())
                .filter(Tuple.testing((idx, item) -> idx < 3))
                .map(Tuple::reverse)
                .collect(Tuple.toMap());
        assertEquals(Map.of("pear", 0L, "apple", 1L, "fig", 2L), indexed);

        var stats = items.stream()
                .collect(Tuple.collecting(Collectors.counting(), Collectors.summingInt(String::length)));
        assertEquals(3L, stats.v1());
        assertEquals(12, stats.v2());
    }
}
