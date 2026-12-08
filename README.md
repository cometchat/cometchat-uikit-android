<p align="center">
  <img alt="CometChat" src="https://assets.cometchat.io/website/images/logos/banner.png">
</p>

# CometChat Android UI Kit

The CometChat Android UI Kit provides a pre-built user interface kit that developers can use to quickly integrate a reliable & fully-featured chat
experience into an existing or a new app.


<div style="
    display: flex;
    align-items: center;
    justify-content: center;">
   <img src="screenshots/overview_cometchat_screens.png">
</div>

## Prerequisites

- Android Studio
- Android device or emulator running Android 8.0 (API 26) or above.
- Java 11 or above.

### Build requirements

The UI Kit pulls in modern AndroidX libraries (notably `androidx.core` 1.18.0), which set
build-tool floors. Meet these in the consuming app or the build fails with an opaque
`checkDebugAarMetadata` error that does not name the UI Kit as the cause:

| Requirement        | Minimum |
| ------------------ | ------- |
| `minSdk`           | 26      |
| `compileSdk`       | 36      |
| Android Gradle Plugin | 8.9.1 |
| Gradle             | 8.11    |

Also enable AndroidX and Jetifier in `gradle.properties`:

```properties
android.useAndroidX=true
android.enableJetifier=true
```

## Installation

The UI Kit is published to CometChat's Cloudsmith Maven repository, which is not
one of Gradle's defaults — add it in `settings.gradle` alongside `google()` and
`mavenCentral()`:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url "https://dl.cloudsmith.io/public/cometchat/cometchat/maven/" }
    }
}
```

Then add the toolkit you want. Both bring in `chatuikit-core` transitively, so
you do not need to declare it yourself:

```kotlin
// Jetpack Compose
implementation("com.cometchat:chatuikit-compose-android:6.4.1")

// or XML views
implementation("com.cometchat:chatuikit-kotlin-android:6.4.1")
```

### Voice and video calling (optional)

Calling ships separately. The UI Kit is compiled against the Calls SDK but does
not depend on it: the dependency is `compileOnly`, so it is **absent from the
published POMs** and Gradle will not pull it in for you. Add it yourself if you
use any calling feature:

```kotlin
implementation("com.cometchat:calls-sdk-android:5.1.0")
```

If you omit it the project still compiles, because nothing in the UI Kit
requires it at build time — but the first call into a calling feature fails at
runtime with `ClassNotFoundException` for
`com.cometchat.calls.core.CometChatCalls`. Use the version above; it is the one
this release is built and tested against.

## Getting Started

To set up CometChat Android UI Kit and utilize CometChat for your chat functionality, you'll need to follow these steps:

1. Register at the [CometChat Dashboard](https://app.cometchat.com/) to create an account.

2. After registering, log into your CometChat account and create a new app. Once created, CometChat will generate an Auth Key and App ID for you. Keep
   these credentials secure as you'll need them later.

3. Check the [Key Concepts](https://www.cometchat.com/docs/fundamentals/key-concepts) to understand the basic components of CometChat.

4. Refer to the [Integration Steps](https://www.cometchat.com/docs/ui-kit/android/getting-started) in our documentation to integrate the UI Kit into your
   Android app.

## Integrate with AI Coding Agents

[CometChat Agent Skills](https://www.cometchat.com/docs/agent-skills) teach your AI coding agent how to build with the CometChat Android UI Kit in Jetpack Compose or Kotlin (Views) apps. Ask your agent to *"add chat to my app"* and it detects your project setup, walks you through a short plan for your approval, and then writes the integration code directly into your existing app, following the official CometChat guides. The skills work with Claude Code, Cursor, GitHub Copilot, Codex, Windsurf, and other popular coding agents.

Run the installer in your project root (requires Node.js 18+):

```bash
npx @cometchat/skills add
```

The skills are installed for Claude Code by default; pass `--ide <agent>` (for example, `--ide cursor`) to install them for a different agent. Then open your project in your agent and prompt it with *"add chat to my app"*, or run `/cometchat`.

To learn more, visit [CometChat Agent Skills](https://www.cometchat.com/docs/agent-skills).

## Contributing

Bug reports and small fixes are welcome; see [CONTRIBUTING.md](CONTRIBUTING.md). Instructions for AI coding
agents working on this repository are in [AGENTS.md](AGENTS.md).

## Help and Support

For issues running the project or integrating with our UI Kits, consult our [documentation](https://www.cometchat.com/docs/ui-kit/android/overview)
or create a [support ticket](https://help.cometchat.com/hc/en-us) or seek real-time support via the [CometChat Dashboard](https://app.cometchat.com/).
