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

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Failure messages of this module's assertions.
 * <p>
 * Each message that is not assertj-core's own is created by a {@code shouldXxx(..)} method, as an
 * {@link ErrorMessageFactory} for {@link AbstractAssert}'s {@code assertionError(..)}, so that its arguments are
 * formatted with the assertion's {@link Representation}, as in assertj-core's own messages. The factories are
 * package-private on purpose; see the analysis of issue #35.
 */
final class ValidationAssertMessages {

    /**
     * A message with access to {@link BasicErrorMessageFactory}'s protected {@code unquotedString(..)}.
     */
    private static final class Message
            extends BasicErrorMessageFactory {

        private static CharSequence unquoted(final String string) {
            return unquotedString(string);
        }

        private Message(final String format, final Object... arguments) {
            super(format, arguments);
        }
    }

    /**
     * Creates a message for violations of which none is on an expected property path, and, unless {@code null}, of an
     * expected constraint and with an expected message.
     *
     * @param subject    what carries the violations, e.g. a {@link ConstraintViolationException}, shown before them;
     *                   {@code null} when the violations are the subject.
     * @param path       the expected property path.
     * @param constraint the expected annotation type of the constraint; {@code null} for any.
     * @param message    the expected interpolated message; {@code null} for any.
     * @param violations the violations; {@code null} when the subject carries no set of violations, shown as
     *                   {@code (none)}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveViolationOn(final Object subject, final String path,
                                                     final Class<? extends Annotation> constraint,
                                                     final String message,
                                                     final List<? extends ConstraintViolation<?>> violations) {
        final StringBuilder format = new StringBuilder();
        final List<Object> arguments = new ArrayList<>();
        if (subject != null) {
            format.append("%nExpecting%n  %s%nto have a constraint violation on%n  %s");
            arguments.add(subject);
        } else {
            format.append("%nExpecting a constraint violation on%n  %s");
        }
        arguments.add(path);
        if (constraint != null) {
            format.append("%nof constraint%n  %s");
            arguments.add(Message.unquoted(Violations.nameOf(constraint)));
        }
        if (message != null) {
            format.append("%nwith message%n  %s");
            arguments.add(message);
        }
        format.append("%nbut had%n%s");
        arguments.add(Message.unquoted(Violations.list(violations == null ? List.of() : violations)));
        return new Message(format.toString(), arguments.toArray());
    }

    /**
     * Creates a message for violations of which some are on a property path, and, unless {@code null}, of a constraint,
     * where none is expected.
     *
     * @param path       the property path.
     * @param constraint the annotation type of the constraint; {@code null} for any.
     * @param matches    the violations on {@code path}, of {@code constraint}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldNotHaveViolationOn(final String path, final Class<? extends Annotation> constraint,
                                                        final List<? extends ConstraintViolation<?>> matches) {
        return constraint == null
                ? new Message("%nExpecting no constraint violation on%n  %s%nbut had%n%s",
                              path, Message.unquoted(Violations.list(matches)))
                : new Message("%nExpecting no constraint violation on%n  %s%nof constraint%n  %s%nbut had%n%s",
                              path, Message.unquoted(Violations.nameOf(constraint)),
                              Message.unquoted(Violations.list(matches)));
    }

    /**
     * Creates a message for violations whose property paths are not exactly the expected ones.
     *
     * @param expected   the expected property paths.
     * @param missing    the expected property paths no violation is on.
     * @param unexpected the property paths of violations which are not expected.
     * @param violations the violations.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveViolationsOnlyOn(final Collection<String> expected,
                                                          final Collection<String> missing,
                                                          final Collection<String> unexpected,
                                                          final List<? extends ConstraintViolation<?>> violations) {
        final StringBuilder format = new StringBuilder("%nExpecting constraint violations on%n  %s%nonly, but");
        final List<Object> arguments = new ArrayList<>();
        arguments.add(expected);
        if (!missing.isEmpty()) {
            format.append("%nhad none on%n  %s");
            arguments.add(missing);
        }
        if (!unexpected.isEmpty()) {
            format.append("%nhad some on%n  %s");
            arguments.add(unexpected);
        }
        format.append("%namong%n%s");
        arguments.add(Message.unquoted(Violations.list(violations)));
        return new Message(format.toString(), arguments.toArray());
    }

    /**
     * Creates a message for violations of which not exactly one is on a property path, and, unless {@code null}, of a
     * constraint.
     *
     * @param path       the property path.
     * @param constraint the annotation type of the constraint; {@code null} for any.
     * @param matches    the violations on {@code path}, of {@code constraint}.
     * @param violations all the violations.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldHaveSingleViolationOn(final String path,
                                                           final Class<? extends Annotation> constraint,
                                                           final List<? extends ConstraintViolation<?>> matches,
                                                           final List<? extends ConstraintViolation<?>> violations) {
        final StringBuilder format = new StringBuilder("%nExpecting exactly one constraint violation on%n  %s");
        final List<Object> arguments = new ArrayList<>();
        arguments.add(path);
        if (constraint != null) {
            format.append("%nof constraint%n  %s");
            arguments.add(Message.unquoted(Violations.nameOf(constraint)));
        }
        if (matches.isEmpty()) {
            format.append("%nbut had none, among%n%s");
            arguments.add(Message.unquoted(Violations.list(violations)));
        } else {
            format.append("%nbut had %s%n%s");
            arguments.add(matches.size());
            arguments.add(Message.unquoted(Violations.list(matches)));
        }
        return new Message(format.toString(), arguments.toArray());
    }

    /**
     * Creates a message for violations which contain a {@code null}.
     *
     * @param index the index of the first {@code null}.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldNotContainNullViolation(final int index) {
        return new Message("%nExpecting constraint violations without null, but had null at index %s", index);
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

    /**
     * Creates a message for a validation whose violations are not as expected: some where none is expected, or none
     * where some are expected.
     *
     * @param subject       what was validated, as pairs of a label and a value, e.g. {@code "actual", actual}; each pair
     *                      is shown on a line of its own, the labels aligned, the values formatted with the
     *                      representation.
     * @param groups        the targeted groups.
     * @param expectedEmpty {@code true} when no violation is expected; {@code false} when some are.
     * @param violations    the violations.
     * @return a factory of the message.
     */
    static ErrorMessageFactory shouldBeValid(final Object[] subject, final Class<?>[] groups,
                                             final boolean expectedEmpty,
                                             final List<? extends ConstraintViolation<?>> violations) {
        Objects.requireNonNull(subject, "subject is null");
        if (subject.length % 2 != 0) {
            throw new IllegalArgumentException("subject is not of label/value pairs: " + subject.length);
        }
        int width = 0;
        for (int i = 0; i < subject.length; i += 2) {
            width = Math.max(width, String.valueOf(subject[i]).length());
        }
        final StringBuilder format = new StringBuilder(
                expectedEmpty ? "%nExpecting no constraint violation while validating"
                              : "%nExpecting a constraint violation while validating");
        final List<Object> arguments = new ArrayList<>();
        for (int i = 0; i < subject.length; i += 2) {
            // the label is text, not a value: it goes in the format, not through the representation, its '%' escaped
            format.append("%n  ").append(String.format("%-" + width + "s", subject[i]).replace("%", "%%"))
                    .append(": %s");
            arguments.add(subject[i + 1]);
        }
        format.append("%ntargeting groups%n  %s");
        arguments.add(Arrays.asList(groups));
        if (expectedEmpty) {
            format.append("%nbut had%n%s");
            arguments.add(Message.unquoted(Violations.list(violations)));
        } else {
            format.append("%nbut had none");
        }
        return new Message(format.toString(), arguments.toArray());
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
