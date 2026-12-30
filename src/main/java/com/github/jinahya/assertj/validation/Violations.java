package com.github.jinahya.assertj.validation;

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
import jakarta.validation.metadata.ConstraintDescriptor;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Matches constraint violations by their property path and constraint, and lists them for failure messages; shared by
 * the assertions on a violation, on violations, and on a {@link jakarta.validation.ConstraintViolationException}.
 */
final class Violations {

    /**
     * Returns the property path of specified violation, as a string.
     *
     * @param violation the violation.
     * @return the property path of {@code violation}, as a string; {@code ""} for a violation of the bean itself.
     */
    static String pathOf(final ConstraintViolation<?> violation) {
        return String.valueOf(violation.getPropertyPath());
    }

    /**
     * Returns the annotation type of the constraint specified violation reports.
     *
     * @param violation the violation.
     * @return the annotation type of the constraint; {@code null} when the violation has no constraint descriptor, or
     *         its descriptor has no annotation.
     */
    static Class<? extends Annotation> constraintTypeOf(final ConstraintViolation<?> violation) {
        final ConstraintDescriptor<?> descriptor = violation.getConstraintDescriptor();
        if (descriptor == null) {
            return null;
        }
        final Annotation annotation = descriptor.getAnnotation();
        return annotation == null ? null : annotation.annotationType();
    }

    /**
     * Returns a predicate matching the violations on specified property path and, unless {@code null}, of specified
     * constraint, which is compared exactly.
     *
     * @param path       the property path, as a string.
     * @param constraint the annotation type of the constraint; {@code null} for any.
     * @return a predicate of violations.
     */
    static Predicate<ConstraintViolation<?>> on(final String path, final Class<? extends Annotation> constraint) {
        Objects.requireNonNull(path, "path is null");
        return v -> path.equals(pathOf(v)) && (constraint == null || constraint.equals(constraintTypeOf(v)));
    }

    /**
     * Returns the name of specified annotation type, as AssertJ's standard representation shows a class.
     *
     * @param type the type; may be {@code null}.
     * @return the name of {@code type}.
     */
    static String nameOf(final Class<?> type) {
        if (type == null) {
            return "null";
        }
        final String canonicalName = type.getCanonicalName();
        return canonicalName == null ? type.getName() : canonicalName;
    }

    /**
     * Lists specified violations, one entry each, with its property path, constraint and message.
     *
     * @param violations the violations.
     * @return a list of {@code violations}, each entry's lines indented by two spaces; {@code "  (none)"} when empty.
     */
    static String list(final List<? extends ConstraintViolation<?>> violations) {
        if (violations.isEmpty()) {
            return "  (none)";
        }
        final String n = System.lineSeparator();
        return violations.stream()
                .map(v -> "  -> propertyPath: " + pathOf(v) + n
                          + "     constraint  : " + nameOf(constraintTypeOf(v)) + n
                          + "     message     : " + v.getMessage())
                .collect(Collectors.joining(n));
    }

    private Violations() {
        throw new AssertionError("instantiation is not allowed");
    }
}
