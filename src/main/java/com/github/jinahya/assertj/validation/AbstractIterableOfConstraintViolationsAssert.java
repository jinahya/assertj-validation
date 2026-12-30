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
import org.assertj.core.api.AbstractIterableAssert;
import org.assertj.core.api.AssertFactory;
import org.assertj.core.description.Description;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * An abstract assertion class for verifying an {@link Iterable} of {@link jakarta.validation.ConstraintViolation}
 * values, the shape that {@link jakarta.validation.Validator#validate(Object, Class[]) Validator.validate} and its
 * siblings return.
 * <p>
 * Beside the collection vocabulary it inherits, it verifies which violations there are, by property path and
 * constraint:
 * {@snippet lang = "java" id = "violations":
 * assertThatConstraintViolations(violations)
 *         .hasViolationsOnlyOn("name", "age")
 *         .hasViolationOn("name", NotBlank.class)
 *         .doesNotHaveViolationOn("age", NotNull.class);
 * assertThatConstraintViolations(violations)
 *         .violationOn("name")
 *         .hasMessageTemplate("{jakarta.validation.constraints.NotBlank.message}");
 *}
 * <p>
 * A property path is matched by its string, e.g. {@code "name"}, {@code "addresses[0].city"}, or {@code ""} for the
 * bean itself; the navigated violation's {@code extractingPropertyPath()} verifies it node by node. A constraint is
 * matched by its exact annotation type, as {@link AbstractConstraintViolationAssert#hasConstraint(Class)} does.
 *
 * @param <SELF> self type parameter
 * @param <T>    root bean type parameter
 */
@SuppressWarnings({
        "java:S119" // <SELF>
})
public abstract class AbstractIterableOfConstraintViolationsAssert<
        SELF extends AbstractIterableOfConstraintViolationsAssert<SELF, T>, T>
        extends AbstractIterableAssert<
        SELF, Iterable<? extends ConstraintViolation<T>>, ConstraintViolation<T>, ConstraintViolationAssert<T>> {

    /**
     * Creates a new instance with specified arguments.
     *
     * @param actual   the actual value to verify.
     * @param selfType a class of {@code SELF}.
     */
    protected AbstractIterableOfConstraintViolationsAssert(final Iterable<? extends ConstraintViolation<T>> actual,
                                                           final Class<?> selfType) {
        super(actual, selfType);
    }

    /**
     * Creates an assertion for specified element.
     * <p>
     * AssertJ 4 declares this method, and builds every element assertion through it; on AssertJ 3 it overrides nothing
     * and serves {@code toAssert(ConstraintViolation, String)} and {@link #violationOn(String)}.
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

    // ----------------------------------------------------------------------------------------------------- violations

    /**
     * Returns the {@code actual} violations, in iteration order, read once.
     *
     * @return a list of the {@code actual} violations.
     * @throws AssertionError when the {@code actual} is {@code null}, or contains {@code null}.
     */
    private List<ConstraintViolation<T>> violations() {
        isNotNull();
        final List<ConstraintViolation<T>> violations = new ArrayList<>();
        for (final ConstraintViolation<T> violation : actual) {
            if (violation == null) {
                throw assertionError(ValidationAssertMessages.shouldNotContainNullViolation(violations.size()));
            }
            violations.add(violation);
        }
        return violations;
    }

    private List<ConstraintViolation<T>> matching(final List<ConstraintViolation<T>> violations,
                                                  final Predicate<ConstraintViolation<?>> predicate) {
        return violations.stream().filter(predicate).toList();
    }

    private SELF hasViolationMatching(final String path, final Class<? extends Annotation> constraint,
                                      final String message) {
        final Predicate<ConstraintViolation<?>> on = Violations.on(path, constraint);
        final List<ConstraintViolation<T>> violations = violations();
        if (violations.stream().noneMatch(v -> on.test(v) && (message == null || message.equals(v.getMessage())))) {
            throw assertionError(
                    ValidationAssertMessages.shouldHaveViolationOn(null, path, constraint, message, violations));
        }
        return myself;
    }

    /**
     * Verifies that the {@code actual} violations include one on specified property path.
     *
     * @param path the property path, as a string, e.g. {@code "name"}.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, or has no violation on {@code path}.
     */
    public SELF hasViolationOn(final String path) {
        Objects.requireNonNull(path, "path is null");
        return hasViolationMatching(path, null, null);
    }

    /**
     * Verifies that the {@code actual} violations include one on specified property path, of specified constraint.
     *
     * @param path       the property path, as a string, e.g. {@code "name"}.
     * @param constraint the annotation type of the constraint, compared exactly.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, or has no violation on {@code path} of
     *                        {@code constraint}.
     * @see AbstractConstraintViolationAssert#hasConstraint(Class)
     */
    public SELF hasViolationOn(final String path, final Class<? extends Annotation> constraint) {
        Objects.requireNonNull(path, "path is null");
        Objects.requireNonNull(constraint, "constraint is null");
        return hasViolationMatching(path, constraint, null);
    }

    /**
     * Verifies that the {@code actual} violations include one on specified property path, with specified interpolated
     * message. Other violations on the path may have other messages.
     *
     * @param path    the property path, as a string, e.g. {@code "name"}.
     * @param message the interpolated message, compared exactly.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, or has no violation on {@code path} with
     *                        {@code message}.
     * @see ConstraintViolation#getMessage()
     */
    public SELF hasViolationWithMessageOn(final String path, final String message) {
        Objects.requireNonNull(path, "path is null");
        Objects.requireNonNull(message, "message is null");
        return hasViolationMatching(path, null, message);
    }

    private SELF doesNotHaveViolationMatching(final String path, final Class<? extends Annotation> constraint) {
        final List<ConstraintViolation<T>> matches = matching(violations(), Violations.on(path, constraint));
        if (!matches.isEmpty()) {
            throw assertionError(ValidationAssertMessages.shouldNotHaveViolationOn(path, constraint, matches));
        }
        return myself;
    }

    /**
     * Verifies that the {@code actual} violations include none on specified property path.
     *
     * @param path the property path, as a string, e.g. {@code "name"}.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, or has a violation on {@code path}.
     */
    public SELF doesNotHaveViolationOn(final String path) {
        Objects.requireNonNull(path, "path is null");
        return doesNotHaveViolationMatching(path, null);
    }

    /**
     * Verifies that the {@code actual} violations include none on specified property path of specified constraint.
     * Violations of other constraints on the path are allowed.
     *
     * @param path       the property path, as a string, e.g. {@code "name"}.
     * @param constraint the annotation type of the constraint, compared exactly.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, or has a violation on {@code path} of
     *                        {@code constraint}.
     */
    public SELF doesNotHaveViolationOn(final String path, final Class<? extends Annotation> constraint) {
        Objects.requireNonNull(path, "path is null");
        Objects.requireNonNull(constraint, "constraint is null");
        return doesNotHaveViolationMatching(path, constraint);
    }

    /**
     * Verifies that the property paths of the {@code actual} violations are exactly specified ones, in any order: each
     * path has a violation, and no violation is on another path. Several violations on a path, and a path given twice,
     * count once; no path means no violation.
     *
     * @param paths the property paths, as strings.
     * @return this assertion object.
     * @throws AssertionError when the {@code actual} is {@code null}, a path has no violation, or a violation is on
     *                        another path.
     */
    public SELF hasViolationsOnlyOn(final String... paths) {
        Objects.requireNonNull(paths, "paths is null");
        final Set<String> expected = new TreeSet<>();
        for (final String path : paths) {
            expected.add(Objects.requireNonNull(path, "paths contains null"));
        }
        final List<ConstraintViolation<T>> violations = violations();
        final Set<String> violated = new TreeSet<>();
        violations.forEach(v -> violated.add(Violations.pathOf(v)));
        final Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(violated);
        final Set<String> unexpected = new TreeSet<>(violated);
        unexpected.removeAll(expected);
        if (!missing.isEmpty() || !unexpected.isEmpty()) {
            throw assertionError(
                    ValidationAssertMessages.shouldHaveViolationsOnlyOn(expected, missing, unexpected, violations));
        }
        return myself;
    }

    private ConstraintViolationAssert<T> singleViolationMatching(final String path,
                                                                 final Class<? extends Annotation> constraint) {
        final AssertFactory<ConstraintViolation<T>, ConstraintViolationAssert<T>> factory = this::toAssert;
        // AssertJ's main gives extracting(..)'s origin the description "extracting" when it has none
        final Description before = getWritableAssertionInfo().description();
        try {
            return extracting(a -> {
                final List<ConstraintViolation<T>> violations = violations();
                final List<ConstraintViolation<T>> matches = matching(violations, Violations.on(path, constraint));
                if (matches.size() != 1) {
                    throw assertionError(
                            ValidationAssertMessages.shouldHaveSingleViolationOn(path, constraint, matches,
                                                                                 violations));
                }
                return matches.get(0);
            }, factory);
        } finally {
            getWritableAssertionInfo().description(before);
        }
    }

    /**
     * Navigates to the only one of the {@code actual} violations on specified property path, returning an assertion for
     * it which carries this assertion's description, representation and overriding error message.
     * {@snippet lang = "java" id = "violationOn":
     * assertThatConstraintViolations(violations)
     *         .violationOn("name")
     *         .hasConstraint(NotBlank.class)
     *         .extractingPropertyPath()
     *         .extractingPropertyNode(0)
     *         .hasName("name");
     *}
     *
     * @param path the property path, as a string, e.g. {@code "name"}.
     * @return an assertion for the violation on {@code path}.
     * @throws AssertionError when the {@code actual} is {@code null}, or has no violation, or several, on {@code path};
     *                        {@link #violationOn(String, Class)} tells several apart by constraint.
     */
    @CheckReturnValue
    public ConstraintViolationAssert<T> violationOn(final String path) {
        Objects.requireNonNull(path, "path is null");
        return singleViolationMatching(path, null);
    }

    /**
     * Navigates to the only one of the {@code actual} violations on specified property path of specified constraint,
     * returning an assertion for it which carries this assertion's description, representation and overriding error
     * message.
     *
     * @param path       the property path, as a string, e.g. {@code "name"}.
     * @param constraint the annotation type of the constraint, compared exactly.
     * @return an assertion for the violation on {@code path} of {@code constraint}.
     * @throws AssertionError when the {@code actual} is {@code null}, or has no violation, or several, on {@code path}
     *                        of {@code constraint}.
     */
    @CheckReturnValue
    public ConstraintViolationAssert<T> violationOn(final String path, final Class<? extends Annotation> constraint) {
        Objects.requireNonNull(path, "path is null");
        Objects.requireNonNull(constraint, "constraint is null");
        return singleViolationMatching(path, constraint);
    }
}
