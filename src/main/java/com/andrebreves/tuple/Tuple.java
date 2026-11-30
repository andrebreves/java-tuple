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

import java.util.Iterator;
import java.util.Map;
import static java.util.Objects.requireNonNull;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.BaseStream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A lightweight, immutable, Stream-friendly Tuple of 1 to 8 values.
 *
 * <p>Designed as a single entry point for transient, local data transformations
 * inside methods and Stream pipelines (paired with {@code var} and method references).
 * For durable or domain-meaningful data, materialize into a Java {@code record}
 * (for example, via {@code Tuple.mapping(MyRecord::new)}).
 *
 * @author Andre Breves
 */
public sealed interface Tuple {

    // -------------------------------------------------------------------------
    // Nested Tuple Records (Tuple1 .. Tuple8)
    // -------------------------------------------------------------------------

    /**
     * A Tuple that holds 1 value.
     *
     * @param <T1> type of the 1st value
     * @param v1   the 1st value
     */
    record Tuple1<T1>(T1 v1) implements Tuple {

        /** Functional interface that consumes the value of a {@link Tuple1}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1> {
            /** Performs this operation on the tuple value. */
            void accept(T1 v1);
        }

        /** Functional interface that maps the value of a {@link Tuple1} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, R> {
            /** Applies this function to the tuple value. */
            R apply(T1 v1);
        }

        /** Functional interface that tests the value of a {@link Tuple1}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1> {
            /** Evaluates this predicate on the tuple value. */
            boolean test(T1 v1);
        }

        @Override
        public String toString() {
            return "[" + v1 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple1<R> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple1<>(requireNonNull(mapper, "mapper").apply(v1));
        }

        /** Returns a {@link Tuple2} containing the value of this Tuple and the appended value. */
        public <T2> Tuple2<T1, T2> append(T2 v2) {
            return new Tuple2<>(v1, v2);
        }

        /** Returns this Tuple (reversing a 1-element tuple is an identity operation). */
        public Tuple1<T1> reverse() {
            return this;
        }

        /** Maps the value of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1> consumer) {
            requireNonNull(consumer, "consumer").accept(v1);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1> predicate) {
            return requireNonNull(predicate, "predicate").test(v1);
        }
    }

    /**
     * A Tuple that holds 2 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     */
    record Tuple2<T1, T2>(T1 v1, T2 v2) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple2}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2);
        }

        /** Functional interface that maps the values of a {@link Tuple2} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2);
        }

        /** Functional interface that tests the values of a {@link Tuple2}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple2<R, T2> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple2<>(requireNonNull(mapper, "mapper").apply(v1), v2);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple2<T1, R> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple2<>(v1, requireNonNull(mapper, "mapper").apply(v2));
        }

        /** Returns a {@link Tuple3} containing the values of this Tuple and the appended value. */
        public <T3> Tuple3<T1, T2, T3> append(T3 v3) {
            return new Tuple3<>(v1, v2, v3);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple2<T2, T1> reverse() {
            return new Tuple2<>(v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2);
        }
    }

    /**
     * A Tuple that holds 3 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     */
    record Tuple3<T1, T2, T3>(T1 v1, T2 v2, T3 v3) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple3}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3);
        }

        /** Functional interface that maps the values of a {@link Tuple3} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3);
        }

        /** Functional interface that tests the values of a {@link Tuple3}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple3<R, T2, T3> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple3<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple3<T1, R, T3> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple3<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple3<T1, T2, R> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple3<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3));
        }

        /** Returns a {@link Tuple4} containing the values of this Tuple and the appended value. */
        public <T4> Tuple4<T1, T2, T3, T4> append(T4 v4) {
            return new Tuple4<>(v1, v2, v3, v4);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple3<T3, T2, T1> reverse() {
            return new Tuple3<>(v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3);
        }
    }

    /**
     * A Tuple that holds 4 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param <T4> type of the 4th value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     * @param v4   the 4th value
     */
    record Tuple4<T1, T2, T3, T4>(T1 v1, T2 v2, T3 v3, T4 v4) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple4}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3, T4> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3, T4 v4);
        }

        /** Functional interface that maps the values of a {@link Tuple4} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, T4, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3, T4 v4);
        }

        /** Functional interface that tests the values of a {@link Tuple4}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3, T4> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3, T4 v4);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + ", " + v4 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple4<R, T2, T3, T4> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple4<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3, v4);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple4<T1, R, T3, T4> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple4<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3, v4);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple4<T1, T2, R, T4> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple4<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3), v4);
        }

        /** Returns a Tuple mapping the 4th value using the given mapper function. */
        public <R> Tuple4<T1, T2, T3, R> mapV4(Function<? super T4, ? extends R> mapper) {
            return new Tuple4<>(v1, v2, v3, requireNonNull(mapper, "mapper").apply(v4));
        }

        /** Returns a {@link Tuple5} containing the values of this Tuple and the appended value. */
        public <T5> Tuple5<T1, T2, T3, T4, T5> append(T5 v5) {
            return new Tuple5<>(v1, v2, v3, v4, v5);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple4<T4, T3, T2, T1> reverse() {
            return new Tuple4<>(v4, v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3, v4);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3, v4);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3, v4);
        }
    }

    /**
     * A Tuple that holds 5 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param <T4> type of the 4th value
     * @param <T5> type of the 5th value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     * @param v4   the 4th value
     * @param v5   the 5th value
     */
    record Tuple5<T1, T2, T3, T4, T5>(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple5}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3, T4, T5> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5);
        }

        /** Functional interface that maps the values of a {@link Tuple5} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, T4, T5, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5);
        }

        /** Functional interface that tests the values of a {@link Tuple5}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3, T4, T5> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + ", " + v4 + ", " + v5 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple5<R, T2, T3, T4, T5> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple5<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3, v4, v5);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple5<T1, R, T3, T4, T5> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple5<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3, v4, v5);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple5<T1, T2, R, T4, T5> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple5<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3), v4, v5);
        }

        /** Returns a Tuple mapping the 4th value using the given mapper function. */
        public <R> Tuple5<T1, T2, T3, R, T5> mapV4(Function<? super T4, ? extends R> mapper) {
            return new Tuple5<>(v1, v2, v3, requireNonNull(mapper, "mapper").apply(v4), v5);
        }

        /** Returns a Tuple mapping the 5th value using the given mapper function. */
        public <R> Tuple5<T1, T2, T3, T4, R> mapV5(Function<? super T5, ? extends R> mapper) {
            return new Tuple5<>(v1, v2, v3, v4, requireNonNull(mapper, "mapper").apply(v5));
        }

        /** Returns a {@link Tuple6} containing the values of this Tuple and the appended value. */
        public <T6> Tuple6<T1, T2, T3, T4, T5, T6> append(T6 v6) {
            return new Tuple6<>(v1, v2, v3, v4, v5, v6);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple5<T5, T4, T3, T2, T1> reverse() {
            return new Tuple5<>(v5, v4, v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3, v4, v5);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3, v4, v5);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3, v4, v5);
        }
    }

    /**
     * A Tuple that holds 6 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param <T4> type of the 4th value
     * @param <T5> type of the 5th value
     * @param <T6> type of the 6th value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     * @param v4   the 4th value
     * @param v5   the 5th value
     * @param v6   the 6th value
     */
    record Tuple6<T1, T2, T3, T4, T5, T6>(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple6}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3, T4, T5, T6> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6);
        }

        /** Functional interface that maps the values of a {@link Tuple6} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, T4, T5, T6, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6);
        }

        /** Functional interface that tests the values of a {@link Tuple6}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3, T4, T5, T6> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + ", " + v4 + ", " + v5 + ", " + v6 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple6<R, T2, T3, T4, T5, T6> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple6<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3, v4, v5, v6);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple6<T1, R, T3, T4, T5, T6> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple6<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3, v4, v5, v6);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple6<T1, T2, R, T4, T5, T6> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple6<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3), v4, v5, v6);
        }

        /** Returns a Tuple mapping the 4th value using the given mapper function. */
        public <R> Tuple6<T1, T2, T3, R, T5, T6> mapV4(Function<? super T4, ? extends R> mapper) {
            return new Tuple6<>(v1, v2, v3, requireNonNull(mapper, "mapper").apply(v4), v5, v6);
        }

        /** Returns a Tuple mapping the 5th value using the given mapper function. */
        public <R> Tuple6<T1, T2, T3, T4, R, T6> mapV5(Function<? super T5, ? extends R> mapper) {
            return new Tuple6<>(v1, v2, v3, v4, requireNonNull(mapper, "mapper").apply(v5), v6);
        }

        /** Returns a Tuple mapping the 6th value using the given mapper function. */
        public <R> Tuple6<T1, T2, T3, T4, T5, R> mapV6(Function<? super T6, ? extends R> mapper) {
            return new Tuple6<>(v1, v2, v3, v4, v5, requireNonNull(mapper, "mapper").apply(v6));
        }

        /** Returns a {@link Tuple7} containing the values of this Tuple and the appended value. */
        public <T7> Tuple7<T1, T2, T3, T4, T5, T6, T7> append(T7 v7) {
            return new Tuple7<>(v1, v2, v3, v4, v5, v6, v7);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple6<T6, T5, T4, T3, T2, T1> reverse() {
            return new Tuple6<>(v6, v5, v4, v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3, v4, v5, v6);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3, v4, v5, v6);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3, v4, v5, v6);
        }
    }

    /**
     * A Tuple that holds 7 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param <T4> type of the 4th value
     * @param <T5> type of the 5th value
     * @param <T6> type of the 6th value
     * @param <T7> type of the 7th value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     * @param v4   the 4th value
     * @param v5   the 5th value
     * @param v6   the 6th value
     * @param v7   the 7th value
     */
    record Tuple7<T1, T2, T3, T4, T5, T6, T7>(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple7}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3, T4, T5, T6, T7> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7);
        }

        /** Functional interface that maps the values of a {@link Tuple7} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, T4, T5, T6, T7, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7);
        }

        /** Functional interface that tests the values of a {@link Tuple7}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3, T4, T5, T6, T7> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + ", " + v4 + ", " + v5 + ", " + v6 + ", " + v7 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple7<R, T2, T3, T4, T5, T6, T7> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple7<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3, v4, v5, v6, v7);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple7<T1, R, T3, T4, T5, T6, T7> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple7<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3, v4, v5, v6, v7);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple7<T1, T2, R, T4, T5, T6, T7> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple7<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3), v4, v5, v6, v7);
        }

        /** Returns a Tuple mapping the 4th value using the given mapper function. */
        public <R> Tuple7<T1, T2, T3, R, T5, T6, T7> mapV4(Function<? super T4, ? extends R> mapper) {
            return new Tuple7<>(v1, v2, v3, requireNonNull(mapper, "mapper").apply(v4), v5, v6, v7);
        }

        /** Returns a Tuple mapping the 5th value using the given mapper function. */
        public <R> Tuple7<T1, T2, T3, T4, R, T6, T7> mapV5(Function<? super T5, ? extends R> mapper) {
            return new Tuple7<>(v1, v2, v3, v4, requireNonNull(mapper, "mapper").apply(v5), v6, v7);
        }

        /** Returns a Tuple mapping the 6th value using the given mapper function. */
        public <R> Tuple7<T1, T2, T3, T4, T5, R, T7> mapV6(Function<? super T6, ? extends R> mapper) {
            return new Tuple7<>(v1, v2, v3, v4, v5, requireNonNull(mapper, "mapper").apply(v6), v7);
        }

        /** Returns a Tuple mapping the 7th value using the given mapper function. */
        public <R> Tuple7<T1, T2, T3, T4, T5, T6, R> mapV7(Function<? super T7, ? extends R> mapper) {
            return new Tuple7<>(v1, v2, v3, v4, v5, v6, requireNonNull(mapper, "mapper").apply(v7));
        }

        /** Returns a {@link Tuple8} containing the values of this Tuple and the appended value. */
        public <T8> Tuple8<T1, T2, T3, T4, T5, T6, T7, T8> append(T8 v8) {
            return new Tuple8<>(v1, v2, v3, v4, v5, v6, v7, v8);
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple7<T7, T6, T5, T4, T3, T2, T1> reverse() {
            return new Tuple7<>(v7, v6, v5, v4, v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3, v4, v5, v6, v7);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3, v4, v5, v6, v7);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3, v4, v5, v6, v7);
        }
    }

    /**
     * A Tuple that holds 8 values.
     *
     * @param <T1> type of the 1st value
     * @param <T2> type of the 2nd value
     * @param <T3> type of the 3rd value
     * @param <T4> type of the 4th value
     * @param <T5> type of the 5th value
     * @param <T6> type of the 6th value
     * @param <T7> type of the 7th value
     * @param <T8> type of the 8th value
     * @param v1   the 1st value
     * @param v2   the 2nd value
     * @param v3   the 3rd value
     * @param v4   the 4th value
     * @param v5   the 5th value
     * @param v6   the 6th value
     * @param v7   the 7th value
     * @param v8   the 8th value
     */
    record Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7, T8 v8) implements Tuple {

        /** Functional interface that consumes the values of a {@link Tuple8}. */
        @FunctionalInterface
        public interface ValuesConsumer<T1, T2, T3, T4, T5, T6, T7, T8> {
            /** Performs this operation on the tuple values. */
            void accept(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7, T8 v8);
        }

        /** Functional interface that maps the values of a {@link Tuple8} to a result. */
        @FunctionalInterface
        public interface ValuesFunction<T1, T2, T3, T4, T5, T6, T7, T8, R> {
            /** Applies this function to the tuple values. */
            R apply(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7, T8 v8);
        }

        /** Functional interface that tests the values of a {@link Tuple8}. */
        @FunctionalInterface
        public interface ValuesPredicate<T1, T2, T3, T4, T5, T6, T7, T8> {
            /** Evaluates this predicate on the tuple values. */
            boolean test(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7, T8 v8);
        }

        @Override
        public String toString() {
            return "[" + v1 + ", " + v2 + ", " + v3 + ", " + v4 + ", " + v5 + ", " + v6 + ", " + v7 + ", " + v8 + "]";
        }

        /** Returns a Tuple mapping the 1st value using the given mapper function. */
        public <R> Tuple8<R, T2, T3, T4, T5, T6, T7, T8> mapV1(Function<? super T1, ? extends R> mapper) {
            return new Tuple8<>(requireNonNull(mapper, "mapper").apply(v1), v2, v3, v4, v5, v6, v7, v8);
        }

        /** Returns a Tuple mapping the 2nd value using the given mapper function. */
        public <R> Tuple8<T1, R, T3, T4, T5, T6, T7, T8> mapV2(Function<? super T2, ? extends R> mapper) {
            return new Tuple8<>(v1, requireNonNull(mapper, "mapper").apply(v2), v3, v4, v5, v6, v7, v8);
        }

        /** Returns a Tuple mapping the 3rd value using the given mapper function. */
        public <R> Tuple8<T1, T2, R, T4, T5, T6, T7, T8> mapV3(Function<? super T3, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, requireNonNull(mapper, "mapper").apply(v3), v4, v5, v6, v7, v8);
        }

        /** Returns a Tuple mapping the 4th value using the given mapper function. */
        public <R> Tuple8<T1, T2, T3, R, T5, T6, T7, T8> mapV4(Function<? super T4, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, v3, requireNonNull(mapper, "mapper").apply(v4), v5, v6, v7, v8);
        }

        /** Returns a Tuple mapping the 5th value using the given mapper function. */
        public <R> Tuple8<T1, T2, T3, T4, R, T6, T7, T8> mapV5(Function<? super T5, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, v3, v4, requireNonNull(mapper, "mapper").apply(v5), v6, v7, v8);
        }

        /** Returns a Tuple mapping the 6th value using the given mapper function. */
        public <R> Tuple8<T1, T2, T3, T4, T5, R, T7, T8> mapV6(Function<? super T6, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, v3, v4, v5, requireNonNull(mapper, "mapper").apply(v6), v7, v8);
        }

        /** Returns a Tuple mapping the 7th value using the given mapper function. */
        public <R> Tuple8<T1, T2, T3, T4, T5, T6, R, T8> mapV7(Function<? super T7, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, v3, v4, v5, v6, requireNonNull(mapper, "mapper").apply(v7), v8);
        }

        /** Returns a Tuple mapping the 8th value using the given mapper function. */
        public <R> Tuple8<T1, T2, T3, T4, T5, T6, T7, R> mapV8(Function<? super T8, ? extends R> mapper) {
            return new Tuple8<>(v1, v2, v3, v4, v5, v6, v7, requireNonNull(mapper, "mapper").apply(v8));
        }

        /** Returns a Tuple with the values in reversed order. */
        public Tuple8<T8, T7, T6, T5, T4, T3, T2, T1> reverse() {
            return new Tuple8<>(v8, v7, v6, v5, v4, v3, v2, v1);
        }

        /** Maps the values of this Tuple using the given function. */
        public <R> R map(ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? extends R> function) {
            return requireNonNull(function, "function").apply(v1, v2, v3, v4, v5, v6, v7, v8);
        }

        /** Consumes the value(s) of this Tuple using the given consumer. */
        public void consume(ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8> consumer) {
            requireNonNull(consumer, "consumer").accept(v1, v2, v3, v4, v5, v6, v7, v8);
        }

        /** Tests the value(s) of this Tuple using the given predicate. */
        public boolean test(ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8> predicate) {
            return requireNonNull(predicate, "predicate").test(v1, v2, v3, v4, v5, v6, v7, v8);
        }
    }

    // -------------------------------------------------------------------------
    // Creation & Projection
    // -------------------------------------------------------------------------

    /** Returns a Tuple that holds 1 value. */
    static <T1> Tuple1<T1> of(T1 v1) {
        return new Tuple1<>(v1);
    }

    /** Returns a Tuple that holds 2 values. */
    static <T1, T2> Tuple2<T1, T2> of(T1 v1, T2 v2) {
        return new Tuple2<>(v1, v2);
    }

    /** Returns a Tuple that holds 3 values. */
    static <T1, T2, T3> Tuple3<T1, T2, T3> of(T1 v1, T2 v2, T3 v3) {
        return new Tuple3<>(v1, v2, v3);
    }

    /** Returns a Tuple that holds 4 values. */
    static <T1, T2, T3, T4> Tuple4<T1, T2, T3, T4> of(T1 v1, T2 v2, T3 v3, T4 v4) {
        return new Tuple4<>(v1, v2, v3, v4);
    }

    /** Returns a Tuple that holds 5 values. */
    static <T1, T2, T3, T4, T5> Tuple5<T1, T2, T3, T4, T5> of(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5) {
        return new Tuple5<>(v1, v2, v3, v4, v5);
    }

    /** Returns a Tuple that holds 6 values. */
    static <T1, T2, T3, T4, T5, T6> Tuple6<T1, T2, T3, T4, T5, T6> of(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6) {
        return new Tuple6<>(v1, v2, v3, v4, v5, v6);
    }

    /** Returns a Tuple that holds 7 values. */
    static <T1, T2, T3, T4, T5, T6, T7> Tuple7<T1, T2, T3, T4, T5, T6, T7> of(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7) {
        return new Tuple7<>(v1, v2, v3, v4, v5, v6, v7);
    }

    /** Returns a Tuple that holds 8 values. */
    static <T1, T2, T3, T4, T5, T6, T7, T8> Tuple8<T1, T2, T3, T4, T5, T6, T7, T8> of(T1 v1, T2 v2, T3 v3, T4 v4, T5 v5, T6 v6, T7 v7, T8 v8) {
        return new Tuple8<>(v1, v2, v3, v4, v5, v6, v7, v8);
    }

    /** Converts a {@link Map.Entry} into a {@link Tuple2} of its key and value. */
    static <T1, T2> Tuple2<T1, T2> from(Map.Entry<T1, T2> entry) {
        return new Tuple2<>(requireNonNull(entry, "entry").getKey(), entry.getValue());
    }

    /** Returns a function that attaches the value computed by {@code mapper} to each input element. */
    static <T1, T2> Function<T1, Tuple2<T1, T2>> attaching(Function<? super T1, ? extends T2> mapper) {
        requireNonNull(mapper, "mapper");
        return v1 -> new Tuple2<>(v1, mapper.apply(v1));
    }

    /** Returns a function that attaches every element produced by {@code mapper} to each input element. */
    static <T1, T2> Function<T1, Stream<Tuple2<T1, T2>>> flatAttaching(
            Function<? super T1, ? extends Stream<? extends T2>> mapper) {
        requireNonNull(mapper, "mapper");
        return v1 -> safeMap(mapper.apply(v1), v2 -> new Tuple2<>(v1, v2));
    }

    /** Returns a function that projects an input element into a {@link Tuple1}. */
    static <T, T1> Function<T, Tuple1<T1>> projecting(
            Function<? super T, ? extends T1> f1) {
        requireNonNull(f1, "f1");
        return t -> new Tuple1<>(f1.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple2}. */
    static <T, T1, T2> Function<T, Tuple2<T1, T2>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        return t -> new Tuple2<>(f1.apply(t), f2.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple3}. */
    static <T, T1, T2, T3> Function<T, Tuple3<T1, T2, T3>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        return t -> new Tuple3<>(f1.apply(t), f2.apply(t), f3.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple4}. */
    static <T, T1, T2, T3, T4> Function<T, Tuple4<T1, T2, T3, T4>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3,
            Function<? super T, ? extends T4> f4) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        requireNonNull(f4, "f4");
        return t -> new Tuple4<>(f1.apply(t), f2.apply(t), f3.apply(t), f4.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple5}. */
    static <T, T1, T2, T3, T4, T5> Function<T, Tuple5<T1, T2, T3, T4, T5>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3,
            Function<? super T, ? extends T4> f4,
            Function<? super T, ? extends T5> f5) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        requireNonNull(f4, "f4");
        requireNonNull(f5, "f5");
        return t -> new Tuple5<>(f1.apply(t), f2.apply(t), f3.apply(t), f4.apply(t), f5.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple6}. */
    static <T, T1, T2, T3, T4, T5, T6> Function<T, Tuple6<T1, T2, T3, T4, T5, T6>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3,
            Function<? super T, ? extends T4> f4,
            Function<? super T, ? extends T5> f5,
            Function<? super T, ? extends T6> f6) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        requireNonNull(f4, "f4");
        requireNonNull(f5, "f5");
        requireNonNull(f6, "f6");
        return t -> new Tuple6<>(f1.apply(t), f2.apply(t), f3.apply(t), f4.apply(t), f5.apply(t), f6.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple7}. */
    static <T, T1, T2, T3, T4, T5, T6, T7> Function<T, Tuple7<T1, T2, T3, T4, T5, T6, T7>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3,
            Function<? super T, ? extends T4> f4,
            Function<? super T, ? extends T5> f5,
            Function<? super T, ? extends T6> f6,
            Function<? super T, ? extends T7> f7) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        requireNonNull(f4, "f4");
        requireNonNull(f5, "f5");
        requireNonNull(f6, "f6");
        requireNonNull(f7, "f7");
        return t -> new Tuple7<>(f1.apply(t), f2.apply(t), f3.apply(t), f4.apply(t), f5.apply(t), f6.apply(t), f7.apply(t));
    }

    /** Returns a function that projects an input element into a {@link Tuple8}. */
    static <T, T1, T2, T3, T4, T5, T6, T7, T8> Function<T, Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>> projecting(
            Function<? super T, ? extends T1> f1,
            Function<? super T, ? extends T2> f2,
            Function<? super T, ? extends T3> f3,
            Function<? super T, ? extends T4> f4,
            Function<? super T, ? extends T5> f5,
            Function<? super T, ? extends T6> f6,
            Function<? super T, ? extends T7> f7,
            Function<? super T, ? extends T8> f8) {
        requireNonNull(f1, "f1");
        requireNonNull(f2, "f2");
        requireNonNull(f3, "f3");
        requireNonNull(f4, "f4");
        requireNonNull(f5, "f5");
        requireNonNull(f6, "f6");
        requireNonNull(f7, "f7");
        requireNonNull(f8, "f8");
        return t -> new Tuple8<>(f1.apply(t), f2.apply(t), f3.apply(t), f4.apply(t), f5.apply(t), f6.apply(t), f7.apply(t), f8.apply(t));
    }

    // -------------------------------------------------------------------------
    // Positional Accessors (Tuple::v1 .. Tuple::v8)
    // -------------------------------------------------------------------------

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple1<T1> tuple) { return tuple.v1(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple2<T1, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple2<?, T2> tuple) { return tuple.v2(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple3<T1, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple3<?, T2, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple3<?, ?, T3> tuple) { return tuple.v3(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple4<T1, ?, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple4<?, T2, ?, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple4<?, ?, T3, ?> tuple) { return tuple.v3(); }
    /** Returns the 4th value of the Tuple. */
    static <T4> T4 v4(Tuple4<?, ?, ?, T4> tuple) { return tuple.v4(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple5<T1, ?, ?, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple5<?, T2, ?, ?, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple5<?, ?, T3, ?, ?> tuple) { return tuple.v3(); }
    /** Returns the 4th value of the Tuple. */
    static <T4> T4 v4(Tuple5<?, ?, ?, T4, ?> tuple) { return tuple.v4(); }
    /** Returns the 5th value of the Tuple. */
    static <T5> T5 v5(Tuple5<?, ?, ?, ?, T5> tuple) { return tuple.v5(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple6<T1, ?, ?, ?, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple6<?, T2, ?, ?, ?, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple6<?, ?, T3, ?, ?, ?> tuple) { return tuple.v3(); }
    /** Returns the 4th value of the Tuple. */
    static <T4> T4 v4(Tuple6<?, ?, ?, T4, ?, ?> tuple) { return tuple.v4(); }
    /** Returns the 5th value of the Tuple. */
    static <T5> T5 v5(Tuple6<?, ?, ?, ?, T5, ?> tuple) { return tuple.v5(); }
    /** Returns the 6th value of the Tuple. */
    static <T6> T6 v6(Tuple6<?, ?, ?, ?, ?, T6> tuple) { return tuple.v6(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple7<T1, ?, ?, ?, ?, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple7<?, T2, ?, ?, ?, ?, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple7<?, ?, T3, ?, ?, ?, ?> tuple) { return tuple.v3(); }
    /** Returns the 4th value of the Tuple. */
    static <T4> T4 v4(Tuple7<?, ?, ?, T4, ?, ?, ?> tuple) { return tuple.v4(); }
    /** Returns the 5th value of the Tuple. */
    static <T5> T5 v5(Tuple7<?, ?, ?, ?, T5, ?, ?> tuple) { return tuple.v5(); }
    /** Returns the 6th value of the Tuple. */
    static <T6> T6 v6(Tuple7<?, ?, ?, ?, ?, T6, ?> tuple) { return tuple.v6(); }
    /** Returns the 7th value of the Tuple. */
    static <T7> T7 v7(Tuple7<?, ?, ?, ?, ?, ?, T7> tuple) { return tuple.v7(); }

    /** Returns the 1st value of the Tuple. */
    static <T1> T1 v1(Tuple8<T1, ?, ?, ?, ?, ?, ?, ?> tuple) { return tuple.v1(); }
    /** Returns the 2nd value of the Tuple. */
    static <T2> T2 v2(Tuple8<?, T2, ?, ?, ?, ?, ?, ?> tuple) { return tuple.v2(); }
    /** Returns the 3rd value of the Tuple. */
    static <T3> T3 v3(Tuple8<?, ?, T3, ?, ?, ?, ?, ?> tuple) { return tuple.v3(); }
    /** Returns the 4th value of the Tuple. */
    static <T4> T4 v4(Tuple8<?, ?, ?, T4, ?, ?, ?, ?> tuple) { return tuple.v4(); }
    /** Returns the 5th value of the Tuple. */
    static <T5> T5 v5(Tuple8<?, ?, ?, ?, T5, ?, ?, ?> tuple) { return tuple.v5(); }
    /** Returns the 6th value of the Tuple. */
    static <T6> T6 v6(Tuple8<?, ?, ?, ?, ?, T6, ?, ?> tuple) { return tuple.v6(); }
    /** Returns the 7th value of the Tuple. */
    static <T7> T7 v7(Tuple8<?, ?, ?, ?, ?, ?, T7, ?> tuple) { return tuple.v7(); }
    /** Returns the 8th value of the Tuple. */
    static <T8> T8 v8(Tuple8<?, ?, ?, ?, ?, ?, ?, T8> tuple) { return tuple.v8(); }

    // -------------------------------------------------------------------------
    // Reversal (Tuple::reverse)
    // -------------------------------------------------------------------------

    /** Returns the Tuple with its values in reversed order. */
    static <T1> Tuple1<T1> reverse(Tuple1<T1> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2> Tuple2<T2, T1> reverse(Tuple2<T1, T2> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3> Tuple3<T3, T2, T1> reverse(Tuple3<T1, T2, T3> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3, T4> Tuple4<T4, T3, T2, T1> reverse(Tuple4<T1, T2, T3, T4> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3, T4, T5> Tuple5<T5, T4, T3, T2, T1> reverse(Tuple5<T1, T2, T3, T4, T5> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3, T4, T5, T6> Tuple6<T6, T5, T4, T3, T2, T1> reverse(Tuple6<T1, T2, T3, T4, T5, T6> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3, T4, T5, T6, T7> Tuple7<T7, T6, T5, T4, T3, T2, T1> reverse(Tuple7<T1, T2, T3, T4, T5, T6, T7> tuple) {
        return tuple.reverse();
    }

    /** Returns the Tuple with its values in reversed order. */
    static <T1, T2, T3, T4, T5, T6, T7, T8> Tuple8<T8, T7, T6, T5, T4, T3, T2, T1> reverse(Tuple8<T1, T2, T3, T4, T5, T6, T7, T8> tuple) {
        return tuple.reverse();
    }

    // -------------------------------------------------------------------------
    // Stream Operators: consuming, mapping, testing
    // -------------------------------------------------------------------------

    /** Returns a Consumer that consumes the value of a {@link Tuple1}. */
    static <T1> Consumer<Tuple1<T1>> consuming(Tuple1.ValuesConsumer<? super T1> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple2}. */
    static <T1, T2> Consumer<Tuple2<T1, T2>> consuming(Tuple2.ValuesConsumer<? super T1, ? super T2> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple3}. */
    static <T1, T2, T3> Consumer<Tuple3<T1, T2, T3>> consuming(Tuple3.ValuesConsumer<? super T1, ? super T2, ? super T3> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple4}. */
    static <T1, T2, T3, T4> Consumer<Tuple4<T1, T2, T3, T4>> consuming(Tuple4.ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple5}. */
    static <T1, T2, T3, T4, T5> Consumer<Tuple5<T1, T2, T3, T4, T5>> consuming(Tuple5.ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple6}. */
    static <T1, T2, T3, T4, T5, T6> Consumer<Tuple6<T1, T2, T3, T4, T5, T6>> consuming(Tuple6.ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple7}. */
    static <T1, T2, T3, T4, T5, T6, T7> Consumer<Tuple7<T1, T2, T3, T4, T5, T6, T7>> consuming(Tuple7.ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Consumer that consumes the values of a {@link Tuple8}. */
    static <T1, T2, T3, T4, T5, T6, T7, T8> Consumer<Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>> consuming(Tuple8.ValuesConsumer<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8> consumer) {
        requireNonNull(consumer, "consumer");
        return tuple -> tuple.consume(consumer);
    }

    /** Returns a Function that maps the value of a {@link Tuple1}. */
    static <T1, R> Function<Tuple1<T1>, R> mapping(Tuple1.ValuesFunction<? super T1, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple2}. */
    static <T1, T2, R> Function<Tuple2<T1, T2>, R> mapping(Tuple2.ValuesFunction<? super T1, ? super T2, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple3}. */
    static <T1, T2, T3, R> Function<Tuple3<T1, T2, T3>, R> mapping(Tuple3.ValuesFunction<? super T1, ? super T2, ? super T3, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple4}. */
    static <T1, T2, T3, T4, R> Function<Tuple4<T1, T2, T3, T4>, R> mapping(Tuple4.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple5}. */
    static <T1, T2, T3, T4, T5, R> Function<Tuple5<T1, T2, T3, T4, T5>, R> mapping(Tuple5.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple6}. */
    static <T1, T2, T3, T4, T5, T6, R> Function<Tuple6<T1, T2, T3, T4, T5, T6>, R> mapping(Tuple6.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple7}. */
    static <T1, T2, T3, T4, T5, T6, T7, R> Function<Tuple7<T1, T2, T3, T4, T5, T6, T7>, R> mapping(Tuple7.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Function that maps the values of a {@link Tuple8}. */
    static <T1, T2, T3, T4, T5, T6, T7, T8, R> Function<Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>, R> mapping(Tuple8.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.map(function);
    }

    /** Returns a Predicate that tests the value of a {@link Tuple1}. */
    static <T1> Predicate<Tuple1<T1>> testing(Tuple1.ValuesPredicate<? super T1> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple2}. */
    static <T1, T2> Predicate<Tuple2<T1, T2>> testing(Tuple2.ValuesPredicate<? super T1, ? super T2> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple3}. */
    static <T1, T2, T3> Predicate<Tuple3<T1, T2, T3>> testing(Tuple3.ValuesPredicate<? super T1, ? super T2, ? super T3> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple4}. */
    static <T1, T2, T3, T4> Predicate<Tuple4<T1, T2, T3, T4>> testing(Tuple4.ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple5}. */
    static <T1, T2, T3, T4, T5> Predicate<Tuple5<T1, T2, T3, T4, T5>> testing(Tuple5.ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple6}. */
    static <T1, T2, T3, T4, T5, T6> Predicate<Tuple6<T1, T2, T3, T4, T5, T6>> testing(Tuple6.ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple7}. */
    static <T1, T2, T3, T4, T5, T6, T7> Predicate<Tuple7<T1, T2, T3, T4, T5, T6, T7>> testing(Tuple7.ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that tests the values of a {@link Tuple8}. */
    static <T1, T2, T3, T4, T5, T6, T7, T8> Predicate<Tuple8<T1, T2, T3, T4, T5, T6, T7, T8>> testing(Tuple8.ValuesPredicate<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8> predicate) {
        requireNonNull(predicate, "predicate");
        return tuple -> tuple.test(predicate);
    }

    /** Returns a Predicate that extracts a value from a Tuple (e.g. via {@code Tuple::v2}) and tests it with {@code predicate}. */
    static <T extends Tuple, V> Predicate<T> testing(Function<? super T, ? extends V> extractor, Predicate<? super V> predicate) {
        requireNonNull(extractor, "extractor");
        requireNonNull(predicate, "predicate");
        return t -> predicate.test(extractor.apply(t));
    }

    // -------------------------------------------------------------------------
    // Stream Operators: appending, flatAppending
    // -------------------------------------------------------------------------

    /** Returns a Function that computes a new value from a {@link Tuple1} and appends it. */
    static <T1, R> Function<Tuple1<T1>, Tuple2<T1, R>> appending(Tuple1.ValuesFunction<? super T1, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple2} and appends it. */
    static <T1, T2, R> Function<Tuple2<T1, T2>, Tuple3<T1, T2, R>> appending(Tuple2.ValuesFunction<? super T1, ? super T2, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple3} and appends it. */
    static <T1, T2, T3, R> Function<Tuple3<T1, T2, T3>, Tuple4<T1, T2, T3, R>> appending(Tuple3.ValuesFunction<? super T1, ? super T2, ? super T3, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple4} and appends it. */
    static <T1, T2, T3, T4, R> Function<Tuple4<T1, T2, T3, T4>, Tuple5<T1, T2, T3, T4, R>> appending(Tuple4.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple5} and appends it. */
    static <T1, T2, T3, T4, T5, R> Function<Tuple5<T1, T2, T3, T4, T5>, Tuple6<T1, T2, T3, T4, T5, R>> appending(Tuple5.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple6} and appends it. */
    static <T1, T2, T3, T4, T5, T6, R> Function<Tuple6<T1, T2, T3, T4, T5, T6>, Tuple7<T1, T2, T3, T4, T5, T6, R>> appending(Tuple6.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a new value from a {@link Tuple7} and appends it. */
    static <T1, T2, T3, T4, T5, T6, T7, R> Function<Tuple7<T1, T2, T3, T4, T5, T6, T7>, Tuple8<T1, T2, T3, T4, T5, T6, T7, R>> appending(Tuple7.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends R> function) {
        requireNonNull(function, "function");
        return tuple -> tuple.append(tuple.map(function));
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple1} and appends each element. */
    static <T1, R> Function<Tuple1<T1>, Stream<Tuple2<T1, R>>> flatAppending(
            Tuple1.ValuesFunction<? super T1, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple2} and appends each element. */
    static <T1, T2, R> Function<Tuple2<T1, T2>, Stream<Tuple3<T1, T2, R>>> flatAppending(
            Tuple2.ValuesFunction<? super T1, ? super T2, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple3} and appends each element. */
    static <T1, T2, T3, R> Function<Tuple3<T1, T2, T3>, Stream<Tuple4<T1, T2, T3, R>>> flatAppending(
            Tuple3.ValuesFunction<? super T1, ? super T2, ? super T3, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple4} and appends each element. */
    static <T1, T2, T3, T4, R> Function<Tuple4<T1, T2, T3, T4>, Stream<Tuple5<T1, T2, T3, T4, R>>> flatAppending(
            Tuple4.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple5} and appends each element. */
    static <T1, T2, T3, T4, T5, R> Function<Tuple5<T1, T2, T3, T4, T5>, Stream<Tuple6<T1, T2, T3, T4, T5, R>>> flatAppending(
            Tuple5.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple6} and appends each element. */
    static <T1, T2, T3, T4, T5, T6, R> Function<Tuple6<T1, T2, T3, T4, T5, T6>, Stream<Tuple7<T1, T2, T3, T4, T5, T6, R>>> flatAppending(
            Tuple6.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    /** Returns a Function that computes a Stream of values from a {@link Tuple7} and appends each element. */
    static <T1, T2, T3, T4, T5, T6, T7, R> Function<Tuple7<T1, T2, T3, T4, T5, T6, T7>, Stream<Tuple8<T1, T2, T3, T4, T5, T6, T7, R>>> flatAppending(
            Tuple7.ValuesFunction<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends Stream<? extends R>> function) {
        requireNonNull(function, "function");
        return tuple -> safeMap(tuple.map(function), tuple::append);
    }

    // -------------------------------------------------------------------------
    // Stream Utilities: zipWithIndex, pairwise
    // -------------------------------------------------------------------------

    /**
     * Lazily pairs each element of {@code stream} with its 0-based index.
     * The returned stream is sequential. Closing it closes the input stream.
     *
     * @param <T>    the element type
     * @param stream the input stream
     * @return a stream of {@link Tuple2} containing {@code (index, element)}
     */
    static <T> Stream<Tuple2<Long, T>> zipWithIndex(Stream<? extends T> stream) {
        Spliterator<? extends T> sp = requireNonNull(stream, "stream").spliterator();
        int characteristics = (sp.characteristics() & ~(Spliterator.SORTED))
                | Spliterator.NONNULL | Spliterator.DISTINCT;
        Iterator<T> it = Spliterators.iterator(sp);
        Iterator<Tuple2<Long, T>> indexed = new Iterator<>() {
            private long index = 0L;

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public Tuple2<Long, T> next() {
                return new Tuple2<>(index++, it.next());
            }
        };
        return streamOf(indexed, sp.estimateSize(), characteristics, stream);
    }

    /**
     * Lazily groups consecutive elements of {@code stream} into sliding pairs
     * {@code (e1, e2), (e2, e3), ...}. Emits nothing for streams with fewer than 2 elements.
     * Closing the resulting stream closes the input stream.
     *
     * @param <T>    the element type
     * @param stream the input stream
     * @return a stream of consecutive {@link Tuple2} pairs
     */
    static <T> Stream<Tuple2<T, T>> pairwise(Stream<? extends T> stream) {
        Spliterator<? extends T> sp = requireNonNull(stream, "stream").spliterator();
        int characteristics = (sp.characteristics() & ~(Spliterator.DISTINCT | Spliterator.SORTED))
                | Spliterator.NONNULL;
        Iterator<T> it = Spliterators.iterator(sp);
        Iterator<Tuple2<T, T>> pairs = new Iterator<>() {
            private boolean initialized;
            private T prev;

            @Override
            public boolean hasNext() {
                if (!initialized) {
                    initialized = true;
                    if (!it.hasNext()) {
                        return false;
                    }
                    prev = it.next();
                }
                return it.hasNext();
            }

            @Override
            public Tuple2<T, T> next() {
                T next = it.next();
                Tuple2<T, T> pair = new Tuple2<>(prev, next);
                prev = next;
                return pair;
            }
        };
        return streamOf(pairs, Math.max(0L, sp.estimateSize() - 1L), characteristics, stream);
    }

    // -------------------------------------------------------------------------
    // Maps, Zip & Collectors
    // -------------------------------------------------------------------------

    /** Returns a Stream of {@link Tuple2} containing the key-value pairs of the given map. */
    static <T1, T2> Stream<Tuple2<T1, T2>> stream(Map<T1, T2> map) {
        return requireNonNull(map, "map").entrySet().stream().map(Tuple::from);
    }

    /** Returns a Collector that accumulates {@link Tuple2} elements into a {@link Map}. */
    static <T1, T2> Collector<Tuple2<T1, T2>, ?, Map<T1, T2>> toMap() {
        return Collectors.toMap(Tuple2::v1, Tuple2::v2);
    }

    /** Returns a Collector that accumulates {@link Tuple2} elements into a {@link Map}, resolving collisions with {@code mergeFunction}. */
    static <T1, T2> Collector<Tuple2<T1, T2>, ?, Map<T1, T2>> toMap(BinaryOperator<T2> mergeFunction) {
        return Collectors.toMap(Tuple2::v1, Tuple2::v2, requireNonNull(mergeFunction, "mergeFunction"));
    }

    /** Returns a Collector that accumulates {@link Tuple2} elements into a {@link Map} created by {@code mapFactory}. */
    static <T1, T2, M extends Map<T1, T2>> Collector<Tuple2<T1, T2>, ?, M> toMap(
            BinaryOperator<T2> mergeFunction,
            Supplier<M> mapFactory) {
        return Collectors.toMap(Tuple2::v1, Tuple2::v2, requireNonNull(mergeFunction, "mergeFunction"), requireNonNull(mapFactory, "mapFactory"));
    }

    /**
     * Lazily zips two streams into a Stream of {@link Tuple2}, stopping when either stream ends.
     * The returned stream is sequential. Closing it closes both input streams.
     */
    static <T1, T2> Stream<Tuple2<T1, T2>> zip(Stream<? extends T1> s1, Stream<? extends T2> s2) {
        requireNonNull(s1, "s1");
        requireNonNull(s2, "s2");
        Spliterator<? extends T1> sp1 = s1.spliterator();
        Spliterator<? extends T2> sp2 = s2.spliterator();
        int characteristics = (sp1.characteristics() & sp2.characteristics()
                & ~(Spliterator.DISTINCT | Spliterator.SORTED)) | Spliterator.NONNULL;
        Iterator<T1> it1 = Spliterators.iterator(sp1);
        Iterator<T2> it2 = Spliterators.iterator(sp2);
        Iterator<Tuple2<T1, T2>> zipped = new Iterator<>() {
            @Override
            public boolean hasNext() {
                return it1.hasNext() && it2.hasNext();
            }

            @Override
            public Tuple2<T1, T2> next() {
                return new Tuple2<>(it1.next(), it2.next());
            }
        };
        return streamOf(zipped, Math.min(sp1.estimateSize(), sp2.estimateSize()), characteristics, s1, s2);
    }

    /**
     * Lazily zips three streams into a Stream of {@link Tuple3}, stopping when any stream ends.
     * The returned stream is sequential. Closing it closes all three input streams.
     */
    static <T1, T2, T3> Stream<Tuple3<T1, T2, T3>> zip(
            Stream<? extends T1> s1,
            Stream<? extends T2> s2,
            Stream<? extends T3> s3) {
        requireNonNull(s1, "s1");
        requireNonNull(s2, "s2");
        requireNonNull(s3, "s3");
        Spliterator<? extends T1> sp1 = s1.spliterator();
        Spliterator<? extends T2> sp2 = s2.spliterator();
        Spliterator<? extends T3> sp3 = s3.spliterator();
        int characteristics = (sp1.characteristics() & sp2.characteristics() & sp3.characteristics()
                & ~(Spliterator.DISTINCT | Spliterator.SORTED)) | Spliterator.NONNULL;
        Iterator<T1> it1 = Spliterators.iterator(sp1);
        Iterator<T2> it2 = Spliterators.iterator(sp2);
        Iterator<T3> it3 = Spliterators.iterator(sp3);
        Iterator<Tuple3<T1, T2, T3>> zipped = new Iterator<>() {
            @Override
            public boolean hasNext() {
                return it1.hasNext() && it2.hasNext() && it3.hasNext();
            }

            @Override
            public Tuple3<T1, T2, T3> next() {
                return new Tuple3<>(it1.next(), it2.next(), it3.next());
            }
        };
        long size = Math.min(sp1.estimateSize(), Math.min(sp2.estimateSize(), sp3.estimateSize()));
        return streamOf(zipped, size, characteristics, s1, s2, s3);
    }

    /** Returns a Collector that wraps the result of {@code c1} in a {@link Tuple1}. */
    static <T, R1> Collector<T, ?, Tuple1<R1>> collecting(Collector<? super T, ?, R1> c1) {
        @SuppressWarnings("unchecked")
        Collector<T, ?, R1> downstream = (Collector<T, ?, R1>) requireNonNull(c1, "c1");
        return Collectors.collectingAndThen(downstream, Tuple::of);
    }

    /** Returns a Collector that feeds each element to two downstream collectors and combines their results into a {@link Tuple2}. */
    static <T, R1, R2> Collector<T, ?, Tuple2<R1, R2>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2) {
        return Collectors.teeing(requireNonNull(c1, "c1"), requireNonNull(c2, "c2"), Tuple::of);
    }

    /** Returns a Collector that feeds each element to three downstream collectors and combines their results into a {@link Tuple3}. */
    static <T, R1, R2, R3> Collector<T, ?, Tuple3<R1, R2, R3>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3) {
        return Collectors.<T, Tuple2<R1, R2>, R3, Tuple3<R1, R2, R3>>teeing(
                Tuple.<T, R1, R2>collecting(c1, c2), requireNonNull(c3, "c3"), Tuple2::append);
    }

    /** Returns a Collector that feeds each element to four downstream collectors and combines their results into a {@link Tuple4}. */
    static <T, R1, R2, R3, R4> Collector<T, ?, Tuple4<R1, R2, R3, R4>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3,
            Collector<? super T, ?, R4> c4) {
        return Collectors.<T, Tuple3<R1, R2, R3>, R4, Tuple4<R1, R2, R3, R4>>teeing(
                Tuple.<T, R1, R2, R3>collecting(c1, c2, c3), requireNonNull(c4, "c4"), Tuple3::append);
    }

    /** Returns a Collector that feeds each element to five downstream collectors and combines their results into a {@link Tuple5}. */
    static <T, R1, R2, R3, R4, R5> Collector<T, ?, Tuple5<R1, R2, R3, R4, R5>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3,
            Collector<? super T, ?, R4> c4,
            Collector<? super T, ?, R5> c5) {
        return Collectors.<T, Tuple4<R1, R2, R3, R4>, R5, Tuple5<R1, R2, R3, R4, R5>>teeing(
                Tuple.<T, R1, R2, R3, R4>collecting(c1, c2, c3, c4), requireNonNull(c5, "c5"), Tuple4::append);
    }

    /** Returns a Collector that feeds each element to six downstream collectors and combines their results into a {@link Tuple6}. */
    static <T, R1, R2, R3, R4, R5, R6> Collector<T, ?, Tuple6<R1, R2, R3, R4, R5, R6>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3,
            Collector<? super T, ?, R4> c4,
            Collector<? super T, ?, R5> c5,
            Collector<? super T, ?, R6> c6) {
        return Collectors.<T, Tuple5<R1, R2, R3, R4, R5>, R6, Tuple6<R1, R2, R3, R4, R5, R6>>teeing(
                Tuple.<T, R1, R2, R3, R4, R5>collecting(c1, c2, c3, c4, c5), requireNonNull(c6, "c6"), Tuple5::append);
    }

    /** Returns a Collector that feeds each element to seven downstream collectors and combines their results into a {@link Tuple7}. */
    static <T, R1, R2, R3, R4, R5, R6, R7> Collector<T, ?, Tuple7<R1, R2, R3, R4, R5, R6, R7>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3,
            Collector<? super T, ?, R4> c4,
            Collector<? super T, ?, R5> c5,
            Collector<? super T, ?, R6> c6,
            Collector<? super T, ?, R7> c7) {
        return Collectors.<T, Tuple6<R1, R2, R3, R4, R5, R6>, R7, Tuple7<R1, R2, R3, R4, R5, R6, R7>>teeing(
                Tuple.<T, R1, R2, R3, R4, R5, R6>collecting(c1, c2, c3, c4, c5, c6), requireNonNull(c7, "c7"), Tuple6::append);
    }

    /** Returns a Collector that feeds each element to eight downstream collectors and combines their results into a {@link Tuple8}. */
    static <T, R1, R2, R3, R4, R5, R6, R7, R8> Collector<T, ?, Tuple8<R1, R2, R3, R4, R5, R6, R7, R8>> collecting(
            Collector<? super T, ?, R1> c1,
            Collector<? super T, ?, R2> c2,
            Collector<? super T, ?, R3> c3,
            Collector<? super T, ?, R4> c4,
            Collector<? super T, ?, R5> c5,
            Collector<? super T, ?, R6> c6,
            Collector<? super T, ?, R7> c7,
            Collector<? super T, ?, R8> c8) {
        return Collectors.<T, Tuple7<R1, R2, R3, R4, R5, R6, R7>, R8, Tuple8<R1, R2, R3, R4, R5, R6, R7, R8>>teeing(
                Tuple.<T, R1, R2, R3, R4, R5, R6, R7>collecting(c1, c2, c3, c4, c5, c6, c7), requireNonNull(c8, "c8"), Tuple7::append);
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    private static <T, R> Stream<R> safeMap(Stream<? extends T> stream, Function<? super T, ? extends R> mapper) {
        return stream == null ? Stream.empty() : stream.map(mapper);
    }

    private static <T> Stream<T> streamOf(
            Iterator<T> iterator,
            long size,
            int characteristics,
            BaseStream<?, ?>... sources) {
        Spliterator<T> spliterator = ((characteristics & Spliterator.SIZED) != 0)
                ? Spliterators.spliterator(iterator, size, characteristics)
                : Spliterators.spliteratorUnknownSize(iterator, characteristics);
        Stream<T> result = StreamSupport.stream(spliterator, false);
        for (BaseStream<?, ?> source : sources) {
            result = result.onClose(source::close);
        }
        return result;
    }
}
