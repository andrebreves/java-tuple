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

/**
 * A lightweight, zero-dependency, Stream-friendly Tuple library for Java 17+.
 *
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><strong>Single entry point ({@link com.andrebreves.tuple.Tuple})</strong>:
 *       Import and reference only {@code Tuple}. Concrete {@code Tuple1}–{@code Tuple8}
 *       types are nested {@code record}s intended to remain out of sight through {@code var},
 *       lambda type inference, and {@code Tuple::...} method references.</li>
 *   <li><strong>Ephemeral, local data only</strong>:
 *       Tuples are meant for transient intermediate transformations inside methods and
 *       {@link java.util.stream.Stream} pipelines. For durable or domain-meaningful data,
 *       materialize into a Java {@code record} (e.g., via {@code Tuple.mapping(MyRecord::new)}
 *       or {@code tuple.map(MyRecord::new)}).</li>
 * </ul>
 *
 * <h2>Example</h2>
 * <pre>{@code
 * record UserRanking(String name, int score, int rank) {}
 *
 * List<UserRanking> topUsers = users.stream()
 *     .map(Tuple.attaching(this::fetchScore))
 *     .map(Tuple.appending((user, score) -> computeRank(user, score)))
 *     .filter(Tuple.testing(Tuple::v3, rank -> rank <= 10))
 *     .sorted(Comparator.comparing(Tuple::v2, Comparator.reverseOrder()))
 *     .map(t -> t.mapV1(User::name))
 *     .map(Tuple.mapping(UserRanking::new))
 *     .toList();
 * }</pre>
 *
 * @see com.andrebreves.tuple.Tuple
 */
package com.andrebreves.tuple;
