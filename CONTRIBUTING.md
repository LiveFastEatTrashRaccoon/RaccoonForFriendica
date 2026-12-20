## How to build from source

This project uses the Gradle build tool. The recommended development environment is Android Studio
with the Kotlin Multiplatform plugin installed, which will automatically detect the project and
download the necessary dependencies for you.

The project uses Gradle with the Android Gradle Plugin (AGP), so please make sure you use a
compatible version of Android Studio or IntelliJ IDEA.

You can have a look [here](https://kotlinlang.org/docs/multiplatform-compatibility-guide.html)
for the compatibility between the Kotlin Multiplatform plugin, Kotlin, Gradle and AGP.

In order for Gradle to build, you will need to have **JDK 21** installed on your local machine
(required by the project's JVM toolchain configuration). If you are using stock Android Studio or
IntelliJ IDEA, you can configure it in the Settings dialog under
"Build, Execution, Deployment" > "Build Tools" > "Gradle" in the "Gradle JDK" drop-down.

If you want to use a custom JDK (e.g. OpenJDK or Temurin on Linux), please make sure that it is
JDK 21 and compatible with the current Gradle version according to
[this page](https://docs.gradle.org/current/userguide/compatibility.html).

Since building this project requires quite a lot of RAM due to its multi-module structure
and to its inherent complexity, please make sure that the `gradle.properties` in the root folder
contains proper memory settings for JVM and compile daemon:

```properties
org.gradle.jvmargs=-Xmx8192M -Dfile.encoding=UTF-8 -Dkotlin.daemon.jvm.options\="-Xmx8192M"
```

Finally, this app uses Sentry for crash reporting, but its configuration is not committed in the
VCS for safety reasons. In order to be able to build the project, please create an
empty `build.properties` file in the `core/utils` directory with the following content:

```properties
sentry_dsn=dummy_dsn
```

## How to submit a PR

Make the purpose of the PR clear (ideally linking it to an open issue) to justify the "why" it
should be merged. You can also use the labels to indicate its type.

In the PR description, please include a summary of the interventions to make the "how"
understandable. You can list the files which were impacted or include synthetic commit descriptions.

If possible, split your changes into isolated and meaningful commits, so that they can be reviewed
one by one in chronological order, with no rewrites of the same lines in different changesets.

New code should be covered by tests and, before submitting, make sure to run verification tasks
(spotlessCheck, detekt and check).

In this project we have no strong opinions about AI, except in that AI-assisted contributions should
be reviewed and understood by the author.

## How to publish a release

Symbols used in version numbers:

| Number | Meaning             |
|--------|---------------------|
| α      | major version       |
| β      | minor version       |
| γ      | patch version       |
| δ      | pre-release version |
| ε      | build number        |

#### Beta releases

Checklist to create version `α.β.γ-betaδ`:

- [ ] checkout the `master` branch
- [ ] increment `buildNumber` (ε) and `versionName` (α.β.γ-betaδ) in `gradle.properties`
- [ ] create a file called `ε.txt` under `fastlane/metadata/android/en-US/changelogs/` with the
  changes you want to display on the stores (remember: 500-character limit)
- [ ] add everything to stage and create a commit with the message "version α.β.γ-betaδ"
- [ ] tag the commit with the label "α.β.γ-betaδ"
- [ ] push both the commit and tag to `origin` and wait for the workflows to finish
- [ ] create a signed AAB and upload it to Google Play in the `beta` track (open tests) using the
  content of `ε.txt` as the changelog

#### Stable releases

Checklist to create version `α.β.γ`:

- [ ] checkout the `master` branch
- [ ] increment `buildNumber` (ε) and `versionName` (α.β.γ-betaδ) in `gradle.properties`
- [ ] update `distribution/changelog.txt` with a detailed change list, remembering:
    - to include PR (with author) and issue references (if possible)
    - to update the version comparison for GitHub diff view
- [ ] create a file called `ε.txt` under `fastlane/metadata/android/en-US/changelogs/` with the
  changes you want to display on the stores (remember: 500-character limit)
- [ ] update "Play Store badge" in `README.md`
- [ ] add everything to stage and create a commit with the message "version α.β.γ"
- [ ] tag the commit with the label "α.β.γ"
- [ ] push both the commit and tag to `origin` and wait for the workflows to finish
- [ ] create a signed AAB and upload it to Google Play in the `production` track using the content
  of `ε.txt` as the changelog
- [ ] (optional) create an announcement in the Friendica group
