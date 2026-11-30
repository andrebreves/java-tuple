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
 * <h2>Design Philosophy</h2>
 * <ol>
 *   <li><strong>Ephemeral, local data only</strong>:
 *       Tuples are intended strictly for transient intermediate transformations inside methods and
 *       {@link java.util.stream.Stream} pipelines. For anything long-lived, domain-meaningful, or
 *       crossing method boundaries, materialize into a Java {@code record} (e.g., via
 *       {@code Tuple.mapping(MyRecord::new)} or {@code tuple.map(MyRecord::new)}).</li>
 *   <li><strong>Single entry point ({@link com.andrebreves.tuple.Tuple})</strong>:
 *       Import and reference only {@code Tuple}. Concrete types ({@code Tuple1}–{@code Tuple8})
 *       are nested {@code record}s inside {@code public sealed interface Tuple} and are meant to
 *       stay out of sight via {@code var}, lambda type inference, and {@code Tuple::...} method
 *       references. <em>(If you ever need to write a concrete type explicitly—for instance, in a
 *       private helper signature or Java 21+ pattern matching—it is referenced as
 *       {@code Tuple.Tuple2<A, B>}.)</em></li>
 * </ol>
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
