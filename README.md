# xOTP — Modern 2FA Authenticator App

<div align="center">
  <img src="composeApp/src/commonMain/composeResources/drawable/app_icon.png" width="160" height="160" alt="xOTP Icon" />
  
  **A beautiful, premium, cross-platform TOTP / HOTP authenticator application built using Kotlin Multiplatform and Compose Multiplatform.**
  
  *Offline Security • Vibrant Aesthetics • Native Performance*
</div>

---

xOTP is a free, open-source, and private Two-Factor Authentication (2FA) client. It generates secure time-based (TOTP) and counter-based (HOTP) codes compatible with Google Authenticator, Authy, Microsoft Authenticator, and any platform supporting standard `otpauth://` URIs (RFC 6238 and RFC 4226). 

---

## 🌟 Premium Features

- **Robust Encryption & Safety**: All database storage and configuration live locally on your machine—never sent to the cloud, fully private.
- **Smart Startup Lock**: Option to secure the app with a master password. It runs in the background and keeps your accounts secure. (Disabled by default, can be toggled on inside Settings).
- **Intelligent Base32 Key Parsing**: Automatically strips spaces, tabs, and invalid whitespace from your manually typed or pasted secret keys, eliminating standard index-out-of-bounds crashes.
- **Dynamic URI Extraction**: Scanning or pasting URLs like `otpauth://totp/Google:username@domain.com` automatically extracts both the service issuer (`Google`) and account name (`username@domain.com`) instantly.
- **Rich Visual Aesthetics**: Modern Material 3 UI design utilizing a custom Indigo & Teal dark/light/system theme, dynamic progress indicators, and smooth micro-animations.
- **Comprehensive Controls**:
  - **Hide Tokens**: Hide codes by default, click to reveal with an automatic 5-second mask countdown.
  - **Next Code Preview**: View the upcoming code in real-time so you don't enter codes right before they expire.
  - **Search & Filter**: Find your entries instantly as you type.

---

## 🍏 Installation & Run Guide for macOS

### 1. Requirements

- **JDK (Java Development Kit)**: JDK 17 or JDK 21 (Available via Homebrew `brew install openjdk@21` or [Adoptium](https://adoptium.net)).
- **Gradle**: Bundled wrapper (automatically downloaded on first execution).

### 2. Run Directly

1. Open your Terminal in the project root folder.
2. Ensure the wrapper script is executable:
   ```bash
   chmod +x gradlew
   ```
3. Launch the desktop application:
   ```bash
   ./gradlew :composeApp:run
   ```

### 3. Build stand-alone macOS Installers

- **Build `.dmg` Installer**:
  ```bash
  ./gradlew :composeApp:packageDmg
  ```
  *Output: `composeApp/build/compose/binaries/main/dmg/xOTP-1.0.0.dmg`*

- **Build Standalone `.app` Package**:
  ```bash
  ./gradlew :composeApp:createDistributable
  ```
  *Output: `composeApp/build/compose/binaries/main/app/xOTP.app`*

---

## 🔌 Installation & Run Guide for Windows

### 1. Requirements

- **JDK 17 or JDK 21**: Download the installer from [Adoptium](https://adoptium.net). During installation, ensure the options **"Set JAVA_HOME variable"** and **"Add to PATH"** are enabled.

### 2. Run Directly

1. Open your Command Prompt inside the project root folder.
2. Run the Windows wrapper:
   ```cmd
   gradlew.bat :composeApp:run
   ```

### 3. Build standalone Windows Installers

- **Build `.msi` Installer**:
  ```cmd
  gradlew.bat :composeApp:packageMsi
  ```
  *Output: `composeApp\build\compose\binaries\main\msi\xOTP-1.0.0.msi`*

- **Build Standalone `.exe`**:
  ```cmd
  gradlew.bat :composeApp:createDistributable
  ```
  *Output: `composeApp\build\compose\binaries\main\app\xOTP\xOTP.exe`*

---

## 🤖 Installation & Run Guide for Android (Smartphones)

### 1. Requirements
- **Android SDK**: Set up on your system (standard path or defined via the local path in `local.properties`).

### 2. Build the Standalone `.apk` File (Recommended)
You can build a standalone installer APK to copy and install directly on your phone:
1. Open Terminal in the project root folder.
2. Run the compilation task:
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```
3. Locate the built APK at:
   `composeApp/build/outputs/apk/debug/composeApp-debug.apk`
4. Transfer this APK file to your phone (via USB, AirDrop, Google Drive, or email) and open it to install.

### 3. Run and Deploy Natively via USB Debugging
If you have a physical device connected in debugging mode:
1. Enable **USB Debugging** in your phone's *Developer Options*.
2. Connect the phone to your computer via USB.
3. Install and launch the application directly:
   ```bash
   ./gradlew :composeApp:installDebug
   ```

---

## 🍎 Installation & Run Guide for iOS (iPhones)

### 1. Requirements
- **macOS** with **Xcode** installed.
- A configured iOS Simulator or an iPhone connected to Xcode.

### 2. Run via Xcode Simulator / Device
1. Navigate to the `iosApp` folder inside the project.
2. Open the Xcode project:
   ```bash
   open iosApp/iosApp.xcodeproj
   ```
3. In Xcode, select your target device (e.g., iPhone Simulator or your connected iPhone) in the top scheme selector.
4. Click the **Run** (Play) button in the top left, or press `Cmd + R` to compile and deploy!

---

## 📂 Project Structure

```
xOTP/
├── composeApp/
│   └── src/
│       ├── commonMain/               # Shared code for all platforms
│       │   ├── kotlin/…/
│       │   │   ├── App.kt            # Root UI launcher (secure LockScreen check)
│       │   │   ├── ui/
│       │   │   │   ├── screens/
│       │   │   │   │   ├── MainAppScreen.kt   # Account list, search, forms, URL decoder
│       │   │   │   │   └── LockScreen.kt      # Master password lock UI
│       │   │   │   ├── component/
│       │   │   │   │   ├── OtpAccountCard.kt  # Premium countdown card, QR dialog
│       │   │   │   │   ├── SettingsContent.kt # User settings (Themes, drawer options)
│       │   │   │   │   ├── InfoContent.kt     # Interactive 2FA explanation accordions
│       │   │   │   │   ├── CopyButton.kt      # Multiplatform clipboard copy
│       │   │   │   │   └── QrScanner.kt       # Multiplatform QR reader
│       │   │   └── util/
│       │   │       └── OtpGenerator.kt        # TOTP / HOTP algorithm engine
│       │   └── composeResources/     # Shared multiplatform assets
│       │       └── drawable/
│       │           └── app_icon.png           # Beautiful glassmorphic application icon
│       ├── desktopMain/              # JVM Desktop module (main class launcher)
│       └── androidMain/              # Android application module
├── iosApp/                           # iOS native application module (Xcode setup)
├── settings.gradle.kts               # Gradle module properties
└── README.md                         # This user manual
```

---

## 🛠️ Security Settings & Walkthrough

### Activating startup Lock
1. Click the **Settings Gear** icon in the upper-right corner.
2. Under **Security**, toggle **"Lock App on Start"** to enabled.
3. Enter a strong Master Password. (Blank passwords are blocked for safety).
4. The next time you open xOTP, you will be met with a secure lock screen.

### Local Database Location
Your 2FA database is fully offline and saved locally:
- **Desktop (macOS / Windows / Linux)**: SQLite database is stored at `~/.xotp/authenticator.db`
- **Settings configuration**: Native system preferences (`~/.java/.userPrefs`)

*To fully wipe the app and reset your security configurations, delete the database file (`~/.xotp/authenticator.db`). Make sure to backup your credentials first!*

---

## 💬 Troubleshooting

**`Database is locked` error on launch**
- SQLite supports a single active writer. Make sure you don't have multiple instances of the app open at the same time.

**Time-based TOTP codes are not working**
- TOTP calculations rely heavily on your system's clock. Ensure your OS **Automatic Time Synchronization** settings are turned ON. Even a 30-second drift will generate incorrect codes.

**`Permission Denied` in terminal**
- Run `chmod +x gradlew` before running commands on Unix/macOS.

---

## 📄 License

MIT License. Free to use, modify, and distribute.