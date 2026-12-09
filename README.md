# Until Class

## How to Run the Game

### Option 1: Play the built game (no setup needed)

1. Download [Until.Class-winX64.zip](https://github.com/Seni-Seiko/Until-Class/releases/latest/download/Until.Class-winX64.zip).
2. Extract the zip.
3. Double-click **`Until Class.exe`**.

Java is bundled with the build, so you don't need to install it.

### Option 2: Run from source

Requirements: **Git** and **JDK 17**.

```bash
git clone https://github.com/Seni-Seiko/Until-Class.git
cd Until-Class
```

Then, on Windows:

```powershell
.\gradlew lwjgl3:run
```

On macOS/Linux:

```bash
./gradlew lwjgl3:run
```

The first run takes a few minutes while Gradle downloads its dependencies.

### Building the Windows .exe yourself

```powershell
.\gradlew lwjgl3:packageWinX64
```

This creates `lwjgl3/build/construo/dist/Until Class-winX64.zip`.

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.
- `android`: Android mobile platform. Needs Android SDK.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `android:lint`: performs Android project validation.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.


# Until Class Basic Setup

## Setup Guide

Follow these steps to get the project running on your computer.

### Requirements

Install these first:

* **Git**
* **JDK 17**
* **Android Studio** *(only needed for Android development)*

You do **not** need to install Gradle separately.

### 1. Clone the Repository

Open PowerShell or Git Bash and go to the folder where you want the project.

Then run:

```bash
git clone https://github.com/Seni-Seiko/Until-Class.git
```

Enter the project folder:

```bash
cd Until-Class
```

### 2. Run the Game

The project includes its own Gradle wrapper.

On Windows, run:

```powershell
.\gradlew lwjgl3:run
```

The first run may take some time because Gradle needs to download the required dependencies.

If the game window opens, the setup is working.

### 3. Open the Project in an IDE

You can open the project using **IntelliJ IDEA** or another IDE with Gradle support.

Open the **Until-Class** folder as the project.

Do not copy `local.properties` from another computer. This file contains computer-specific Android SDK information.

### 4. Making Changes

Before working:

```bash
git pull
```

After making and testing your changes:

```bash
git status
git add .
git commit -m "Describe your changes"
git push
```

### Important

* Do not delete the `gradle/` folder.
* Do not delete `gradlew` or `gradlew.bat`.
* Do not commit `local.properties`.
* Do not commit build folders or IDE-generated files.
* Always test your changes before pushing.
* If Git reports a conflict or an error you don't understand, **don't force anything**. Ask first.

## Project Modules

```text
core/    - Main game code
lwjgl3/  - Desktop version
android/ - Android version
assets/  - Game assets
gradle/  - Gradle wrapper files
```

For normal game programming, most code changes will be made inside:

```text
core/
```
