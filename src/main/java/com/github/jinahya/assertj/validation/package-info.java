// @formatter:off
/**
 * Defines assertion classes, based on top of <a href="https://assertj.github.io/doc/">AssertJ</a>, for fluently
 * verifying objects and values using <a href="https://beanvalidation.org/">Bean-Validation</a>.
 * {@snippet lang = "java" id = "user":
 * class User {
 *
 *     @NotBlank
 *     final String name;
 *
 *     @Max(0x7F)
 *     @Min(value = 60, groups = {Senior.class}) // @highlight regex="Senior|60" type=highlighted
 *     @Max(value = 59, groups = {Junior.class}) // @highlight regex="Junior|59" type=highlighted
 *     @PositiveOrZero
 *     final int age;
 * }
 *
 * abstract class Registration {
 *
 *     @Valid @NotNull final User user; // @highlight regex="@(Valid|NotNull)" type=highlighted
 * }
 *
 * class JuniorRegistration extends Registration { // @highlight regex="Junior" type=highlighted
 *
 *     @Junior // age should be less than or equal to 59 // @highlight regex="@Junior|59" type=highlighted
 *     @Override User getUser() { return super.getUser(); }
 * }
 *
 * class SeniorRegistration extends Registration { // @highlight regex="Senior" type=highlighted
 *
 *     @Senior // age should be greater that or equal to 60 // @highlight regex="@Senior|60" type=highlighted
 *     @Override User getUser() { return super.getUser(); }
 * }
 *}
 * <h2>Verifying values against properties</h2>
 * {@snippet lang = "java" id = "assertThatProperty":
 * // @highlight region substring="fail" type=highlighted
 * // @link region substring="assertThatBean" target="com.github.jinahya.assertj.validation.ValidationAssertions#assertThatBean(Object)"
 * // @link region substring="assertThatProperty" target="ValidationAssertions#assertThatProperty(Object)"
 * // @link region substring="targetingGroups" target="AbstractValidationAssert#targetingGroups(Class[])"
 * // @link region substring=".isValid()" target="AbstractBeanAssert#isValid()"
 * // @link region substring="isValidFor" target="AbstractPropertyAssert#isValidFor(Class, String)"
 * // @link region substring="isNotValidFor" target="AbstractPropertyAssert#isNotValidFor(Class, String)"
 * assertThatProperty("Jane").isValidFor(User.class, "name"); // should pass
 * assertThatProperty(  null).isValidFor(User.class, "name"); // should fail // @highlight regex="\-?(null|name)" type=highlighted
 * assertThatProperty(    "").isValidFor(User.class, "name"); // should fail // @highlight regex='(\"\"|name)' type=highlighted
 * assertThatProperty(   " ").isValidFor(User.class, "name"); // should fail // @highlight regex='(\"\s\"|name)' type=highlighted
 *
 * assertThatProperty(  0).isValidFor(User.class, "age"); // should pass
 * assertThatProperty( 28).isValidFor(User.class, "age"); // should pass
 * assertThatProperty( -1).isValidFor(User.class, "age"); // should fail // @highlight regex="\-?(\d+|age)" type=highlighted
 * assertThatProperty(300).isValidFor(User.class, "age"); // should fail // @highlight regex="\-?(\d+|age)" type=highlighted
 *
 * assertThatProperty( 59)               .isValidFor   (User.class, "age")
 *         .targetingGroups(Junior.class).isValidFor   (User.class, "age")
 *         .targetingGroups(Senior.class).isNotValidFor(User.class, "age");
 *
 * assertThatProperty( 60)               .isValidFor   (User.class, "age")
 *         .targetingGroups(Junior.class).isNotValidFor(User.class, "age")
 *         .targetingGroups(Senior.class).isValidFor   (User.class, "age");
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 *}
 * <h2>Verifying beans</h2>
 * {@snippet lang = "java" id = "assertThatBean":
 * // @highlight region substring="fail" type=highlighted
 * // @link region substring="assertThatBean" target="com.github.jinahya.assertj.validation.ValidationAssertions#assertThatBean(Object)"
 * // @link region substring="assertThatProperty" target="ValidationAssertions#assertThatProperty(Object)"
 * // @link region substring="targetingGroups" target="AbstractValidationAssert#targetingGroups(Class[])"
 * // @link region substring=".isValid()" target="AbstractBeanAssert#isValid()"
 * // @link region substring="isValidFor" target="AbstractPropertyAssert#isValidFor(Class, String)"
 * // @link region substring="isNotValidFor" target="AbstractPropertyAssert#isNotValidFor(Class, String)"
 * assertThatBean(new User("Jane", 28)).hasValidProperty("name"); // should pass
 * assertThatBean(new User("Jane", 28)).hasValidProperty( "age"); // should pass
 * assertThatBean(new User(  null,  0)).hasValidProperty("name"); // should fail // @highlight regex="\-?(null|name)" type=highlighted
 * assertThatBean(new User(  null,  0)).hasValidProperty( "age"); // should pass
 * assertThatBean(new User("John", -1)).hasValidProperty("name"); // should pass
 * assertThatBean(new User("Jane", -1)).hasValidProperty( "age"); // should fail // @highlight regex="\-?(\d+|age)" type=highlighted
 *
 * assertThatBean(new User("Jane", 28))
 *         .isValid()                                       // should pass
 *         .isValidFor(JuniorRegistration.class, "user")    // should pass
 *         .isNotValidFor(SeniorRegistration.class, "user") // should pass
 *         ;
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 * // @end
 *}
 * <h2>Verifying violations</h2>
 * What validation produced is verified by property path and constraint, and a single violation, its path and its nodes,
 * attribute by attribute.
 * {@snippet lang = "java" id = "assertThatConstraintViolations":
 * Set<ConstraintViolation<User>> violations = validator.validate(new User(null, -1));
 *
 * assertThatConstraintViolations(violations)
 *         .hasViolationsOnlyOn("name", "age")       // no violation on another property
 *         .hasViolationOn("name", NotBlank.class)
 *         .doesNotHaveViolationOn("name", Size.class)
 *         .violationOn("age")                       // the only violation on "age"
 *         .hasConstraint(PositiveOrZero.class)
 *         .hasMessageTemplate("{jakarta.validation.constraints.PositiveOrZero.message}")
 *         .hasInvalidValue(-1);
 *
 * assertThatConstraintViolation(violation)
 *         .extractingPropertyPath()
 *         .hasSize(1)
 *         .extractingPropertyNode(0)
 *         .hasName("name");
 *}
 * <h2>Verifying exceptions</h2>
 * When a framework, not the test, triggers validation, the same checks apply to the violations of the exception.
 * {@snippet lang = "java" id = "assertThatConstraintViolationException":
 * ConstraintViolationException thrown = catchThrowableOfType(
 *         ConstraintViolationException.class, () -> service.register(new User(null, 0)));
 *
 * assertThatConstraintViolationException(thrown)
 *         .hasViolationOn("register.arg0.name")
 *         .extractingViolations()
 *         .violationOn("register.arg0.name")
 *         .hasConstraint(NotBlank.class);
 *}
 * <h2>Verifying methods and constructors</h2>
 * {@snippet lang = "java" id = "executables":
 * class Greeter {
 *
 *     Greeter(@NotBlank String name) { ... }
 *
 *     @NotNull String greet(@NotBlank String whom, @Positive int times) { ... }
 * }
 *
 * Method greet = Greeter.class.getDeclaredMethod("greet", String.class, int.class);
 * assertThatBean(greeter)
 *         .hasValidParameters(greet, "world", 1)          // should pass
 *         .doesNotHaveValidParameters(greet, "world", 0)  // should pass
 *         .hasValidReturnValue(greet, "Hello, world!");   // should pass
 *
 * assertThatConstructor(Greeter.class.getDeclaredConstructor(String.class))
 *         .doesNotHaveValidParameters(" ");               // should pass
 *}
 * <h2>Verifying metadata</h2>
 * {@snippet lang = "java" id = "assertThatBeanDescriptor":
 * assertThatBeanDescriptor(validator.getConstraintsForClass(User.class))
 *         .hasConstraintsForProperty("name")
 *         .extractingConstraintsForProperty("age")
 *         .hasConstraints();
 *}
 * <h2>Choosing the validator, and soft assertions</h2>
 * Without a validator, each assertion builds a factory and closes it; a test may hand its own in. Each assertion method
 * can be collected softly through {@code SoftAssertions.proxy(..)}; a chain that navigates into a nested assertion is
 * collected through {@code check(..)}.
 * {@snippet lang = "java" id = "validatorAndSoft":
 * try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
 *     assertThatBean(user).usingValidatorFactory(factory).isValid();
 *     assertThatBean(user).usingValidator(factory.getValidator()).targetingGroups(Senior.class).isNotValid();
 * }
 *
 * SoftAssertions softly = new SoftAssertions();
 * softly.proxy(BeanAssert.class, Object.class, user).isValid();
 * softly.check(() -> assertThatConstraintViolations(violations).violationOn("name").hasConstraint(NotBlank.class));
 * softly.assertAll();
 *}
 * <p>
 * The entry points in {@link com.github.jinahya.assertj.validation.ValidationAssertions} cover the Jakarta Validation
 * API in three groups.
 * <ul>
 *   <li><b>Running validation</b> &mdash;
 *       {@link com.github.jinahya.assertj.validation.ValidationAssertions#assertThatBean(Object) assertThatBean},
 *       {@link com.github.jinahya.assertj.validation.ValidationAssertions#assertThatProperty(Object)
 *       assertThatProperty} and
 *       {@link com.github.jinahya.assertj.validation.ValidationAssertions#assertThatConstructor(java.lang.reflect.Constructor)
 *       assertThatConstructor}. Method and return-value validation hang off the bean assertion as
 *       {@code hasValidParameters} and {@code hasValidReturnValue}.</li>
 *   <li><b>Inspecting what validation produced</b> &mdash;
 *       {@link com.github.jinahya.assertj.validation.ValidationAssertions#assertThatConstraintViolations(java.util.Set)
 *       assertThatConstraintViolations} for the set
 *       {@link jakarta.validation.Validator#validate(Object, Class[]) validate} returns,
 *       {@link com.github.jinahya.assertj.validation.ValidationAssertions#assertThatConstraintViolationException(jakarta.validation.ConstraintViolationException)
 *       assertThatConstraintViolationException} for the exception a framework throws when it triggers validation, and
 *       {@code assertThatConstraintViolation}, {@code assertThatConstraintDescriptor},
 *       {@code assertThatPath}, and {@code assertThatNode} for any {@link jakarta.validation.Path.Node} with a typed
 *       variant for each of the eight {@link jakarta.validation.ElementKind kinds}.</li>
 *   <li><b>Inspecting metadata</b> &mdash; {@code assertThatBeanDescriptor} for
 *       {@link jakarta.validation.Validator#getConstraintsForClass(Class) getConstraintsForClass}, and one
 *       entry point for each of the other descriptors: property, method, constructor, parameter, return
 *       value, cross parameter, container element type and group conversion.</li>
 * </ul>
 * <p>
 * Every assertion has a static entry point, and most are also reachable by navigation from a related assertion.
 * Every assertion on a value that validation <em>produces</em> &mdash; violations, descriptors, paths, nodes and
 * the exception &mdash; also has an {@link org.assertj.core.api.InstanceOfAssertFactory} in
 * {@link com.github.jinahya.assertj.validation.ValidationInstanceOfAssertFactories}, for use with
 * {@link org.assertj.core.api.AbstractAssert#asInstanceOf(org.assertj.core.api.InstanceOfAssertFactory)
 * asInstanceOf}. The assertions which <em>run</em> validation &mdash; on beans, property values and
 * constructors &mdash; have none, and neither has the set of violations: those are the starting points of a test
 * rather than values met while navigating, and a factory would have to fix their root bean type.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
package com.github.jinahya.assertj.validation;
// @formatter:on
/*-
 * #%L
 * assertj-validation
 * %%
 * Copyright (C) 2021 Jinahya, Inc.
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
