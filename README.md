# Bluma Mobile Automation Framework

## Purpose

This project provides a professional-grade mobile QA automation foundation for the Bluma application. It is built for Android-first Appium automation, with architecture already prepared for future iOS expansion. The framework uses Java, Maven, Cucumber, Appium, and JUnit 5, following Page Object Model and clean separation of responsibilities.

## Technology Stack

- Java 17
- Maven
- Appium Java Client
- Selenium WebDriver
- Cucumber
- JUnit 5
- Extent Reports

## Project Structure

```text
src
├── main
│   ├── java
│   │   └── com/bluma/automation
│   │       ├── base
│   │       ├── config
│   │       ├── driver
│   │       ├── pages
│   │       ├── reports
│   │       └── utils
│   └── resources
│       ├── capabilities
│       └── config
└── test
    ├── java
    │   └── com/bluma/automation
    │       ├── hooks
    │       ├── runners
    │       └── stepdefinitions
    └── resources
        └── features
```

## Local Configuration

The tracked file `src/main/resources/config/config.properties` is intentionally safe for a public repository and must keep placeholder credentials.

Use `src/main/resources/config/config.local.properties` for machine-specific values such as:

- real device name
- `udid`
- real test email
- real test password

This local file is ignored by Git and overrides the base configuration automatically at runtime.

Create your local file from the example template:

```bash
cp src/main/resources/config/config.local.properties.example src/main/resources/config/config.local.properties
```

Then update the values inside `config.local.properties` with your local device and credential data.

You can also override values through JVM system properties when needed, for example:

```bash
mvn test -DtestEmail=your.email@example.com -DtestPassword=your-password
```

## Framework Highlights

- Thread-safe driver lifecycle with `ThreadLocal`
- Android-ready driver initialization and iOS-ready structure
- Centralized configuration through `.properties` files
- Reusable `BasePage`, waits, screenshots, and mobile actions
- Cucumber hooks for setup, teardown, failure evidence, and reporting
- HTML reports generated with Cucumber and Extent Reports
- Clean page objects and business-level step definitions
- CI/CD-friendly overrides through JVM system properties and environment variables

## Prerequisites

Make sure the following tools are installed before running the framework:

- Java 17
- Maven 3.9 or higher
- Node.js and npm
- Appium Server 2.x
- Android Studio
- Android SDK and platform tools
- A configured Android emulator or Android real device
- A shell where Android SDK variables are exported, such as `zsh`, PowerShell, or `cmd`

## Java Version

Check your Java version:

```bash
java -version
```

The project is configured to compile with Java 17.

If Java 17 is not installed on macOS, you can install it with Homebrew:

```bash
brew install openjdk@17
```

After installation, make sure your shell is using Java 17:

```bash
export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"
java -version
```

On Windows, install Java 17 using an OpenJDK or Temurin installer, then open a new terminal and validate:

```powershell
java -version
```

If `java` is not recognized, make sure the Java `bin` directory is added to the system `Path`.

## Maven Installation

Check Maven:

```bash
mvn -version
```

If Maven is not installed on macOS, install it with Homebrew:

```bash
brew install maven
```

Then validate:

```bash
mvn -version
```

If you use another OS or package manager, install any Maven 3.9+ distribution and confirm `mvn` is available in your terminal.

On Windows, install Maven from the official binary zip or a package manager, then add Maven `bin` to `Path`.

Example expected path:

```text
C:\Tools\apache-maven-3.9.x\bin
```

Then open a new terminal and validate:

```powershell
mvn -version
```

## Android SDK Setup

This framework depends on the Android SDK being available to both `adb` and Appium.

On macOS with Android Studio, the default SDK path is usually:

```text
/Users/<your-user>/Library/Android/sdk
```

On Windows with Android Studio, the default SDK path is usually:

```text
C:\Users\<your-user>\AppData\Local\Android\Sdk
```

For this project, the expected SDK path on the current machine was:

```text
/Users/leonildojunior/Library/Android/sdk
```

Export the Android SDK variables in your shell before starting Appium or running tests:

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator"
```

To make it persistent in `zsh`, add these lines to `~/.zshrc`:

```bash
echo 'export ANDROID_HOME="$HOME/Library/Android/sdk"' >> ~/.zshrc
echo 'export ANDROID_SDK_ROOT="$ANDROID_HOME"' >> ~/.zshrc
echo 'export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator"' >> ~/.zshrc
source ~/.zshrc
```

On Windows PowerShell, you can define the variables for the current session with:

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
$env:Path="$env:Path;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator"
```

To persist them for the user environment in PowerShell:

```powershell
[Environment]::SetEnvironmentVariable("ANDROID_HOME", "$env:LOCALAPPDATA\Android\Sdk", "User")
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", "$env:LOCALAPPDATA\Android\Sdk", "User")
[Environment]::SetEnvironmentVariable(
  "Path",
  $env:Path + ";$env:LOCALAPPDATA\Android\Sdk\platform-tools;$env:LOCALAPPDATA\Android\Sdk\emulator",
  "User"
)
```

On Windows `cmd`, the equivalent persistent configuration is:

```cmd
setx ANDROID_HOME "%LOCALAPPDATA%\Android\Sdk"
setx ANDROID_SDK_ROOT "%LOCALAPPDATA%\Android\Sdk"
setx PATH "%PATH%;%LOCALAPPDATA%\Android\Sdk\platform-tools;%LOCALAPPDATA%\Android\Sdk\emulator"
```

Validate the setup:

```bash
echo $ANDROID_HOME
which adb
adb devices
```

On Windows PowerShell:

```powershell
echo $env:ANDROID_HOME
Get-Command adb
adb devices
```

On Windows `cmd`:

```cmd
echo %ANDROID_HOME%
where adb
adb devices
```

Important:

- Start Appium only after these variables are exported.
- If Appium was already running before you exported them, stop it and start it again in the same shell.

## Appium Installation

Install Appium globally with npm:

```bash
npm install -g appium
```

Check the installation:

```bash
appium -v
```

The same Appium installation commands work on Windows as long as Node.js and npm are installed and available in `Path`.

Install the Android driver used by this framework:

```bash
appium driver install uiautomator2
```

Validate the installed drivers:

```bash
appium driver list --installed
adb devices
```

If `uiautomator2` does not appear in the installed driver list, Appium will not be able to create Android sessions.

## Starting the Appium Server

Start Appium locally in a terminal that already has `ANDROID_HOME`, `ANDROID_SDK_ROOT`, and `PATH` configured:

```bash
appium
```

By default this framework expects the server at:

```text
http://127.0.0.1:4723
```

If your Appium server runs on another host or port, update `src/main/resources/config/config.properties` or override it at execution time with a system property:

```bash
mvn test -DappiumServerURL=http://127.0.0.1:4725
```

If your Appium instance is configured with `/wd/hub`, set:

```bash
mvn test -DappiumServerURL=http://127.0.0.1:4723/wd/hub
```

## Device or Emulator Configuration

1. Start an Android emulator from Android Studio or connect a real Android device.
2. Confirm the device is available:

```bash
adb devices
```

On Windows you can run the same command from PowerShell or `cmd`:

```powershell
adb devices
```

3. Update these values in `src/main/resources/config/config.properties`:

- `platformName`
- `platformVersion`
- `deviceName`
- `automationName`
- `appPackage`
- `appActivity`
- `udid` if required for a real device
- `appPath` if you prefer launching by APK instead of installed package

Current project defaults for the staging APK:

- `appPackage=br.com.singu.stage`
- `appActivity=br.com.singu.stage.MainActivity`
- `appPath=src/test/resources/apps/bluma.apk`

Important:

- `platformVersion` must match the Android version of the connected device or emulator.
- Example: if the emulator is Android 15, then `platformVersion=15`.
- If the version does not match, Appium will fail before the test starts.

You can inspect the connected device version with:

```bash
adb shell getprop ro.build.version.release
```

## Configuration Management

Primary configuration lives in:

- `src/main/resources/config/config.properties`
- `src/main/resources/capabilities/android.properties`
- `src/main/resources/capabilities/ios.properties`

The framework supports overrides through:

- JVM system properties such as `-DdeviceName=Pixel_8_Pro_API_34`
- Environment variables such as `DEVICE_NAME=Pixel_8_Pro_API_34`

This makes it practical for CI/CD pipelines and environment-specific execution.

## Recommended Local Setup Flow

Use this sequence on a fresh machine:

1. Install Java 17.
2. Install Maven.
3. Install Node.js and npm.
4. Install Appium with `npm install -g appium`.
5. Install the Appium Android driver with `appium driver install uiautomator2`.
6. Install Android Studio and confirm the Android SDK exists.
7. Export `ANDROID_HOME`, `ANDROID_SDK_ROOT`, and update `PATH`.
8. Start an emulator or connect a device.
9. Validate with `adb devices`.
10. Start Appium.
11. Run `mvn clean test`.

Example end-to-end startup commands:

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator"

adb devices
appium driver list --installed
appium
```

In another terminal with the same environment loaded:

```bash
source ~/.zshrc
mvn clean test
```

Example Windows PowerShell startup commands:

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
$env:Path="$env:Path;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator"

adb devices
appium driver list --installed
appium
```

In another PowerShell terminal:

```powershell
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT=$env:ANDROID_HOME
$env:Path="$env:Path;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator"

mvn clean test
```

## Important Notes About Locators

Several page objects intentionally use placeholder accessibility ids such as:

- `LOGIN_EMAIL_INPUT`
- `LOGIN_PASSWORD_INPUT`
- `HOME_WELCOME_BANNER`
- `SERVICE_SEARCH_INPUT`
- `BOOKING_CONFIRM_BUTTON`

These are clearly marked in the page classes and must be replaced with the real Bluma application locators before execution against the app.

## Running Tests

Run the full suite:

```bash
mvn clean test
```

Run only smoke tests:

```bash
mvn test -Dcucumber.filter.tags="@smoke"
```

Run only booking scenarios:

```bash
mvn test -Dcucumber.filter.tags="@booking"
```

Run multiple tags:

```bash
mvn test -Dcucumber.filter.tags="@booking and not @cancel"
```

Override device configuration at runtime:

```bash
mvn test -DdeviceName="Android Emulator" -DplatformVersion=14
```

Example using the currently detected Android 15 emulator:

```bash
mvn test -DdeviceName="Android Emulator" -DplatformVersion=15
```

## Reports

After execution, reports are generated in:

- `target/cucumber/cucumber-report.html`
- `target/cucumber/cucumber.json`
- `target/reports/extent-report.html`
- `target/screenshots`

The Extent Report includes scenario-level pass or fail results and links failure screenshots when available.

## Git Branch Strategy

This project is ready to work with a simple Git flow:

- `main`: stable branch for production-ready code
- `develop`: integration branch for ongoing work
- `feature/*`: new automation features and test coverage
- `release/*`: release stabilization branches
- `hotfix/*`: urgent fixes applied from `main`

Suggested workflow:

1. Create a branch from `develop`, for example `feature/login-real-locators`
2. Implement and validate the change
3. Open a pull request into `develop`
4. Promote validated changes from `develop` to `main`

## Main Components

### `config`

- `ConfigReader` safely loads values from `.properties`
- `PropertiesLoader` centralizes classpath property loading
- `PlatformType` standardizes supported platforms

### `driver`

- `DriverFactory` creates Android and iOS Appium drivers
- `DriverManager` manages thread-safe driver lifecycle

### `base`

- `BaseTest` exposes reusable setup and teardown methods
- `BasePage` centralizes driver, waits, actions, and common page helpers

### `utils`

- `WaitUtils` wraps explicit and fluent waits
- `MobileActions` provides reusable UI interactions
- `ScreenshotUtils` captures and stores screenshots

### `reports`

- `ExtentManager` configures the HTML Extent Report
- `ReportManager` manages per-scenario report logging

### `pages`

- `LoginPage`
- `HomePage`
- `ServiceSelectionPage`
- `ProfessionalSelectionPage`
- `BookingPage`
- `BookingHistoryPage`

### `test layer`

- `CucumberHooks` handles scenario lifecycle
- `TestRunner` runs Cucumber on JUnit 5
- Step definitions keep assertions and workflow orchestration outside page objects

## How to Extend the Framework

### Add a new page

1. Create a new page class in `src/main/java/com/bluma/automation/pages`.
2. Extend `BasePage`.
3. Add clean business methods instead of low-level test logic.

### Add a new feature

1. Create a `.feature` file under `src/test/resources/features`.
2. Add step definitions under `src/test/java/com/bluma/automation/stepdefinitions`.
3. Reuse existing page objects or add new ones when needed.

### Add another environment

You can introduce environment-specific property files such as:

- `config-qa.properties`
- `config-staging.properties`
- `config-prod.properties`

Then enhance `ConfigReader` to load the correct file based on an `-Denv=qa` style parameter.

### Add iOS support

The project already contains:

- `PlatformType.IOS`
- `XCUITestOptions` support in `DriverFactory`
- `capabilities/ios.properties`

To enable real iOS execution, provide valid iOS capabilities such as `bundleId`, `udid`, and device details, then add platform-aware locators where Android and iOS differ.

## Practical Recommendations

- Replace placeholder locators with stable accessibility ids wherever possible
- Keep environment data and credentials outside feature files for sensitive scenarios
- Prefer reusable business actions in page objects
- Keep assertions in step definitions or dedicated validation helpers
- Add API or database hooks only when the test strategy benefits from them

## Suggested Next Improvements

- Add a dedicated test data layer for dynamic users, services, and bookings
- Add API-backed or deep-link-backed test setup to avoid heavy UI preconditions
- Introduce parallel execution strategy with separate device capability profiles
- Add retry logic for known transient mobile issues
- Add Allure integration if the team wants a second report format

## CI/CD Integration Suggestions

- Run the suite from a dedicated pipeline stage after app build distribution
- Externalize device, app, and server parameters through pipeline variables
- Publish `target/cucumber` and `target/reports` as build artifacts
- Store screenshots as pipeline artifacts on failed executions
- Add smoke-tag execution on every pull request and broader regression on nightly runs

## Multi-Environment Strategy Suggestion

- Keep one baseline framework and load environment-specific config files
- Separate environment settings from business test data
- Use secrets managers or CI variables for credentials and tokens
- Tag scenarios by purpose such as `@smoke`, `@regression`, `@critical`, and `@android`

## Android and iOS Future Evolution Suggestion

- Introduce platform-specific locator mapping where screens differ
- Split common flows from platform-specific implementations with interfaces or platform page variants
- Add separate Android and iOS capability files per environment
- Expand the runner strategy to include platform-specific tag filters in CI
