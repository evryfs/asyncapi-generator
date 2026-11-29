# Review release documentation

Use this checklist before every release, after the code for the release is on
`main`. Start each review with every box unchecked; do not commit checked
boxes. When the review is done, follow [Publish a release](releasing.md).

## Decide what the release contains

- [ ] List the user-visible changes since the previous tag: merged `fix:` and
      `feat:` pull requests, and any change to generated code, bundled
      documents, diagnostics or configuration.
- [ ] Mark the breaking changes: renamed or removed configuration (Maven XML
      and user properties, Gradle DSL, CLI flags), changed generated code or
      wire format, changed defaults, and anything a build has to change to
      upgrade.
- [ ] Choose the version. A breaking change raises the major version once the
      project is at `1.x`; a version suffix such as `-rc1` marks a prerelease.

## Check the documentation against the code

- [ ] [Supported capabilities](../reference/supported-capabilities.md) lists
      every workflow the release supports, its limitations and the generation
      compatibility errors. Each row links a test or system-test scenario.
- [ ] [Generator configuration](../reference/generator-configuration.md) matches
      `GeneratorSettings` and the configuration checks in core: generator
      names, model types, client settings, defaults, required combinations
      and messages.
- [ ] The [Maven](../how-to/maven.md), [Gradle](../how-to/gradle.md) and
      [CLI](../how-to/cli.md) guides match the Mojo parameters and `asyncapi.*`
      user properties, the Gradle extension, and the CLI options. Each frontend
      shows the same core behaviour; only its configuration syntax, task names
      and default output directory differ.
- [ ] Each behaviour change in the release is documented in the how-to for that
      output, or in [Troubleshooting](../how-to/troubleshooting.md) when it is a
      new failure.
- [ ] The [validation rule inventory](../reference/validation-rules.md) has
      exactly the rule ids in `ValidationRule`.
- [ ] Generated examples link the input fixture, the approval test and the
      approved file; a system-test scenario is linked where it shows more.
- [ ] Maintainer pages still name the right stage boundaries and packages,
      and [Code conventions](code-conventions.md) still matches the build
      (ktlint, detekt, no baselines, commented `@Suppress`).

## Check the entry points

- [ ] The README and [docs home](../index.md) describe the project accurately,
      their badges work, and their links resolve.
- [ ] Maven, Gradle and CLI quick starts in the README and
      [Getting started](../tutorials/getting-started.md) run as written against
      the release, and their sample output matches what the generator writes.
- [ ] Usage examples write the generator version as `VERSION`, and each page
      with one says where to find the published version. Literal contract
      versions such as `info.version` stay as they are.

## Write the release notes

GitHub release notes are the project's release-note surface. Write them in a
**draft** release; the Release workflow publishes the draft only after
publication and smoke tests succeed.

- [ ] Start with the breaking changes and what a user has to change to upgrade.
- [ ] Describe the other user-visible changes and the fixes, linking the
      documentation under `docs/`.
- [ ] State the limitations and deferred work that still apply.
- [ ] Confirm the tag, artifact versions and draft name all match.
- [ ] Have the complete notes reviewed before dispatching the Release workflow,
      and leave the release as a draft.

## Run the final gate

- [ ] Build the documentation strictly and fix every warning:

```sh
mkdocs build --strict
```

- [ ] Run `git diff --check` and review the complete documentation diff for
      claims the code does not back.
- [ ] With Java 21 active, run the same verification as the Release workflow,
      including the CLI distributions and the system tests:

```sh
mvn -q clean install -Pcli-distribution,system-test
```

- [ ] Resolve every failure before dispatching the release. The Release
      workflow's `verify` job repeats this build at the release version before
      anything is published; see
      [Publish a release](releasing.md#follow-the-release-gates).
