# Contributing

## Build

```shell
./mvnw verify                                # Jakarta EE 11, AssertJ 3
./mvnw verify -P jakartaee-10                # Jakarta EE 10
./mvnw verify -P jakartaee-11,assertj-4      # AssertJ 4
```

`verify` also

- checks binary and source compatibility with the release in `japicmp.oldVersion`: a break must be intended, and is
  then excluded by name in `pom.xml` until its version is released. Offline, without that release in the local
  repository, add `-Djapicmp.skip=true`;
- runs the README's Java examples, from `Readme_Examples_Test`, and fails when the README no longer shows them as they
  are there: change an example in both places.

CI also builds the Javadoc with `-Dmaven.javadoc.failOnWarnings=true`.

## Conventions

- **Tests** are named after the class under test, `<Class>_Test`, or, when a class has several, after the class and
  the subject, `<Class>_<Subject>_Test`, e.g. `ConstraintViolationAssert_Constraint_Test`; tests on example beans live
  under `example/`, by bean.
- **Failure messages** are raised with `assertionError(..)` and a factory of `ValidationAssertMessages`, not with
  `failWithMessage(..)`, so that they honour the assertion's representation; test their wording in
  `ValidationAssertMessages_Test`.
- **Navigations** to a nested assertion go through `extracting(..)`, so that the nested assertion carries the
  description, overriding message and representation; `Navigation_Contract_Test` checks each.
- **Attributes** are compared by their own semantics, not with the comparator set for the subject: see
  `ValidationAssertMessages.describedAsAttribute(..)`.
- **Changes** that users see get an entry under *Unreleased* in `CHANGELOG.md`.
