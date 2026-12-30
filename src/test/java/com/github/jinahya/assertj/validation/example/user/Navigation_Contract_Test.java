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

import com.github.jinahya.assertj.validation.AbstractBeanAssert;
import com.github.jinahya.assertj.validation.AbstractConstraintViolationAssert;
import com.github.jinahya.assertj.validation.AbstractConstraintViolationExceptionAssert;
import com.github.jinahya.assertj.validation.AbstractIterableOfConstraintViolationsAssert;
import com.github.jinahya.assertj.validation.AbstractPathAssert;
import com.github.jinahya.assertj.validation.ValidationInstanceOfAssertFactories;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.presentation.StandardRepresentation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatBean;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolation;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolationException;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolations;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatPath;
import static com.github.jinahya.assertj.validation.ValidationAssertionsTestUtils.applyValidator;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The contract every navigation method keeps, as AssertJ's {@code NavigationMethodBaseTest} does for its own: the
 * navigated assertion carries the description, the overriding message and the representation of the assertion it
 * navigated from, both into a failure after a successful navigation and into a failure of the navigation's own guard.
 */
class Navigation_Contract_Test {

    private static final String DESCRIPTION = "case-42-marker";

    private static final String OVERRIDE = "override-42-marker";

    private static final StandardRepresentation REPRESENTATION = new StandardRepresentation() {
        @Override
        public String toStringOf(final Object object) {
            return "repr-42-marker";
        }
    };

    private static ConstraintViolation<User> violation() {
        return applyValidator(v -> v.validate(User.of(null, 0)).iterator().next());
    }

    /**
     * Each case: a name, and a navigation from a fresh origin assertion configured by the given operator. The
     * navigation must succeed; then {@code isNull()} fails on what it navigated to, none of which is null, so that the
     * failure checked is the navigated assertion's, not one of a navigation's guard.
     */
    private static Arguments navigation(
            final String name,
            final Function<UnaryOperator<AbstractAssert<?, ?>>, AbstractAssert<?, ?>> navigation) {
        return Arguments.of(name, navigation);
    }

    private static AbstractConstraintViolationAssert<?, ?, ?> violationAssert(
            final UnaryOperator<AbstractAssert<?, ?>> c, final ConstraintViolation<User> violation) {
        return (AbstractConstraintViolationAssert<?, ?, ?>) c.apply(assertThatConstraintViolation(violation));
    }

    private static AbstractIterableOfConstraintViolationsAssert<?, ?> violationsAssert(
            final UnaryOperator<AbstractAssert<?, ?>> c, final Set<ConstraintViolation<User>> violations) {
        return (AbstractIterableOfConstraintViolationsAssert<?, ?>) c.apply(assertThatConstraintViolations(violations));
    }

    private static AbstractPathAssert<?> pathAssert(final UnaryOperator<AbstractAssert<?, ?>> c,
                                                    final ConstraintViolation<User> violation) {
        return (AbstractPathAssert<?>) c.apply(assertThatPath(violation.getPropertyPath()));
    }

    static Stream<Arguments> navigations() {
        final ConstraintViolation<User> violation = violation();
        final Set<ConstraintViolation<User>> violations = Set.of(violation);
        return Stream.of(
                navigation("violation -> propertyPath",
                           c -> violationAssert(c, violation).extractingPropertyPath()),
                navigation("violation -> constraintDescriptor",
                           c -> violationAssert(c, violation).extractingConstraintDescriptor()),
                navigation("violations -> first()",
                           c -> violationsAssert(c, violations).first()),
                navigation("violations -> last()",
                           c -> violationsAssert(c, violations).last()),
                navigation("violations -> element(0)",
                           c -> violationsAssert(c, violations).element(0)),
                navigation("violations -> singleElement()",
                           c -> violationsAssert(c, violations).singleElement()),
                navigation("violations -> first(factory)",
                           c -> violationsAssert(c, violations)
                                   .first(ValidationInstanceOfAssertFactories.constraintViolation())),
                navigation("violations -> filteredOn(..) -> first()",
                           c -> violationsAssert(c, violations).filteredOn(v -> true).first()),
                navigation("violations -> violationOn(path)",
                           c -> violationsAssert(c, violations).violationOn(
                                   String.valueOf(violation.getPropertyPath()))),
                navigation("violations -> violationOn(path, constraint)",
                           c -> violationsAssert(c, violations).violationOn(
                                   String.valueOf(violation.getPropertyPath()),
                                   violation.getConstraintDescriptor().getAnnotation().annotationType())),
                navigation("violations -> violationOn(path) -> propertyPath",
                           c -> violationsAssert(c, violations).violationOn(String.valueOf(violation.getPropertyPath()))
                                   .extractingPropertyPath()),
                navigation("violations -> first() -> propertyPath",
                           c -> violationsAssert(c, violations).first().extractingPropertyPath()),
                navigation("bean -> violations -> first()",
                           c -> ((AbstractBeanAssert<?, ?>) c.apply(assertThatBean(User.of(null, 0))))
                                   .extractingViolations().first()),
                navigation("exception -> violations",
                           c -> ((AbstractConstraintViolationExceptionAssert<?>) c.apply(
                                   assertThatConstraintViolationException(
                                           new ConstraintViolationException(violations))))
                                   .extractingViolations()),
                navigation("path -> node",
                           c -> pathAssert(c, violation).extractingNode(0)),
                navigation("path -> propertyNode",
                           c -> pathAssert(c, violation).extractingPropertyNode(0)),
                navigation("path -> propertyNode -> name",
                           c -> pathAssert(c, violation).extractingPropertyNode(0).extractingName()),
                navigation("path -> propertyNode -> inIterable",
                           c -> pathAssert(c, violation).extractingPropertyNode(0)
                                   .extractingInIterable()),
                navigation("path -> nodes()",
                           c -> pathAssert(c, violation).nodes())
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("navigations")
    void should_carry_the_description(final String name,
                                      final Function<UnaryOperator<AbstractAssert<?, ?>>, AbstractAssert<?, ?>> navigation) {
        final AbstractAssert<?, ?> navigated = navigation.apply(a -> a.as(DESCRIPTION));
        assertThatThrownBy(navigated::isNull)
                .hasMessageStartingWith("[" + DESCRIPTION);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("navigations")
    void should_carry_the_overriding_message(final String name,
                                             final Function<UnaryOperator<AbstractAssert<?, ?>>,
                                                     AbstractAssert<?, ?>> navigation) {
        final AbstractAssert<?, ?> navigated = navigation.apply(a -> a.withFailMessage(OVERRIDE));
        assertThatThrownBy(navigated::isNull)
                .hasMessageContaining(OVERRIDE);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("navigations")
    void should_carry_the_representation(final String name,
                                         final Function<UnaryOperator<AbstractAssert<?, ?>>, AbstractAssert<?, ?>> navigation) {
        final AbstractAssert<?, ?> navigated = navigation.apply(a -> a.withRepresentation(REPRESENTATION));
        assertThatThrownBy(navigated::isNull)
                .hasMessageContaining("repr-42-marker");
    }

    @org.junit.jupiter.api.DisplayName("a navigated path assertion takes its own overriding message")
    @org.junit.jupiter.api.Test
    void should_accept_an_overriding_message_after_path_navigation() {
        final var path = violation().getPropertyPath();
        assertThatThrownBy(() -> assertThatPath(path).extractingNode(0).withFailMessage(OVERRIDE).isNull())
                .hasMessage(OVERRIDE);
        assertThatThrownBy(() -> assertThatPath(path).nodes().withFailMessage(OVERRIDE).isEmpty())
                .hasMessage(OVERRIDE);
    }

    @org.junit.jupiter.api.DisplayName("an element navigation leaves the description of its origin as it was")
    @org.junit.jupiter.api.Test
    void should_leave_the_origin_description_after_element_navigation() {
        final var origin = assertThatConstraintViolations(Set.of(violation()));
        origin.first().isNotNull();
        assertThatThrownBy(() -> origin.last().isNull())
                .hasMessageContaining("check last element]")
                .hasMessageNotContaining("extracting");
    }

    @org.junit.jupiter.api.DisplayName("a soft navigation to the first of no violations is collected, not thrown")
    @org.junit.jupiter.api.Test
    void should_collect_a_failed_soft_element_navigation() {
        final var softly = new org.assertj.core.api.SoftAssertions();
        softly.proxy(com.github.jinahya.assertj.validation.IterableOfConstraintViolationsAssert.class, Iterable.class,
                     Set.of())
                .first();
        org.assertj.core.api.Assertions.assertThat(softly.errorsCollected()).hasSize(1);
    }

    @org.junit.jupiter.api.DisplayName(
            "a soft navigation to the first of null violations is collected once, not thrown")
    @org.junit.jupiter.api.Test
    void should_collect_a_failed_soft_element_navigation_from_null() {
        final var softly = new org.assertj.core.api.SoftAssertions();
        softly.proxy(com.github.jinahya.assertj.validation.IterableOfConstraintViolationsAssert.class, Iterable.class,
                     null)
                .first();
        org.assertj.core.api.Assertions.assertThat(softly.errorsCollected()).hasSize(1);
    }

    @org.junit.jupiter.api.DisplayName("a soft navigation to the violations of a null exception is collected once")
    @org.junit.jupiter.api.Test
    void should_collect_a_failed_soft_violations_navigation_from_null() {
        final var softly = new org.assertj.core.api.SoftAssertions();
        softly.proxy(com.github.jinahya.assertj.validation.ConstraintViolationExceptionAssert.class,
                     jakarta.validation.ConstraintViolationException.class, null)
                .extractingViolations();
        org.assertj.core.api.Assertions.assertThat(softly.errorsCollected()).hasSize(1);
    }

    @org.junit.jupiter.api.DisplayName("a soft navigation from a null path is collected once, not thrown")
    @org.junit.jupiter.api.Test
    void should_collect_a_failed_soft_path_navigation_from_null() {
        final var softly = new org.assertj.core.api.SoftAssertions();
        softly.proxy(com.github.jinahya.assertj.validation.PathAssert.class, jakarta.validation.Path.class, null)
                .nodes();
        softly.proxy(com.github.jinahya.assertj.validation.PathAssert.class, jakarta.validation.Path.class, null)
                .extractingNode(0);
        org.assertj.core.api.Assertions.assertThat(softly.errorsCollected()).hasSize(2);
    }

    @org.junit.jupiter.api.Test
    void should_fail_the_navigation_guard_honoring_the_description() {
        assertThatThrownBy(() -> assertThatConstraintViolation((ConstraintViolation<User>) null)
                .as(DESCRIPTION)
                .extractingPropertyPath())
                .hasMessageStartingWith("[" + DESCRIPTION + "]")
                .hasMessageContaining("Expecting actual not to be null");
        assertThatThrownBy(() -> assertThatPath(violation().getPropertyPath())
                .as(DESCRIPTION)
                .extractingNode(5))
                .hasMessageStartingWith("[" + DESCRIPTION + "]");
    }
}
