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

- Failure messages are AssertJ error-message factories: they are formatted with the assertion's representation, and
  a failure on violations lists each one with its property path, constraint and message.

### Fixed

- A navigation, such as `extractingPropertyPath()`, `extractingNode(0)` or an element of a set of violations, now
  carries the assertion's description, overriding message and representation; it no longer loses them, nor fails with
  `IllegalStateException` on `withFailMessage(..)`.
- An attribute check, such as `hasMessage(..)`, `hasName(..)` or `hasIndex(..)`, no longer uses the comparator set
  with `usingComparator(..)` for the subject, which could fail with `ClassCastException`.

### Build

- Each build checks binary and source compatibility with the last release, and runs the README's examples.

## 0.7.2 and before

See the [releases](https://github.com/jinahya/assertj-validation/releases) and the commit history.
