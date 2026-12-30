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
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assert;
import org.assertj.core.error.BasicErrorMessageFactory;
import org.assertj.core.error.ErrorMessageFactory;
import org.assertj.core.presentation.Representation;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Failure messages of this module's assertions.
 * <p>
 * Each message that is not assertj-core's own is created by a {@code shouldXxx(..)} method, as an
 * {@link ErrorMessageFactory} for {@link AbstractAssert}'s {@code assertionError(..)}, so that its arguments are formatted
 * with the assertion's {@link Representation}, as in assertj-core's own messages. The factories are package-private on
 * purpose; see the analysis of issue #35.
 */
final class ValidationAssertMessages {

    /**
     * A message with access to {@link BasicErrorMessageFactory}'s protected {@code unquotedString(..)}.
     */
    private static final class Message extends BasicErrorMessageFactory {

        private static CharSequence unquoted(final String string) {
            return unquotedString(string);
        }

        private Message(final String format, final Object... arguments) {
            super(format, arguments);
        }
    }

    /**
     * Creates a message for a {@link ConstraintViolationException} carrying no violation on an expected property path.
     *
     * @param actual                the exception.
     * @param expectedPropertyPath  the expected property path.
     * @param violatedPropertyPaths the property paths of the violations the exception carries; {@code null} when it
     *                              carries no set of violations, shown as {@code (none)}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveViolationOn(final ConstraintViolationException actual,
                                                     final String expectedPropertyPath,
                                                     final List<String> violatedPropertyPaths) {
        return new Message(
                "%nExpecting%n  %s%nto have a constraint violation on%n  %s%nbut had violations on%n  %s",
                actual,
                expectedPropertyPath,
                violatedPropertyPaths == null ? Message.unquoted("(none)") : violatedPropertyPaths
        );
    }

    /**
     * Creates a message for an executable that has no parameter at an index.
     *
     * @param index          the index.
     * @param executableName the name of the executable.
     * @param size           the number of parameters the executable has.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveParameterAt(final int index, final String executableName, final int size) {
        return new Message(
                "%nExpecting a parameter at index %s of%n  %s%nbut it has %s parameter(s)",
                index,
                executableName,
                size
        );
    }

    /**
     * Creates a message for an iterable of path nodes that has no node at an index.
     *
     * @param index the index.
     * @param nodes the iterable of path nodes, e.g. a {@link Path}; shown by its own {@code toString()}, since the
     *              representation would iterate an iterable that does not override it, and it may be iterable only
     *              once.
     * @param size  the number of nodes in {@code nodes}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveNodeAt(final int index, final Iterable<? extends Path.Node> nodes,
                                                final int size) {
        return new Message(
                "%nExpecting a node at index %s of%n  %s%nbut it has %s node(s)",
                index,
                Message.unquoted(String.valueOf(nodes)),
                size
        );
    }

    /**
     * Creates a message for a path node that cannot be narrowed to a node type, since it is of another kind.
     *
     * @param subject      what the node is, e.g. {@code "the node at index 0"}; part of the message, not an argument.
     * @param node         the node.
     * @param expectedKind the kind of {@code nodeType}.
     * @param nodeType     the node type.
     * @param actualKind   the kind of {@code node}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldBeOfKind(final String subject, final Path.Node node,
                                              final ElementKind expectedKind, final Class<? extends Path.Node> nodeType,
                                              final ElementKind actualKind) {
        return new Message(
                "%nExpecting %s%n  %s%nto be of kind%n  %s%nso that it can be narrowed to %s, but its kind is%n  %s",
                Message.unquoted(subject),
                node,
                expectedKind,
                Message.unquoted(nodeType.getSimpleName()),
                actualKind
        );
    }

    static String format(final ConstraintViolation<?> violation) {
        Objects.requireNonNull(violation, "violation is null");
        return String.format(
                "message        : %1$s%n" +
                "propertyPath   : %2$s%n" +
                "rootBeanClass  : %3$s%n" +
                "messageTemplate: %4$s",
                violation.getMessage(),
                violation.getPropertyPath(),
                violation.getRootBeanClass(),
                violation.getMessageTemplate()
        );
    }

    static String format(final Set<? extends ConstraintViolation<?>> violations) {
        if (Objects.requireNonNull(violations, "violations is null").isEmpty()) {
            throw new IllegalArgumentException("empty violations");
        }
        // each entry is bulleted, and its following lines are indented to the width of the bullet, so they line up
        return violations.stream()
                .map(v -> format(v).lines().collect(Collectors.joining(System.lineSeparator() + "\t   ", "\t-> ", "")))
                .collect(Collectors.joining(System.lineSeparator()));
    }

    static String formatValidationFailure(final Representation representation, final Class<?>[] groups,
                                          final Set<? extends ConstraintViolation<?>> violations,
                                          final boolean expectedEmpty, final Object[] subject) {
        final StringBuilder message = new StringBuilder(
                String.format("%nThe set of constraint violations resulted while validating%n"));
        for (int i = 0; i < subject.length; i += 2) {
            message.append(String.format("\t%1$s: %2$s%n", subject[i], representation.toStringOf(subject[i + 1])));
        }
        message.append(String.format(
                "targeting%n\tgroups: %1$s%n",
                representation.toStringOf(Arrays.asList(groups))
        ));
        message.append(expectedEmpty
                               ? String.format(
                "expected to be empty but contains %1$d element(s)%n%2$s",
                violations.size(),
                format(violations)
        )
                               : "expected to be not empty but empty");
        return message.toString();
    }

    /**
     * Describes specified assertion, navigated to an attribute, by the name of the attribute, so that its failure says
     * which attribute differed.
     * <p>
     * A description the assertion already carries, set by the caller on the assertion it navigated from, is kept and
     * followed by the attribute name: {@code [case 42: invalidValue]}.
     * <p>
     * A comparator the caller set on the assertion it navigated from, which {@code extracting(..)} hands over, is
     * dropped: it compares the actual value of that assertion, not the attribute, which a {@code has…(expected)} check
     * compares by its own semantics, such as equality or identity.
     *
     * @param navigated the assertion navigated to the attribute.
     * @param attribute the name of the attribute.
     * @param <A>       assertion type parameter
     * @return {@code navigated}, described.
     */
    static <A extends Assert<?, ?>> A describedAsAttribute(final A navigated, final String attribute) {
        Objects.requireNonNull(navigated, "navigated is null");
        Objects.requireNonNull(attribute, "attribute is null");
        final String description = navigated instanceof AbstractAssert<?, ?>
                ? ((AbstractAssert<?, ?>) navigated).descriptionText()
                : null;
        // the text goes in as an argument, so that a '%' in the caller's description is not a format specifier
        navigated.as("%s", description == null || description.isEmpty() ? attribute : description + ": " + attribute);
        navigated.usingDefaultComparator();
        return navigated;
    }

    private ValidationAssertMessages() {
        throw new AssertionError("instantiation is not allowed");
    }
}
