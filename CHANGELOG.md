# Changelog

User-visible changes of each release. Add an entry under *Unreleased* with each such change; at a release, the
section is renamed to the version and its date, and its text becomes the GitHub release's notes.

## Unreleased

### Added

- `ConstraintViolationAssert.hasConstraint(Class)`: the annotation type of the violated constraint, e.g.
  `hasConstraint(NotBlank.class)`; a composing constraint's violation reports the composing type, unless the composed
  one is `@ReportAsSingleViolation`.
- On the assertion on a set of violations, checks by property path and constraint: `hasViolationOn(path)`,
  `hasViolationOn(path, constraint)`, `hasViolationWithMessageOn(path, message)`, `doesNotHaveViolationOn(..)`,
  `hasViolationsOnlyOn(paths...)`, and the navigations `violationOn(path)` and `violationOn(path, constraint)`.
- `ConstraintViolationExceptionAssert.extractingViolations()`: those checks, on the violations of an exception.

### Deprecated

- `ConstraintViolationExceptionAssert.extractingConstraintViolations()`, a plain `CollectionAssert`. Use
  `extractingViolations()`, which returns the assertion on a set of violations. It is not marked for removal.

### Changed

- Failure messages are AssertJ error-message factories, formatted with the assertion's representation: strings are
  quoted, and an exception is shown as AssertJ shows one. A failure on violations lists them, each with its property
  path, constraint and message, e.g. `-> propertyPath: name`; a negative check, or an ambiguous `violationOn(..)`,
  lists only the matching ones. `ConstraintViolationException.hasViolationOn(..)` listed sorted paths before, and an
  empty set now shows `(none)`, as a null one already did.
- The failure of `isValid()`, `isNotValid()`, `hasValidProperty(..)`, `isValidFor(..)`, and the checks on the
  parameters or return value of an executable, is worded as the other failures: `Expecting no constraint violation
  while validating`, or `Expecting a constraint violation while validating`, then what was validated, one line each,
  the targeted groups, and `but had`, listing the violations as the other failures do, or `but had none`. It was
  `The set of constraint violations resulted while validating ... expected to be empty but contains n element(s)`, with
  tab indentation, each violation's root bean class and message template.
- A message supplied with `withFailMessage(Supplier)` before a navigation from a path to a node is read when the
  navigation happens, even when it succeeds; it used to be read only on a failure.

### Fixed

- A navigation from a path to a node, such as `extractingNode(0)`, and from a set of violations to an element, such as
  `first()`, now carries the assertion's description, overriding message and representation. A message set with
  `withFailMessage(String)` after a navigation from a path to a node no longer fails with `IllegalStateException`.
- An attribute check, such as `hasMessage(..)`, `hasName(..)` or `hasIndex(..)`, no longer uses the comparator set
  with `usingComparator(..)` for the subject, which could fail with `ClassCastException`, or accept a wrong value.

### Build

- `./mvnw verify` checks binary and source compatibility with the last release, and runs the README's examples.

## 0.7.2 and before

See the [tags](https://github.com/jinahya/assertj-validation/tags), the
[releases](https://github.com/jinahya/assertj-validation/releases) up to 0.4.1, and the commit history.
