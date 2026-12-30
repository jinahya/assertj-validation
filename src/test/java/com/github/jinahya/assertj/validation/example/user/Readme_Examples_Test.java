package com.github.jinahya.assertj.validation.example.user;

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

import com.github.jinahya.assertj.validation.BeanAssert;
import com.github.jinahya.assertj.validation.example.service.Greeter;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatBean;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatBeanDescriptor;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolation;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolationException;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstraintViolations;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatConstructor;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatPath;
import static com.github.jinahya.assertj.validation.ValidationAssertions.assertThatProperty;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the Java examples of {@code README.md}, and checks that the README shows them as they are here.
 * <p>
 * Each example of the README is preceded by {@code <!-- snippet: id -->}, and its code is the region {@code id} here,
 * between {@code // @start region=id} and {@code // @end region=id}, compared line by line after removing the common
 * indentation and trailing whitespace. An {@code import} line of an example is not part of a region, since imports
 * can't be inside a method; it must be one of this file's imports instead, or, for a wildcard import, this file must
 * import from the same class or package, as an IDE's import optimization leaves it. Change an example in both places,
 * or {@link #readmeShowsTheExamplesAsTheyAreHere()} fails.
 */
@SuppressWarnings({
        "java:S1481", // unused local variables of the examples
        "java:S2699"  // examples, asserting by themselves
})
class Readme_Examples_Test {

    @DisplayName("the README's usage example runs")
    @Test
    void usages() throws ReflectiveOperationException {
        final var user = User.of("Jane", 28); // valid, but too young for the Senior group
        final var greeter = new Greeter("Jane");
        final Method method = Greeter.class.getMethod(Greeter.METHOD_NAME_GREET, String.class, int.class);
        final Constructor<Greeter> constructor = Greeter.class.getConstructor(String.class);
        final var createdObject = new Greeter("   ");
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            final Validator validator = factory.getValidator();
            final Set<ConstraintViolation<User>> violations = validator.validate(User.of(null, 28));
            final ConstraintViolation<User> violation = violations.iterator().next();
            final var thrown = new ConstraintViolationException(violations);
            // @formatter:off
            // @start region=usages
            // beans, and their properties
            assertThatBean(user).isValid();
            assertThatBean(user).targetingGroups(Senior.class).isNotValid();
            assertThatBean(user).hasValidProperty("name");

            // a value, against the constraints of a property, without a bean
            assertThatProperty("").isNotValidFor(User.class, "name");

            // executables
            assertThatBean(greeter).hasValidParameters(method, "world", 1);
            assertThatConstructor(constructor).doesNotHaveValidReturnValue(createdObject);

            // what validation produced
            assertThatConstraintViolations(violations)
                    .filteredOn(v -> v.getPropertyPath().toString().equals("name"))
                    .first()
                    .hasMessageTemplate("{jakarta.validation.constraints.NotBlank.message}");
            assertThatConstraintViolationException(thrown).hasViolationOn("name");
            assertThatPath(violation.getPropertyPath()).extractingPropertyNode(0).hasName("name");

            // metadata
            assertThatBeanDescriptor(validator.getConstraintsForClass(User.class))
                    .extractingConstraintsForProperty("name")
                    .hasConstraints();
            // @end region=usages
            // @formatter:on
        }
    }

    @DisplayName("the README's validator example runs")
    @Test
    void validators() {
        final var user = User.newValidUser();
        // @start region=validators
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            assertThatBean(user).usingValidatorFactory(factory).isValid();
            assertThatBean(user).usingValidator(factory.getValidator()).isValid();
        }
        // @end region=validators
    }

    @DisplayName("the README's soft-assertion example reports both failures")
    @Test
    void softAssertions() {
        final var user = User.of("Jane", -1); // the age makes both checks fail
        assertThatThrownBy(() -> {
            // @start region=soft-assertions
            SoftAssertions softly = new SoftAssertions();
            softly.proxy(BeanAssert.class, Object.class, user).isValid();
            softly.proxy(BeanAssert.class, Object.class, user).hasValidProperty("age");
            softly.assertAll(); // reports both
            // @end region=soft-assertions
        })
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Multiple Failures (2 failures)");
    }

    @DisplayName("the README's soft-navigation example runs")
    @Test
    void softNavigation() {
        final ConstraintViolation<User> violation;
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            violation = factory.getValidator().validate(User.of(null, 28)).iterator().next();
        }
        final var softly = new SoftAssertions();
        // @start region=soft-navigation
        softly.check(() -> assertThatConstraintViolation(violation).extractingPropertyPath().hasSize(1));
        // @end region=soft-navigation
        softly.assertAll();
    }

    // ---------------------------------------------------------------------------------------------------------- sync

    private static final Path BASEDIR = Path.of(System.getProperty("basedir", "."));

    private static final Path README = BASEDIR.resolve("README.md");

    private static final Path SOURCE = BASEDIR.resolve(
            "src/test/java/" + Readme_Examples_Test.class.getName().replace('.', '/') + ".java");

    private static final Pattern README_SNIPPET = Pattern.compile(
            "<!-- snippet: ([\\w-]+) -->[ \\t]*\\R```java[ \\t]*\\R(.*?)^```[ \\t]*$",
            Pattern.DOTALL | Pattern.MULTILINE);

    /**
     * An opening fence of a Java block, marked or not, with backticks or tildes.
     */
    private static final Pattern README_JAVA_FENCE = Pattern.compile(
            "^[ \\t]{0,3}(```|~~~)[ \\t]*java[ \\t]*$", Pattern.MULTILINE);

    private static final Pattern SOURCE_REGION = Pattern.compile(
            "^[ \\t]*// @start region=([\\w-]+)\\R(.*?)^[ \\t]*// @end region=\\1$",
            Pattern.DOTALL | Pattern.MULTILINE);

    @DisplayName("the README shows each example as it is here, and no other")
    @Test
    void readmeShowsTheExamplesAsTheyAreHere() throws IOException {
        final var readme = Files.readString(README);
        final var source = Files.readString(SOURCE);
        final var imports = source.lines().map(String::strip).filter(l -> l.startsWith("import ")).toList();
        final Map<String, List<String>> regions = matches(SOURCE_REGION.matcher(source));
        final Map<String, List<String>> snippets = matches(README_SNIPPET.matcher(readme));
        assertThat(README_JAVA_FENCE.matcher(readme).results().count())
                .as("every Java block of the README is marked with <!-- snippet: id -->")
                .isEqualTo(snippets.size());
        assertThat(snippets.keySet()).as("README snippet ids").containsExactlyInAnyOrderElementsOf(regions.keySet());
        snippets.forEach((id, lines) -> {
            final var code = new ArrayList<String>();
            for (final var line : lines) {
                if (line.strip().startsWith("import ")) {
                    assertThat(imports)
                            .as("imports of this test, for README snippet %s", id)
                            .anySatisfy(i -> assertThat(imports(i, line.strip())).isTrue());
                } else {
                    code.add(line);
                }
            }
            assertThat(normalize(code)).as("README snippet %s", id).isEqualTo(normalize(regions.get(id)));
        });
    }

    /**
     * Tells whether specified import of this file covers specified import of the README: the same, or, for a README
     * wildcard import such as {@code import static a.B.*;}, an import from the same class or package.
     */
    private static boolean imports(final String source, final String readme) {
        if (source.equals(readme)) {
            return true;
        }
        if (!readme.endsWith(".*;")) {
            return false;
        }
        final var prefix = readme.substring(0, readme.length() - 2); // "import static a.B."
        final var member = source.startsWith(prefix) ? source.substring(prefix.length()) : "";
        return !member.isEmpty() && member.indexOf('.') == -1;
    }

    private static Map<String, List<String>> matches(final Matcher matcher) {
        final var matches = new LinkedHashMap<String, List<String>>();
        while (matcher.find()) {
            final var previous = matches.put(matcher.group(1), matcher.group(2).lines().toList());
            assertThat(previous).as("duplicate snippet id %s", matcher.group(1)).isNull();
        }
        return matches;
    }

    /**
     * Removes the common indentation, trailing whitespace, formatter markers, and leading and trailing blank lines.
     */
    private static List<String> normalize(final List<String> lines) {
        final var kept = lines.stream()
                .map(String::stripTrailing)
                .filter(l -> !l.strip().startsWith("// @formatter:"))
                .toList();
        final var indent = kept.stream()
                .filter(l -> !l.isEmpty())
                .mapToInt(l -> l.length() - l.stripLeading().length())
                .min()
                .orElse(0);
        final var result = new ArrayList<String>();
        for (final var line : kept) {
            result.add(line.isEmpty() ? line : line.substring(indent));
        }
        while (!result.isEmpty() && result.get(0).isEmpty()) {
            result.remove(0);
        }
        while (!result.isEmpty() && result.get(result.size() - 1).isEmpty()) {
            result.remove(result.size() - 1);
        }
        return result;
    }
}
