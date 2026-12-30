package com.github.jinahya.assertj.validation;

/*-
 * #%L
 * assertj-validation
 * %%
 * Copyright (C) 2021 - 2026 Jinahya, Inc.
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
import org.assertj.core.api.AbstractThrowableAssert;
import org.assertj.core.api.AssertFactory;
import org.assertj.core.api.CollectionAssert;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * An abstract assertion class for verifying {@link ConstraintViolationException} values, which is what a framework
 * throws when it, rather than the test, triggers validation.
 * <p>
 * The violations of an exception may come from beans of different types, while
 * {@link AbstractIterableOfConstraintViolationsAssert} is typed for one root bean type: {@link #extractingViolations()}
 * returns one with that type unknown, {@code ?}, which verifies the violations by property path, constraint and
 * message whatever their beans.
 *
 * @param <SELF> self type parameter
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@SuppressWarnings({
        "java:S119" // <SELF ...>
})
public abstract class AbstractConstraintViolationExceptionAssert<
        SELF extends AbstractConstraintViolationExceptionAssert<SELF>>
        extends AbstractThrowableAssert<SELF, ConstraintViolationException> {

    /**
     * Creates a new instance with specified arguments.
     *
     * @param actual   the actual value to verify.
     * @param selfType the self type.
     */
    protected AbstractConstraintViolationExceptionAssert(final ConstraintViolationException actual,
                                                         final Class<?> selfType) {
        super(actual, selfType);
    }

    // ------------------------------------------------------------------------------------------ constraintViolations

    /**
     * Returns an assertion on the {@code actual} exception's
     * {@link ConstraintViolationException#getConstraintViolations() constraintViolations}, with what the assertion on
     * a set of violations verifies, such as {@code hasViolationOn(path, constraint)} and {@code violationOn(path)}.
     * {@snippet lang = "java" id = "extractingViolations":
     * assertThatConstraintViolationException(thrown)
     *         .extractingViolations()
     *         .hasViolationsOnlyOn("register.arg0.name")
     *         .violationOn("register.arg0.name")
     *         .hasConstraint(NotBlank.class);
     *}
     * <p>
     * The returned assertion carries this assertion object's description, overriding message and representation. Its
     * root bean type is unknown: the violations of an exception may be of beans of several types.
     *
     * @return an assertion on the {@code actual} exception's constraint violations; on {@code null} when the exception
     *         carries no set of violations.
     * @throws AssertionError when the {@code actual} is {@code null}.
     * @see ConstraintViolationException#getConstraintViolations()
     */
    @CheckReturnValue
    public AbstractIterableOfConstraintViolationsAssert<?, ?> extractingViolations() {
        final AssertFactory<Set<ConstraintViolation<?>>, AbstractIterableOfConstraintViolationsAssert<?, ?>> factory =
                AbstractConstraintViolationExceptionAssert::assertThatViolations;
        return isNotNull()
                .extracting(ConstraintViolationException::getConstraintViolations, factory);
    }

    /**
     * Creates an assertion on specified violations of an exception.
     * <p>
     * The assertion is typed for violations of one root bean type, which the violations of an exception need not
     * share. The cast is not sound in itself: a {@code ConstraintViolation<User>} is no
     * {@code ConstraintViolation<Object>}, and its {@code getRootBeanClass()} would claim {@code Class<Object>} while
     * returning {@code User.class}. It is contained by returning the assertion with its root bean type unknown,
     * {@code ?}: no caller can then pass a value or a class as one of {@code Object}, and the checks that take one,
     * such as {@code hasRootBean(..)} and {@code hasRootBeanClass(..)}, only compare it.
     *
     * @param violations the violations; may be {@code null}.
     * @return an assertion on {@code violations}.
     */
    @SuppressWarnings({"unchecked"})
    private static AbstractIterableOfConstraintViolationsAssert<?, ?> assertThatViolations(
            final Set<ConstraintViolation<?>> violations) {
        return new IterableOfConstraintViolationsAssert<>((Set<ConstraintViolation<Object>>) (Set<?>) violations);
    }

    /**
     * Extracts an assertion for verifying the {@code actual} exception's
     * {@link ConstraintViolationException#getConstraintViolations() constraintViolations}, as a plain collection.
     *
     * @return a collection assertion for the {@code actual} exception's constraint violations.
     * @see ConstraintViolationException#getConstraintViolations()
     * @deprecated Use {@link #extractingViolations()}, which verifies the violations by property path and constraint.
     */
    @Deprecated(since = "0.7.3")
    @CheckReturnValue
    public CollectionAssert<ConstraintViolation<?>> extractingConstraintViolations() {
        return isNotNull()
                .extracting(ConstraintViolationException::getConstraintViolations, CollectionAssert::new);
    }

    /**
     * Verifies that the {@code actual} exception carries at least one constraint violation whose
     * {@link ConstraintViolation#getPropertyPath() propertyPath}, as a string, is equal to specified value.
     *
     * @param expectedPropertyPath the expected property path, e.g., {@code "name"} or {@code "greet.arg0"}.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null} or carries no violation on
     *                        {@code expectedPropertyPath}.
     */
    public SELF hasViolationOn(final String expectedPropertyPath) {
        Objects.requireNonNull(expectedPropertyPath, "expectedPropertyPath is null");
        isNotNull();
        final Set<ConstraintViolation<?>> violations = actual.getConstraintViolations();
        if (violations == null || violations.stream().noneMatch(Violations.on(expectedPropertyPath, null))) {
            throw assertionError(ValidationAssertMessages.shouldHaveViolationOn(
                    actual,
                    expectedPropertyPath,
                    null,
                    null,
                    violations == null ? null : List.copyOf(violations)
            ));
        }
        return myself;
    }
}
