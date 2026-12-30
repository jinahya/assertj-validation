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

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.presentation.StandardRepresentation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Set;

import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolation;
import static com.github.jinahya.assertj.validation.ValidationAssertionsTestUtils.applyValidator;
import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * Tests {@link AbstractConstraintViolationAssert#hasConstraint(Class)}: the type of the constraint a violation reports,
 * compared exactly, through a repeatable container and through composition.
 */
class ConstraintViolationAssert_Constraint_Test {

    /**
     * Composed of {@code @NotNull}; its violations are reported by {@code @NotNull}.
     */
    @NotNull
    @Constraint(validatedBy = {})
    @Target({FIELD, ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface ValidName {

        String message() default "invalid name";

        Class<?>[] groups() default {};

        Class<? extends Payload>[] payload() default {};
    }

    /**
     * Composed of {@code @NotNull}, and reported as a single violation of itself.
     */
    @NotNull
    @ReportAsSingleViolation
    @Constraint(validatedBy = {})
    @Target({FIELD, ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface ValidSingleName {

        String message() default "invalid single name";

        Class<?>[] groups() default {};

        Class<? extends Payload>[] payload() default {};
    }

    /**
     * Composed of {@code @NotNull}, with a validator of its own, which rejects {@code "bad"}.
     */
    @NotNull
    @Constraint(validatedBy = ValidOwnName.Validator.class)
    @Target({FIELD, ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface ValidOwnName {

        String message() default "invalid own name";

        Class<?>[] groups() default {};

        Class<? extends Payload>[] payload() default {};

        class Validator
                implements ConstraintValidator<ValidOwnName, String> {

            @Override
            public boolean isValid(final String value, final ConstraintValidatorContext context) {
                return !"bad".equals(value);
            }
        }
    }

    static class Bean {

        @NotBlank
        String blank = " ";

        @Size.List({
                @Size(min = 5, message = "min 5"),
                @Size(min = 10, message = "min 10")
        })
        String sized = "abc";

        @ValidName
        String composed = null;

        @ValidSingleName
        String single = null;

        @ValidOwnName
        String own = "bad";
    }

    private static Set<ConstraintViolation<Bean>> violations(final String property) {
        final var violations = applyValidator(v -> v.validateProperty(new Bean(), property));
        assertThat(violations).isNotEmpty();
        return violations;
    }

    private static ConstraintViolation<Bean> violation(final String property) {
        final var violations = violations(property);
        assertThat(violations).hasSize(1);
        return violations.iterator().next();
    }

    @DisplayName("a violation matches the type of the constraint it reports, and no other")
    @Test
    void __direct() {
        final var violation = violation("blank");
        assertThatCode(() -> assertThatConstraintViolation(violation).hasConstraint(NotBlank.class)
                .hasConstraint(NotBlank.class))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).hasConstraint(NotNull.class))
                .isInstanceOf(AssertionError.class)
                .hasMessageStartingWith("[constraint]");
    }

    @DisplayName("a constraint in a repeatable container is reported as itself, not as the container")
    @Test
    void __repeatable() {
        final var violations = violations("sized");
        assertThat(violations).extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrder("min 5", "min 10");
        for (final var violation : violations) {
            assertThatCode(() -> assertThatConstraintViolation(violation).hasConstraint(Size.class))
                    .doesNotThrowAnyException();
            assertThatThrownBy(() -> assertThatConstraintViolation(violation).hasConstraint(Size.List.class))
                    .isInstanceOf(AssertionError.class);
        }
    }

    @DisplayName("a violation of a composing constraint matches the composing type, not the composed one")
    @Test
    void __composing() {
        final var violation = violation("composed");
        assertThatCode(() -> assertThatConstraintViolation(violation).hasConstraint(NotNull.class))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).hasConstraint(ValidName.class))
                .isInstanceOf(AssertionError.class);
    }

    @DisplayName("a composed constraint reported as a single violation matches the composed type")
    @Test
    void __reportAsSingleViolation() {
        final var violation = violation("single");
        assertThatCode(() -> assertThatConstraintViolation(violation).hasConstraint(ValidSingleName.class))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).hasConstraint(NotNull.class))
                .isInstanceOf(AssertionError.class);
    }

    @DisplayName("a composed constraint whose own validator fails matches the composed type")
    @Test
    void __ownValidator() {
        final var violation = violation("own");
        assertThatCode(() -> assertThatConstraintViolation(violation).hasConstraint(ValidOwnName.class))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).hasConstraint(NotNull.class))
                .isInstanceOf(AssertionError.class);
    }

    @DisplayName("a null expected type is refused")
    @Test
    void __nullExpected() {
        assertThatThrownBy(() -> assertThatConstraintViolation(violation("blank")).hasConstraint(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("expectedConstraint is null");
    }

    @DisplayName("a null violation fails")
    @Test
    void __nullActual() {
        assertThatThrownBy(() -> assertThatConstraintViolation((ConstraintViolation<Bean>) null)
                .hasConstraint(NotBlank.class))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Expecting actual not to be null");
    }

    @DisplayName("a violation without a constraint descriptor, or without an annotation, fails as a mismatch")
    @Test
    @SuppressWarnings({"unchecked"})
    void __noDescriptorOrAnnotation() {
        final ConstraintViolation<Object> noDescriptor = (ConstraintViolation<Object>) spy(ConstraintViolation.class);
        when(noDescriptor.getConstraintDescriptor()).thenReturn(null);
        assertThatThrownBy(() -> assertThatConstraintViolation(noDescriptor).hasConstraint(NotBlank.class))
                .isInstanceOf(AssertionError.class)
                .hasMessageStartingWith("[constraint]");
        final ConstraintViolation<Object> noAnnotation = (ConstraintViolation<Object>) spy(ConstraintViolation.class);
        final jakarta.validation.metadata.ConstraintDescriptor<?> descriptor =
                mock(jakarta.validation.metadata.ConstraintDescriptor.class);
        when(descriptor.getAnnotation()).thenReturn(null);
        when(noAnnotation.getConstraintDescriptor()).thenReturn(
                (jakarta.validation.metadata.ConstraintDescriptor) descriptor);
        assertThatThrownBy(() -> assertThatConstraintViolation(noAnnotation).hasConstraint(NotBlank.class))
                .isInstanceOf(AssertionError.class)
                .hasMessageStartingWith("[constraint]");
    }

    @DisplayName("the failure keeps the caller's description, overriding message and representation")
    @Test
    void __state() {
        final var violation = violation("blank");
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).as("case 42").hasConstraint(NotNull.class))
                .hasMessageStartingWith("[case 42: constraint]");
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).withFailMessage("OVERRIDE")
                .hasConstraint(NotNull.class))
                .hasMessage("[constraint] OVERRIDE");
        final var representation = new StandardRepresentation() {
            @Override
            public String toStringOf(final Object object) {
                return "repr-42-marker";
            }
        };
        assertThatThrownBy(() -> assertThatConstraintViolation(violation).withRepresentation(representation)
                .hasConstraint(NotNull.class))
                .hasMessageContaining("repr-42-marker");
    }

    @DisplayName("a comparator set for the violation does not compare the constraint type")
    @Test
    void __comparatorOfTheViolation() {
        final var violation = violation("blank");
        assertThatThrownBy(() -> assertThatConstraintViolation(violation)
                .usingComparator((a, b) -> 0)
                .hasConstraint(NotNull.class))
                .isInstanceOf(AssertionError.class)
                .hasMessageStartingWith("[constraint]");
        final java.util.Comparator<ConstraintViolation<Bean>> byMessage =
                java.util.Comparator.comparing(ConstraintViolation::getMessage);
        assertThatCode(() -> assertThatConstraintViolation(violation)
                .usingComparator(byMessage)
                .hasConstraint(NotBlank.class))
                .doesNotThrowAnyException();
    }

    @DisplayName("soft assertions collect each mismatch and go on")
    @Test
    void __soft() {
        final var softly = new SoftAssertions();
        softly.proxy(ConstraintViolationAssert.class, ConstraintViolation.class, violation("blank"))
                .hasConstraint(NotNull.class)
                .hasConstraint(Size.class)
                .hasConstraint(NotBlank.class);
        assertThat(softly.errorsCollected()).hasSize(2);
    }
}
