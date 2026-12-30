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
import org.assertj.core.api.AssertFactory;
import org.assertj.core.description.Description;

/**
 * A class for verifying iterables of {@link ConstraintViolation}s.
 *
 * @param <T> root bean type parameter
 */
public class IterableOfConstraintViolationsAssert<T>
        extends AbstractIterableOfConstraintViolationsAssert<IterableOfConstraintViolationsAssert<T>, T> {

    /**
     * Creates a new instance with specified arguments.
     *
     * @param actual the actual value to verify.
     */
    public IterableOfConstraintViolationsAssert(final Iterable<? extends ConstraintViolation<T>> actual) {
        super(actual, IterableOfConstraintViolationsAssert.class);
    }

    /**
     * Creates an assertion for specified element.
     * <p>
     * AssertJ 4 declares this method, and builds every element assertion through it; on AssertJ 3 it overrides nothing
     * and serves {@link #toAssert(ConstraintViolation, String)}.
     *
     * @param value the element.
     * @return an assertion for {@code value}.
     */
    @SuppressWarnings({
            "java:S1161" // @Override; it overrides nothing on AssertJ 3
    })
    protected ConstraintViolationAssert<T> toAssert(final ConstraintViolation<T> value) {
        return new ConstraintViolationAssert<>(value);
    }

    /**
     * Creates an assertion for specified element, navigated to by {@code first()}, {@code last()}, {@code element(..)}
     * or {@code singleElement()}, carrying this assertion's state.
     * <p>
     * The element assertion is created through {@code extracting(..)}, which hands it this assertion's description,
     * representation and overriding error message, as the implementation of this method in AssertJ's {@code main}
     * (4.0) does. A {@code null} {@code actual}, where AssertJ's {@code main} creates a placeholder after a failed soft
     * navigation, gets a plain assertion, since {@code extracting(..)} would fail on it again. The description of this
     * assertion is left as it was: AssertJ's {@code main} gives {@code extracting(..)}'s origin the description
     * {@code "extracting"} when it has none.
     *
     * @param value       the element.
     * @param description the description of the navigation, e.g. {@code "check first element"}.
     * @return an assertion for {@code value}.
     */
    @Override
    protected ConstraintViolationAssert<T> toAssert(final ConstraintViolation<T> value, final String description) {
        if (actual == null) {
            return toAssert(value).describedAs(description);
        }
        final AssertFactory<ConstraintViolation<T>, ConstraintViolationAssert<T>> factory = this::toAssert;
        final Description before = getWritableAssertionInfo().description();
        final ConstraintViolationAssert<T> navigated;
        try {
            navigated = extracting(a -> value, factory);
        } finally {
            getWritableAssertionInfo().description(before);
        }
        return navigated.describedAs(description);
    }

    @Override
    protected IterableOfConstraintViolationsAssert<T> newAbstractIterableAssert(
            final Iterable<? extends ConstraintViolation<T>> iterable) {
        return new IterableOfConstraintViolationsAssert<>(iterable);
    }
}
