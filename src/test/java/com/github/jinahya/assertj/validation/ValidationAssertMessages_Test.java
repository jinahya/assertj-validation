package com.github.jinahya.assertj.validation;

/*-
 * #%L
 * assertj-validation
 * %%
 * Copyright (C) 2021 - 2023 Jinahya, Inc.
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
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.assertj.core.description.TextDescription;
import org.assertj.core.presentation.StandardRepresentation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static com.github.jinahya.assertj.validation.ValidationAssertionsTestUtils.applyValidator;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests {@link ValidationAssertMessages}, the class which renders every failure message this library produces.
 */
class ValidationAssertMessages_Test {

    static class Bean {

        Bean(final String name, final int age) {
            this.name = name;
            this.age = age;
        }

        @NotBlank
        final String name;

        @Max(10)
        final int age;
    }

    private static Set<ConstraintViolation<Bean>> validate(final Bean bean) {
        return applyValidator(v -> v.validate(bean));
    }

    // ------------------------------------------------------------------------------------------------- shouldXxx(..)
    private static final StandardRepresentation STANDARD = StandardRepresentation.STANDARD_REPRESENTATION;

    private static Path path() {
        return validate(new Bean("  ", 1)).iterator().next().getPropertyPath();
    }

    private static ConstraintViolation<Bean> nameViolation() {
        return validate(new Bean("  ", 1)).iterator().next();
    }

    private static String entry(final ConstraintViolation<?> violation) {
        return String.format("  -> propertyPath: %1$s%n     constraint  : %2$s%n     message     : %3$s",
                             violation.getPropertyPath(), NotBlank.class.getCanonicalName(), violation.getMessage());
    }

    @DisplayName("shouldHaveViolationOn(..) lists every violation, after the exception that carries them")
    @Test
    void shouldHaveViolationOn__Subject() {
        final var violation = nameViolation();
        final var exception = new ConstraintViolationException(Set.of(violation));
        final var message = ValidationAssertMessages
                .shouldHaveViolationOn(exception, "nosuch", null, null, List.of(violation))
                .create(new TextDescription(""), STANDARD);
        assertThat(message)
                .startsWith(String.format("%nExpecting%n  "))
                .contains(exception.getClass().getName())
                .endsWith(String.format("%nto have a constraint violation on%n  \"nosuch\"%nbut had%n%s",
                                        entry(violation)));
    }

    @DisplayName("shouldHaveViolationOn(..) shows (none) for an exception without a set of violations")
    @Test
    void shouldHaveViolationOn__None() {
        final var message = ValidationAssertMessages
                .shouldHaveViolationOn(new ConstraintViolationException(null), "name", null, null, null)
                .create(new TextDescription(""), STANDARD);
        assertThat(message).endsWith(String.format("%nbut had%n  (none)"));
    }

    @DisplayName("shouldHaveViolationOn(..) names the expected constraint and message, when given")
    @Test
    void shouldHaveViolationOn__ConstraintAndMessage() {
        final var violation = nameViolation();
        assertThat(ValidationAssertMessages
                           .shouldHaveViolationOn(null, "name", NotNull.class, "x", List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting a constraint violation on%n  \"name\"%nof constraint%n  %s%nwith message%n"
                        + "  \"x\"%nbut had%n%s",
                        NotNull.class.getCanonicalName(), entry(violation)));
    }

    @DisplayName("shouldNotHaveViolationOn(..) lists the violations found")
    @Test
    void shouldNotHaveViolationOn__() {
        final var violation = nameViolation();
        assertThat(ValidationAssertMessages.shouldNotHaveViolationOn("name", null, List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format("%nExpecting no constraint violation on%n  \"name\"%nbut had%n%s",
                                         entry(violation)));
        assertThat(ValidationAssertMessages.shouldNotHaveViolationOn("name", NotBlank.class, List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting no constraint violation on%n  \"name\"%nof constraint%n  %s%nbut had%n%s",
                        NotBlank.class.getCanonicalName(), entry(violation)));
    }

    @DisplayName("shouldHaveViolationsOnlyOn(..) names the missing and the unexpected paths")
    @Test
    void shouldHaveViolationsOnlyOn__() {
        final var violation = nameViolation();
        assertThat(ValidationAssertMessages
                           .shouldHaveViolationsOnlyOn(List.of("age"), List.of("age"), List.of("name"),
                                                       List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting constraint violations on%n  [\"age\"]%nonly, but%nhad none on%n  [\"age\"]%n"
                        + "had some on%n  [\"name\"]%namong%n%s",
                        entry(violation)));
    }

    @DisplayName("shouldHaveSingleViolationOn(..) lists all the violations when none matches, the matches otherwise")
    @Test
    void shouldHaveSingleViolationOn__() {
        final var violation = nameViolation();
        assertThat(ValidationAssertMessages
                           .shouldHaveSingleViolationOn("age", null, List.of(), List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting exactly one constraint violation on%n  \"age\"%nbut had none, among%n%s",
                        entry(violation)));
        assertThat(ValidationAssertMessages
                           .shouldHaveSingleViolationOn("name", NotBlank.class, List.of(violation, violation),
                                                        List.of(violation, violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting exactly one constraint violation on%n  \"name\"%nof constraint%n  %s%n"
                        + "but had 2%n%s%n%s",
                        NotBlank.class.getCanonicalName(), entry(violation), entry(violation)));
    }

    @DisplayName("shouldNotContainNullViolation(..) names the index")
    @Test
    void shouldNotContainNullViolation__() {
        assertThat(ValidationAssertMessages.shouldNotContainNullViolation(3)
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format("%nExpecting constraint violations without null, but had null at index 3"));
    }

    @DisplayName("shouldHaveParameterAt(..) renders its exact wording")
    @Test
    void shouldHaveParameterAt__() {
        assertThat(ValidationAssertMessages.shouldHaveParameterAt(2, "greet", 2)
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(
                        String.format("%nExpecting a parameter at index 2 of%n  \"greet\"%nbut it has 2 parameter(s)"));
    }

    @DisplayName("shouldHaveNodeAt(..) renders its exact wording, with the path by its own string")
    @Test
    void shouldHaveNodeAt__() {
        final var path = path();
        assertThat(ValidationAssertMessages.shouldHaveNodeAt(5, path, 1)
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format("%nExpecting a node at index 5 of%n  %s%nbut it has 1 node(s)", path));
    }

    @DisplayName("nodeAt(..) fails with an AssertionError, not by iterating again, for an iterable usable only once")
    @Test
    void shouldHaveNodeAt__SingleUseIterable() {
        final var nodes = java.util.stream.StreamSupport.stream(path().spliterator(), false);
        final Iterable<Path.Node> once = nodes::iterator;
        assertThatThrownBy(() -> AbstractPathAssert.nodeAt(once, 5))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Expecting a node at index 5 of")
                .hasMessageContaining("but it has 1 node(s)");
    }

    @DisplayName("shouldBeOfKind(..) renders its exact wording, with the subject and the node type unquoted")
    @Test
    void shouldBeOfKind__() {
        final var node = path().iterator().next();
        assertThat(ValidationAssertMessages
                           .shouldBeOfKind("the node at index 0", node, ElementKind.METHOD, Path.MethodNode.class,
                                           node.getKind())
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting the node at index 0%n  %s%nto be of kind%n  METHOD%n"
                        + "so that it can be narrowed to MethodNode, but its kind is%n  PROPERTY",
                        node));
    }

    @DisplayName("shouldBeValid(..) lists the subject, labels aligned, the groups, and every violation")
    @Test
    void shouldBeValid__ExpectedEmpty() {
        final var violation = nameViolation();
        assertThat(ValidationAssertMessages
                           .shouldBeValid(new Object[] {"actual", "x", "property", "name"},
                                          new Class<?>[] {Bean.class}, true, List.of(violation))
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting no constraint violation while validating%n  actual  : \"x\"%n"
                        + "  property: \"name\"%ntargeting groups%n  [%s]%nbut had%n%s",
                        Bean.class.getCanonicalName(), entry(violation)));
    }

    @DisplayName("shouldBeValid(..) says there was none, when some are expected")
    @Test
    void shouldBeValid__ExpectedNotEmpty() {
        assertThat(ValidationAssertMessages
                           .shouldBeValid(new Object[] {"actual", 1}, new Class<?>[0], false, List.of())
                           .create(new TextDescription(""), STANDARD))
                .isEqualTo(String.format(
                        "%nExpecting a constraint violation while validating%n  actual: 1%n"
                        + "targeting groups%n  []%nbut had none"));
    }

    @DisplayName("shouldBeValid(..) takes a '%' in a label or a value literally")
    @Test
    void shouldBeValid__Percent() {
        assertThat(ValidationAssertMessages
                           .shouldBeValid(new Object[] {"100%", "%d"}, new Class<?>[0], false, List.of())
                           .create(new TextDescription(""), STANDARD))
                .contains("100%: \"%d\"");
    }

    @DisplayName("shouldBeValid(..) rejects a subject that is not of label/value pairs")
    @Test
    void shouldBeValid__OddSubject() {
        assertThatThrownBy(() -> ValidationAssertMessages
                .shouldBeValid(new Object[] {"actual"}, new Class<?>[0], false, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @DisplayName("shouldXxx(..) formats its arguments with the representation given, and prefixes the description")
    @Test
    void should__RepresentationAndDescription() {
        final var representation = new StandardRepresentation() {
            @Override
            protected String toStringOf(final String s) {
                return "<<" + s + ">>";
            }
        };
        assertThat(ValidationAssertMessages.shouldHaveParameterAt(2, "greet", 2)
                           .create(new TextDescription("case 42"), representation))
                .startsWith("[case 42] ")
                .contains("<<greet>>");
    }

    @DisplayName("the class cannot be instantiated")
    @Test
    void __NotInstantiable() throws Exception {
        final var constructor = ValidationAssertMessages.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        assertThatThrownBy(constructor::newInstance).hasCauseInstanceOf(AssertionError.class);
    }
}
