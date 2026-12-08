# CometChat UI Kit for Android

This repository holds the CometChat UI Kit for Android (branch `v6`): three Gradle library modules published
as `com.cometchat:chatuikit-core-android`, `chatuikit-kotlin-android` (XML Views) and `chatuikit-compose-android`
(Jetpack Compose), plus sample apps. App developers add the kit as a Maven dependency. README.md is for
people who install the kit; this file is for coding agents and people who change this repository.

Releases are published to this repository from CometChat's internal source by an automated pipeline. A
change merged here is overwritten by the next release unless a maintainer carries it upstream, so small
fixes are welcome as pull requests and larger changes should start with an issue.

## Commands
- Toolchain: Gradle wrapper 8.11.1 (`gradle/wrapper/gradle-wrapper.properties`), Android Gradle Plugin 8.9.1,
  Kotlin 2.1.20 (`gradle/libs.versions.toml`), `compileSdk` 36, `minSdk` 26, Java 11 source and target
  compatibility. CI builds with JDK 17 (Temurin).
- Build every module and sample app (debug): `./gradlew assembleDebug`
- Unit tests of the shared module (the one CI runs): `./gradlew :chatuikit-core:testDebugUnitTest`
- Unit tests of the view and Compose modules use the same task name:
  `./gradlew :chatuikit-kotlin:testDebugUnitTest`, `./gradlew :chatuikit-compose:testDebugUnitTest`. CI does
  not run them.
- A single test class: `./gradlew :chatuikit-core:testDebugUnitTest --tests "<fully.qualified.TestClass>"`
- Screenshot tests (Roborazzi, kept apart from unit tests): `verifyRoborazziDebug` and `recordRoborazziDebug`
  in `chatuikit-compose` and `chatuikit-kotlin` (see the comments in `chatuikit-compose/build.gradle.kts`).
- Coverage: `./gradlew :chatuikit-core:jacocoTestReport` (defined in the root `build.gradle`).
- API reference (Dokka): `./gradlew :dokkaGenerate` (HTML lands in the root project's build output, per the root `build.gradle`).
- Lint: each library has a `lint.xml`; the custom checks are in `lint-checks/` and are wired in with
  `lintChecks(project(":lint-checks"))`. They fail the build on raw Android Log calls, hard-coded
  `contentDescription`, and physical left/right layout code (use start/end).
- The check a pull request must pass: the `Build` workflow (`.github/workflows/build.yml`) runs
  `./gradlew assembleDebug` and `./gradlew :chatuikit-core:testDebugUnitTest`.

## Layout
- `chatuikit-core/`: shared logic (view models, data, domain, events, offline, calling routing,
  `CometChatUIKit`, `UIKitSettings`). `chatuikit-kotlin/`: XML Views toolkit. `chatuikit-compose/`: Compose
  toolkit. Both depend on `chatuikit-core`. Each has main, test and androidTest source sets.
- `chatuikit-*/api/*.api`: dumps of each module's public API. No binary-compatibility plugin is applied in
  the build files here, so nothing checks them; do not edit them by hand.
- `lint-checks/`: custom lint detectors.
- Sample apps: `sample-app-kotlin`, `sample-app-compose`, `sample-app-kotlin-push`, `sample-app-compose-push`,
  `ai-sample-app-kotlin`, `ai-sample-app-compose`. `docs/` holds documentation pages and `docs.json`.
- The Calls SDK is a `compileOnly` dependency of the kit; apps that use calling add it themselves.

## Conventions
- Kotlin with the style of the surrounding code. The only enforced rules are the lint checks above;
  the `spotless` plugin is declared in the root `build.gradle` but has no configuration, so it checks nothing.
- Use string resources for text and content descriptions, and `CometChatLogger` instead of raw Android Log calls.
- Commit messages: Conventional Commits, `type(scope): summary` (for example `fix(compose): keep composer
  focus after send`).
- Branch names (lowercase kebab-case, only hyphens as special characters):
  - CometChat team: `feature/<name>`, `docs/<name>`, `release/<version>`, `chore/<task>`, `hotfix/<issue>`
  - Community contributors: `fix/<description>`, `docs/<description>`, `community/<description>`
- Sample app credentials go in each sample's AppConstants.kt (under its utils package) (`APP_ID`, `REGION`, `AUTH_KEY`), which
  ship as `XXXX` placeholders. The push samples also carry placeholder `google-services.json` files.

## Boundaries
- **Always:** run `./gradlew assembleDebug` and `./gradlew :chatuikit-core:testDebugUnitTest` before a PR and
  report them with exit codes; update CHANGELOG.md for user-visible changes; keep public API backwards
  compatible; take CometChat behaviour from the docs (https://www.cometchat.com/docs/ui-kit/android/overview)
  or the code, never from memory; when a command or path in this file changes, update this file in the same PR.
- **Ask first:** public API changes or breaking changes, new dependencies or version changes in
  `gradle/libs.versions.toml`, version bumps, changes to `.github/workflows/`, Gradle build files or ProGuard
  rules, and changes to how the sample apps read credentials.
- **Never:**
  - Commit App IDs, auth keys, REST keys, tokens or real `google-services.json` values. Not enforced by a check.
  - Hand-edit generated files (`chatuikit-*/api/*.api`, Gradle build output). Not enforced by a check.
  - Bump the version or publish a release. Not enforced by a check.
  - Commit with `--no-verify`. This repository has no git hooks, so nothing enforces it.

## More context
- README.md, CONTRIBUTING.md, CHANGELOG.md, SECURITY.md, CODE_OF_CONDUCT.md.
- Docs for this kit: https://www.cometchat.com/docs/ui-kit/android/overview
- https://www.cometchat.com/docs/agent-skills has the CometChat skills that help agents integrate the kit
  into an app; this file is about changing the kit repository itself.
