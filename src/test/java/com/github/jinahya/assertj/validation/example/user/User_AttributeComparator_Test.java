package com.github.jinahya.assertj.validation.example.user;

/*-
 * #%L
 * assertj-validation
 * %%
 * Copyright (C) 2021 - 2022 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.metadata.PropertyDescriptor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolation;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatNode;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatPropertyDescriptor;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatPropertyNode;
import static com.github.jinahya.assertj.validation.ValidationAssertionsTestUtils.applyValidator;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * A comparator set for the subject of an assertion compares that subject only: a {@code has…(expected)} check compares
 * the attribute by equality. AssertJ's {@code extracting(..)} hands the comparator over, so the check drops it.
 */
class User_AttributeComparator_Test {

    /**
     * Fails with a {@link ClassCastException} if used for anything but its own type.
     */
    private static <T> Comparator<T> strict(final Class<T> type) {
        return (a, b) -> Integer.compare(System.identityHashCode(type.cast(a)), System.identityHashCode(type.cast(b)));
    }

    /**
     * Says that everything is equal.
     */
    private static <T> Comparator<T> lenient() {
        return (a, b) -> 0;
    }

    private static ConstraintViolation<User> violation() {
        return applyValidator(v -> v.validateProperty(User.of(" ", 0), User.PROPERTY_NAME_NAME).iterator().next());
    }

    private static PropertyDescriptor descriptor() {
        return applyValidator(
                v -> v.getConstraintsForClass(User.class).getConstraintsForProperty(User.PROPERTY_NAME_NAME));
    }

    private static Path.PropertyNode node() {
        return violation().getPropertyPath().iterator().next().as(Path.PropertyNode.class);
    }

    static class Indexed {

        java.util.List<@NotBlank String> list = java.util.List.of(" ");

        java.util.Map<@NotBlank String, String> map = java.util.Map.of(" ", "v");
    }

    /**
     * Returns the last node of the path of the only violation of specified property of an {@link Indexed}, which has an
     * index, or a key.
     */
    private static Path.Node lastNode(final String property) {
        Path.Node last = null;
        for (final Path.Node node : applyValidator(v -> v.validateProperty(new Indexed(), property))
                .iterator().next().getPropertyPath()) {
            last = node;
        }
        return last;
    }

    /**
     * Each case: a name, and a check run with the given comparator set on its assertion, and whether the check should
     * pass.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Stream<Arguments> checks() {
        final ConstraintViolation<User> violation = violation();
        final PropertyDescriptor descriptor = descriptor();
        final Path.PropertyNode node = node();
        final Path.Node indexed = lastNode("list");
        final Path.Node keyed = lastNode("map");
        final Class<ConstraintViolation> v = ConstraintViolation.class;
        return Stream.of(
                Arguments.of("violation.hasMessage", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatConstraintViolation(violation).usingComparator(c)
                                .hasMessage(ok ? violation.getMessage() : "x"), v),
                Arguments.of("violation.hasMessageTemplate", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatConstraintViolation(violation).usingComparator(c)
                                .hasMessageTemplate(ok ? violation.getMessageTemplate() : "{x}"), v),
                Arguments.of("violation.hasInvalidValue", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatConstraintViolation(violation).usingComparator(c)
                                .hasInvalidValue(ok ? violation.getInvalidValue() : "x"), v),
                Arguments.of("violation.hasRootBeanClass", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatConstraintViolation(violation).usingComparator(c)
                                .hasRootBeanClass(ok ? User.class : (Class) String.class), v),
                Arguments.of("violation.hasConstraint", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatConstraintViolation(violation).usingComparator(c)
                                .hasConstraint(ok ? NotBlank.class : Deprecated.class), v),
                Arguments.of("descriptor.hasPropertyName", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatPropertyDescriptor(descriptor).usingComparator(c)
                                .hasPropertyName(ok ? User.PROPERTY_NAME_NAME : "x"), PropertyDescriptor.class),
                Arguments.of("node.hasName", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatPropertyNode(node).usingComparator(c)
                                .hasName(ok ? User.PROPERTY_NAME_NAME : "x"), Path.Node.class),
                Arguments.of("node.hasIndex", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatNode(indexed).usingComparator(c)
                                .hasIndex(ok ? 0 : 42), Path.Node.class),
                Arguments.of("node.hasKey", (BiConsumer<Comparator, Boolean>) (c, ok) ->
                        assertThatNode(keyed).usingComparator(c)
                                .hasKey(ok ? " " : "x"), Path.Node.class)
        );
    }

    @DisplayName("a comparator for the subject is not used to compare the attribute")
    @ParameterizedTest(name = "{0}")
    @MethodSource("checks")
    @SuppressWarnings({"rawtypes", "unchecked"})
    void should_not_compare_the_attribute_with_the_subjects_comparator(
            final String name, final BiConsumer<Comparator, Boolean> check, final Class<?> subjectType) {
        assertThatCode(() -> check.accept(strict(subjectType), true))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> check.accept(lenient(), false))
                .isInstanceOf(AssertionError.class);
    }
}
