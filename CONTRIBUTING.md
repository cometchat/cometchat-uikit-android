# Contributing to CometChat UI Kit for Android

Thank you for taking the time to contribute. Bug reports, fixes and documentation improvements are all welcome.

Releases are published to this repository from CometChat's internal source by an automated pipeline. A
change merged here is overwritten by the next release unless a maintainer carries it upstream, so small
fixes are welcome as pull requests and larger changes should start with an issue.

## Reporting issues

Use [GitHub issues](https://github.com/cometchat/cometchat-uikit-android/issues) and the bug report template.
Please include:

- the UI Kit artifact and version (`chatuikit-core`, `chatuikit-kotlin` or `chatuikit-compose`)
- the Android version and device or emulator, and the Android Gradle Plugin and Kotlin versions
- steps to reproduce, what you expected and what happened
- relevant logs or screenshots, with App IDs, Auth Keys, REST API keys, auth tokens and user data removed

Do not report security problems in a public issue; follow [SECURITY.md](SECURITY.md) instead.

## Submitting changes

1. Fork the repository.
2. Create a branch from `v6` (see Branch naming below), for example `fix/composer-focus-after-send`.
3. Make your change.
4. Run the checks. A clean clone must build with `./gradlew assembleDebug` and pass
   `./gradlew :chatuikit-core:testDebugUnitTest` with no local edits; the `Build` workflow runs both on
   every pull request. If you changed `chatuikit-kotlin` or `chatuikit-compose`, also run
   `./gradlew :chatuikit-kotlin:testDebugUnitTest` or `./gradlew :chatuikit-compose:testDebugUnitTest`.
5. Commit with a clear message in [Conventional Commits](https://www.conventionalcommits.org/) form,
   `type(scope): summary`, for example `fix(compose): keep composer focus after send`.
6. Push to your fork.
7. Open a pull request against `v6`.

## Branch naming

- CometChat team: `feature/<name>`, `docs/<name>`, `release/<version>`, `chore/<task>`, `hotfix/<issue>`
- Community contributors: `fix/<description>`, `docs/<description>`, `community/<description>`

`feature/`, `release/`, `chore/` and `hotfix/` are for CometChat organization members. Use lowercase
kebab-case with no special characters except hyphens, for example `fix/conversation-list-crash` or
`docs/readme-links`.

## Pull request checklist

- `./gradlew assembleDebug` and `./gradlew :chatuikit-core:testDebugUnitTest` pass.
- Tests are added or updated for the change.
- `CHANGELOG.md` has an entry for any user-visible change.
- README.md or the docs are updated if the interface, configuration or version requirements changed.
- No App IDs, auth keys, REST keys, tokens or `google-services.json` values are committed.
- A release build with minification enabled was tested, if the change affects published code.
- The description says what changed, why, and how you tested it.

## Using an AI coding agent?

[AGENTS.md](AGENTS.md) has the commands and rules for this repository. Claude Code, Codex, Cursor,
GitHub Copilot and Gemini CLI read it.

## Code of Conduct

Please follow our [Code of Conduct](CODE_OF_CONDUCT.md) in all interactions with the project.

## License

By contributing you agree that your contributions are licensed under the repository's [LICENSE](LICENSE).

## Questions?

Open an issue, or see the [CometChat documentation](https://www.cometchat.com/docs).
