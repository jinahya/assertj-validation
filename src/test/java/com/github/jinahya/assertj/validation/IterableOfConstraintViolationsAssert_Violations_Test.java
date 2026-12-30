package com.github.jinahya.assertj.validation;

/*-
 * #%L
 * assertj-validation
 * %%
 * Copyright (C) 2021 - 2024 Jinahya, Inc.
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
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolations;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatIterableOfConstraintViolations;
import static com.github.jinahya.assertj.validation.ValidationAssertionsTestUtils.applyValidator;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the assertions of {@link AbstractIterableOfConstraintViolationsAssert} on which violations there are, by
 * property path and constraint.
 */
class IterableOfConstraintViolationsAssert_Violations_Test {

    static class Address {

        @NotBlank
        String city = "";
    }

    static class Bean {

        @NotBlank
        @Size(min = 3, message = "too short")
        String name = " ";

        @NotNull
        Integer age = null;

        @Valid
        Address address = new Address();
    }

    /**
     * Two on {@code name} ({@code @NotBlank}, {@code @Size}), one on {@code age} ({@code @NotNull}), one on
     * {@code address.city} ({@code @NotBlank}).
     */
    private static Set<ConstraintViolation<Bean>> violations() {
        final Set<ConstraintViolation<Bean>> violations = applyValidator(v -> v.validate(new Bean()));
        assertThat(violations).hasSize(4);
        return violations;
    }

    private static AbstractIterableOfConstraintViolationsAssert<?, Bean> assertion() {
        return assertThatConstraintViolations(violations());
    }

    @Nested
    class HasViolationOn {

        @Test
        void __() {
            assertThatCode(() -> assertion()
                    .hasViolationOn("name")
                    .hasViolationOn("age")
                    .hasViolationOn("address.city"))
                    .doesNotThrowAnyException();
        }

        @DisplayName("fails on a path without a violation, listing every violation")
        @Test
        void __missing() {
            assertThatThrownBy(() -> assertion().hasViolationOn("nosuch"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("Expecting a constraint violation on")
                    .hasMessageContaining("\"nosuch\"")
                    .hasMessageContaining("propertyPath: name")
                    .hasMessageContaining("propertyPath: age")
                    .hasMessageContaining("propertyPath: address.city")
                    .hasMessageContaining("constraint  : " + Size.class.getCanonicalName());
        }

        @Test
        void __constraint() {
            assertThatCode(() -> assertion()
                    .hasViolationOn("name", NotBlank.class)
                    .hasViolationOn("name", Size.class)
                    .hasViolationOn("address.city", NotBlank.class))
                    .doesNotThrowAnyException();
            assertThatThrownBy(() -> assertion().hasViolationOn("name", NotNull.class))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("of constraint")
                    .hasMessageContaining(NotNull.class.getCanonicalName());
            assertThatThrownBy(() -> assertion().hasViolationOn("age", NotBlank.class))
                    .isInstanceOf(AssertionError.class);
        }

        @DisplayName("hasViolationWithMessageOn(..) needs one violation on the path with the message, not all")
        @Test
        void __message() {
            assertThatCode(() -> assertion().hasViolationWithMessageOn("name", "too short"))
                    .doesNotThrowAnyException();
            assertThatThrownBy(() -> assertion().hasViolationWithMessageOn("age", "too short"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("with message")
                    .hasMessageContaining("\"too short\"");
        }
    }

    @Nested
    class DoesNotHaveViolationOn {

        @Test
        void __() {
            assertThatCode(() -> assertion()
                    .doesNotHaveViolationOn("nosuch")
                    .doesNotHaveViolationOn("address")
                    .doesNotHaveViolationOn("name", NotNull.class))
                    .doesNotThrowAnyException();
        }

        @DisplayName("fails on a path with a violation, listing the violations on it")
        @Test
        void __present() {
            assertThatThrownBy(() -> assertion().doesNotHaveViolationOn("name"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("Expecting no constraint violation on")
                    .hasMessageContaining("constraint  : " + NotBlank.class.getCanonicalName())
                    .hasMessageContaining("constraint  : " + Size.class.getCanonicalName())
                    .hasMessageNotContaining("propertyPath: age");
            assertThatThrownBy(() -> assertion().doesNotHaveViolationOn("name", Size.class))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("of constraint")
                    .hasMessageNotContaining("constraint  : " + NotBlank.class.getCanonicalName());
        }
    }

    @Nested
    class HasViolationsOnlyOn {

        @DisplayName("passes on exactly the violated paths, in any order, a path given twice counting once")
        @Test
        void __() {
            assertThatCode(() -> assertion()
                    .hasViolationsOnlyOn("address.city", "name", "age")
                    .hasViolationsOnlyOn("age", "name", "name", "address.city"))
                    .doesNotThrowAnyException();
        }

        @Test
        void __missing() {
            assertThatThrownBy(() -> assertion().hasViolationsOnlyOn("name", "age", "address.city", "nosuch"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("had none on")
                    .hasMessageContaining("[\"nosuch\"]")
                    .hasMessageNotContaining("had some on");
        }

        @Test
        void __unexpected() {
            assertThatThrownBy(() -> assertion().hasViolationsOnlyOn("name"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("had some on")
                    .hasMessageContaining("[\"address.city\", \"age\"]")
                    .hasMessageNotContaining("had none on");
        }

        @DisplayName("no path means no violation")
        @Test
        void __none() {
            assertThatCode(() -> assertThatConstraintViolations(Set.<ConstraintViolation<Bean>>of())
                    .hasViolationsOnlyOn())
                    .doesNotThrowAnyException();
            assertThatThrownBy(() -> assertion().hasViolationsOnlyOn())
                    .isInstanceOf(AssertionError.class);
        }
    }

    @Nested
    class ViolationOn {

        @Test
        void __() {
            assertThatCode(() -> assertion()
                    .violationOn("age")
                    .hasConstraint(NotNull.class)
                    .extractingPropertyPath()
                    .hasSize(1))
                    .doesNotThrowAnyException();
            assertThatCode(() -> assertion().violationOn("name", Size.class).hasMessage("too short"))
                    .doesNotThrowAnyException();
        }

        @DisplayName("fails on a path without a violation, listing every violation")
        @Test
        void __none() {
            assertThatThrownBy(() -> assertion().violationOn("nosuch"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("Expecting exactly one constraint violation on")
                    .hasMessageContaining("but had none, among")
                    .hasMessageContaining("propertyPath: age");
        }

        @DisplayName("fails on a path with several violations, listing them")
        @Test
        void __several() {
            assertThatThrownBy(() -> assertion().violationOn("name"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("but had 2")
                    .hasMessageNotContaining("propertyPath: age");
        }
    }

    @Nested
    class Edges {

        @DisplayName("an empty set has no violation on any path")
        @Test
        void __empty() {
            final Set<ConstraintViolation<Bean>> empty = Set.of();
            assertThatCode(() -> assertThatConstraintViolations(empty)
                    .doesNotHaveViolationOn("name")
                    .doesNotHaveViolationOn("name", NotBlank.class))
                    .doesNotThrowAnyException();
            assertThatThrownBy(() -> assertThatConstraintViolations(empty).hasViolationOn("name"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("(none)");
            assertThatThrownBy(() -> assertThatConstraintViolations(empty).violationOn("name"))
                    .isInstanceOf(AssertionError.class);
        }

        @DisplayName("a null actual fails each, the negative ones too")
        @Test
        void __nullActual() {
            final List<ThrowingCallable> calls = List.of(
                    () -> assertThatConstraintViolations((Set<ConstraintViolation<Bean>>) null).hasViolationOn("name"),
                    () -> assertThatConstraintViolations((Set<ConstraintViolation<Bean>>) null)
                            .doesNotHaveViolationOn("name"),
                    () -> assertThatConstraintViolations((Set<ConstraintViolation<Bean>>) null).hasViolationsOnlyOn(),
                    () -> assertThatConstraintViolations((Set<ConstraintViolation<Bean>>) null).violationOn("name")
            );
            for (final ThrowingCallable call : calls) {
                assertThatThrownBy(call)
                        .isInstanceOf(AssertionError.class)
                        .hasMessageContaining("Expecting actual not to be null");
            }
        }

        @DisplayName("a null violation fails, naming its index, rather than being skipped")
        @Test
        void __nullElement() {
            final List<ConstraintViolation<Bean>> withNull = new ArrayList<>(violations());
            withNull.add(1, null);
            assertThatThrownBy(() -> assertThatIterableOfConstraintViolations(withNull).doesNotHaveViolationOn("x"))
                    .isInstanceOf(AssertionError.class)
                    .hasMessageContaining("but had null at index 1");
        }

        @DisplayName("null arguments are refused")
        @Test
        void __nullArguments() {
            assertThatThrownBy(() -> assertion().hasViolationOn(null))
                    .isInstanceOf(NullPointerException.class).hasMessage("path is null");
            assertThatThrownBy(() -> assertion().hasViolationOn("name", null))
                    .isInstanceOf(NullPointerException.class).hasMessage("constraint is null");
            assertThatThrownBy(() -> assertion().hasViolationWithMessageOn("name", null))
                    .isInstanceOf(NullPointerException.class).hasMessage("message is null");
            assertThatThrownBy(() -> assertion().doesNotHaveViolationOn(null))
                    .isInstanceOf(NullPointerException.class).hasMessage("path is null");
            assertThatThrownBy(() -> assertion().hasViolationsOnlyOn((String[]) null))
                    .isInstanceOf(NullPointerException.class).hasMessage("paths is null");
            assertThatThrownBy(() -> assertion().hasViolationsOnlyOn("name", null))
                    .isInstanceOf(NullPointerException.class).hasMessage("paths contains null");
            assertThatThrownBy(() -> assertion().violationOn(null))
                    .isInstanceOf(NullPointerException.class).hasMessage("path is null");
        }

        @DisplayName("any iterable is accepted, and read once per assertion")
        @Test
        void __iterableReadOnce() {
            final List<ConstraintViolation<Bean>> list = new ArrayList<>(violations());
            final var reads = new java.util.concurrent.atomic.AtomicInteger();
            final Iterable<ConstraintViolation<Bean>> counting = () -> {
                reads.incrementAndGet();
                return list.iterator();
            };
            assertThatIterableOfConstraintViolations(counting).hasViolationsOnlyOn("name", "age", "address.city");
            assertThat(reads).hasValue(1);
        }

        @DisplayName("a chain through violationOn(..) is collected softly inside check(..), as every navigation is")
        @Test
        void __softNavigation() {
            final var softly = new SoftAssertions();
            softly.check(() -> assertion().violationOn("age").hasMessage("wrong"));
            softly.check(() -> assertion().violationOn("nosuch").hasMessage("wrong"));
            softly.check(() -> assertion().violationOn("age").hasConstraint(NotNull.class));
            assertThat(softly.errorsCollected()).hasSize(2);
            assertThat(softly.errorsCollected().get(0)).hasMessageContaining("[message]");
            assertThat(softly.errorsCollected().get(1)).hasMessageContaining("but had none, among");
        }

        @DisplayName("soft assertions collect each failure and go on")
        @Test
        void __soft() {
            final var softly = new SoftAssertions();
            softly.proxy(IterableOfConstraintViolationsAssert.class, Iterable.class, violations())
                    .hasViolationOn("nosuch")
                    .doesNotHaveViolationOn("name")
                    .hasViolationsOnlyOn("name")
                    .hasViolationOn("age", NotNull.class);
            assertThat(softly.errorsCollected()).hasSize(3);
        }
    }

    @FunctionalInterface
    interface ThrowingCallable
            extends org.assertj.core.api.ThrowableAssert.ThrowingCallable {

    }
}
