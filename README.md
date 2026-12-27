# AA Credentials

AA Credentials is a custom Automation Anywhere package that adds credential-related actions for bots:

- **Generate Random Password** generates a secure random password and returns it as a Credential variable.
  - The length must be a whole number from 4 to 1024.
  - The password contains at least one character of every selected type: lowercase letters, uppercase letters, numbers and special characters.
  - Special characters can be any of the 32 standard keyboard symbols: ``!"#$%&'()*+,-./:;<=>?@[\]^_`{|}~``. Enter them without spaces or separators, and type `$$` for a dollar sign. Letters, numbers, spaces, emojis and other symbols such as `£` and `€` are not accepted.

## Requirements

- Java 11
- The package SDK libraries required by the Gradle build in the `libs` directory

## Build

From the repository root, run the command for your system.

Windows (PowerShell or Command Prompt):

```powershell
.\gradlew.bat clean build shadowJar
```

Linux or macOS:

```bash
./gradlew clean build shadowJar
```

The Gradle wrapper downloads and uses the configured Gradle version. The package to upload to the Control Room is the JAR file in `build/libs/`.

## Release

1. Set the new version in `build.gradle`, for example `version '1.2.0'`.
2. Push that change to `main`, then push a tag with the same version, for example `v1.2.0`.

GitHub Actions then builds the package and publishes the release. It stops if the tag and the version are different.
