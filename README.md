# Ink - Kotlin Multiplatform Journaling App

A modern journaling application built with Kotlin Multiplatform, currently targeting Android with future iOS and web support.

## Overview

Ink is a simple yet powerful journaling app that displays your entries as an infinite wall of tiles. Each tile represents a journal entry, sorted by timestamp. The app focuses on a clean, distraction-free writing experience.

### Key Features

- **Infinite Grid Layout** - Browse your journal entries as large, scrollable tiles
- **Timestamp-Based Organization** - Entries sorted by when you started writing them
- **Editable Timestamps** - Rewrite history by adjusting when entries were created
- **Smooth Animations** - Entries smoothly reorder when timestamps change
- **Local Storage** - All data stored securely on your device using SQLDelight
- **Material 3 Design** - Clean, modern UI following Google's latest design guidelines
- **KMP Architecture** - Ready for expansion to iOS and web platforms

## Tech Stack (2025 Best Practices)

- **Kotlin Multiplatform** - Shared business logic across platforms
- **Jetpack Compose** - Modern declarative UI for Android
- **SQLDelight 2.0** - Type-safe, KMP-native database
- **Material 3 Expressive** - Google's latest design system
- **MVVM + Clean Architecture** - Clear separation of concerns
- **Koin** - Lightweight dependency injection
- **Gradle Version Catalog** - Centralized dependency management

## Project Structure

```
ink/
├── gradle/
│   └── libs.versions.toml             # Centralized dependency versions
├── shared/                            # KMP shared module (business logic)
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/                # Platform-agnostic code
│       │   ├── kotlin/com/ink/shared/
│       │   │   ├── domain/            # Business logic, models, repository interfaces
│       │   │   └── data/              # Repository implementations
│       │   └── sqldelight/            # Database schema
│       ├── androidMain/               # Android-specific implementations
│       └── iosMain/                   # iOS-specific (future)
├── composeApp/                        # Compose Multiplatform UI module
│   ├── build.gradle.kts
│   └── src/androidMain/
│       ├── AndroidManifest.xml
│       └── kotlin/com/ink/
│           ├── MainActivity.kt
│           ├── InkApplication.kt
│           ├── ui/                    # All Compose UI code
│           ├── navigation/            # Navigation graph
│           └── di/                    # Dependency injection
├── settings.gradle.kts
├── build.gradle.kts
└── README.md
```

### Architecture Layers

1. **Domain Layer** (`shared/domain/`)
   - `model/` - Business entities (JournalEntry)
   - `repository/` - Repository interfaces

2. **Data Layer** (`shared/data/`)
   - `repository/` - Repository implementations
   - `local/` - SQLDelight database code
   - Platform-specific drivers (Android/iOS)

3. **Presentation Layer** (`composeApp/`)
   - `ui/screens/` - Compose screens and ViewModels
   - `ui/theme/` - Material 3 theming
   - `di/` - Dependency injection setup

### Data Flow
```
UI (Compose) → ViewModel → Repository Interface → Repository Impl → SQLDelight → Database
```

## Prerequisites

### Required Software

1. **Java Development Kit (JDK) 17 or higher**
   ```bash
   java -version  # Should show 17+
   ```
   On Arch Linux:
   ```bash
   sudo pacman -S jdk17-openjdk
   ```

2. **Android Studio Ladybug | 2024.2.1 or later**
   Download: https://developer.android.com/studio

3. **Android SDK**
   - Install via Android Studio
   - Required components:
     - Android SDK Platform 35 (Android 15)
     - Android SDK Build-Tools 35.x
     - Android SDK Command-line Tools
     - Android Emulator (for testing)

### Environment Setup

Set `ANDROID_HOME` environment variable:

**Linux:**
```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
```

Add to `~/.bashrc` or `~/.zshrc` for persistence.

## Building the Project

### 1. Clone the Repository
```bash
git clone <repository-url>
cd ink
```

### 2. Build with Gradle
```bash
# Build all modules
./gradlew build

# Build only Android app
./gradlew :composeApp:assembleDebug

# Build release APK
./gradlew :composeApp:assembleRelease
```

**Build outputs:**
- Debug APK: `composeApp/build/outputs/apk/debug/composeApp-debug.apk`
- Release APK: `composeApp/build/outputs/apk/release/composeApp-release.apk`

## Running the App

### Option 1: Android Studio (Recommended)

1. Open Android Studio
2. Click **File → Open** and select the `ink` directory
3. Wait for Gradle sync to complete
4. Click the **Run** button (green triangle) or press `Shift + F10`
5. Select a device (emulator or physical device)

### Option 2: Command Line with Emulator

1. **List available emulators:**
   ```bash
   emulator -list-avds
   ```

2. **Start emulator:**
   ```bash
   emulator -avd <avd-name> &
   ```

3. **Install and run:**
   ```bash
   ./gradlew :composeApp:installDebug
   adb shell am start -n com.ink/.MainActivity
   ```

### Option 3: Physical Device (Sideloading)

#### Enable Developer Options:
1. Go to **Settings → About Phone**
2. Tap **Build Number** 7 times
3. Go back to **Settings → Developer Options**
4. Enable **USB Debugging**

#### Install via ADB:
1. **Connect device via USB**

2. **Verify connection:**
   ```bash
   adb devices
   # Should show your device
   ```

3. **Install APK:**
   ```bash
   # Install debug build
   ./gradlew :composeApp:installDebug

   # OR manually install APK
   adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
   ```

4. **Launch app:**
   ```bash
   adb shell am start -n com.ink/.MainActivity
   ```

#### Install via File Transfer:
1. Build the APK: `./gradlew :composeApp:assembleDebug`
2. Copy APK to device (via USB, email, cloud storage)
3. On device: Open file manager → Navigate to APK → Tap to install
4. Allow installation from unknown sources if prompted

## Development Commands

### Clean Build
```bash
./gradlew clean
./gradlew build
```

### Run Tests
```bash
./gradlew test
./gradlew :shared:testDebugUnitTest
```

### Check Dependencies
```bash
./gradlew dependencies
```

### View Build Variants
```bash
./gradlew tasks
```

### Database Schema Export
SQLDelight schema is automatically generated at:
```
shared/src/commonMain/sqldelight/databases/
```

## How It Works

### Timestamp Behavior

Ink implements a unique timestamp philosophy: **timestamps represent when you started writing, not when you saved.**

1. **Creating an Entry:**
   - Tap the + button
   - A new entry is created with the current timestamp
   - This timestamp represents "when you opened the notebook"

2. **Editing Content:**
   - Type your journal entry
   - Tap the checkmark to save
   - The timestamp **does not change** - it still represents when you started

3. **Editing the Timestamp:**
   - Tap the edit icon in the entry screen
   - Adjust the date and time
   - The entry will smoothly animate to its new position in the grid

This allows you to "rewrite history" by backdating entries or organizing them in any temporal order you prefer.

### Reordering Animation

When you change a timestamp:
1. The database updates immediately
2. The Flow emits a new list sorted by timestamp
3. Compose detects the position change (using stable `key = entry.id`)
4. The entry smoothly animates to its new position with a spring animation

## Key Technical Decisions

### Why SQLDelight over Room?

- **KMP-Native**: SQLDelight was designed for Kotlin Multiplatform from day one
- **No Migration Needed**: When you expand to iOS/web, no database rewrite required
- **Type-Safe SQL**: Compile-time verification with generated Kotlin APIs
- **Better Performance**: Optimized for multiplatform scenarios

### Why Separate `shared` and `composeApp` Modules?

- **Clear Separation**: Business logic (shared) vs UI (composeApp)
- **Future-Proof**: Shared module can be consumed by iOS/web later
- **Easier Testing**: Test business logic without UI dependencies
- **Official KMP Practice**: Follows JetBrains recommendations

### Why Material 3?

- **Latest Design System**: Expressive theming with dynamic color
- **Better Accessibility**: Built-in accessibility improvements
- **Future-Proof**: Consistent with modern Android apps
- **Dynamic Color**: Adapts to user's wallpaper (Android 12+)

## Future Expansion

This project is structured for Kotlin Multiplatform expansion:

- **iOS**: Add `iosApp` module with SwiftUI integration
- **Web**: Add `jsMain` source set with Compose for Web
- **Desktop**: Add JVM desktop targets

The `shared` module already includes iOS source sets (`iosMain`) ready for implementation.

## Troubleshooting

### Gradle Sync Failed
```bash
# Refresh dependencies
./gradlew --refresh-dependencies

# Clear Gradle cache
rm -rf ~/.gradle/caches/
./gradlew clean build
```

### ADB Not Found
Ensure `ANDROID_HOME` is set and `platform-tools` is in PATH:
```bash
echo $ANDROID_HOME
which adb
```

### Device Not Detected
```bash
# Restart ADB server
adb kill-server
adb start-server
adb devices
```

### Build Too Slow
Increase Gradle memory in `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx8192m
```

### SQLDelight Code Not Generated
SQLDelight generates code during Gradle build. If you don't see generated code:
```bash
./gradlew :shared:generateCommonMainInkDatabaseInterface
```

## Contributing

1. Create a feature branch: `git checkout -b feature/my-feature`
2. Make changes and test
3. Commit: `git commit -m "Add my feature"`
4. Push: `git push origin feature/my-feature`
5. Open a Pull Request

## License

See [LICENSE](LICENSE) file.

## Resources

- [Kotlin Multiplatform Docs](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)
- [SQLDelight Documentation](https://cashapp.github.io/sqldelight/)
- [Material 3 Guidelines](https://m3.material.io/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)

## Acknowledgments

Built with 2025 best practices, focusing on simplicity, performance, and future extensibility.
