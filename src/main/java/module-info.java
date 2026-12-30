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

/**
 * <a href="https://assertj.github.io/doc/">AssertJ</a> assertions for
 * <a href="https://beanvalidation.org/">Jakarta Validation</a>: assertions that <em>run</em> validation, on beans,
 * property values, methods and constructors, and assertions that <em>inspect</em> what validation produced, the
 * constraint violations, their paths and nodes, the metadata descriptors and the {@code ConstraintViolationException}.
 * {@snippet lang = "java":
 * import static com.github.jinahya.assertj.validation.ValidationAssertions.*;
 *
 * assertThatBean(user).isValid();
 * assertThatBean(user).targetingGroups(Senior.class).isNotValid();
 * assertThatProperty("").isNotValidFor(User.class, "name");
 * assertThatConstraintViolations(violations).violationOn("name").hasConstraint(NotBlank.class);
 *}
 * <h2>Where to start</h2>
 * The module exports one package, {@link com.github.jinahya.assertj.validation}, whose documentation shows each area
 * of the API with examples. Its entry points are the static methods of
 * {@link com.github.jinahya.assertj.validation.ValidationAssertions}, also offered as {@code then…} methods of
 * {@link com.github.jinahya.assertj.validation.ValidationBDDAssertions}, and default methods of
 * {@link com.github.jinahya.assertj.validation.WithValidationAssertions} for a test class to implement.
 * <h2>Requirements</h2>
 * Java 17 or later. The module requires {@code org.assertj.core} (AssertJ 3.27.7 or later; 4.0.0-M1 tested) and
 * {@code jakarta.validation} (Jakarta Validation 3.0 or 3.1) transitively, since its public API extends and returns
 * their types; a test reads both through this module alone. Neither is bundled: the test brings its own, together with
 * a Jakarta Validation provider, such as Hibernate Validator, and an Expression Language implementation, such as
 * Expressly. Nothing in this module names a provider.
 * <h2>On the module path</h2>
 * Everything works as on the class path, except {@code SoftAssertions.proxy(..)}: AssertJ 3.x and 4.0.0-M1 generate
 * the proxy class into this module's package. The module opens that package to {@code org.assertj.core} for it, but
 * AssertJ must also read this module, and on AssertJ 3.27.7 the proxy needs a package that AssertJ does not export:
 * {@snippet lang = "text":
 * --add-reads org.assertj.core=com.github.jinahya.assertj.validation
 * --add-exports org.assertj.core/org.assertj.core.api.recursive.assertion=com.github.jinahya.assertj.validation
 *}
 * A chain that navigates into a nested assertion is collected softly through {@code SoftAssertions.check(..)}.
 *
 * @see <a href="https://github.com/jinahya/assertj-validation">the repository</a>
 * @see <a href="https://github.com/jinahya/assertj-validation/wiki">the wiki</a>
 */
module com.github.jinahya.assertj.validation {
    requires transitive org.assertj.core;
    requires transitive jakarta.validation;
    exports com.github.jinahya.assertj.validation;
    opens com.github.jinahya.assertj.validation to org.assertj.core;
}
