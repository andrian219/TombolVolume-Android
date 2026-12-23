<p align="center"><a href="README.md">English</a> | <a href="README.id.md">Bahasa Indonesia</a></p>

<p align="center">
  <img src="docs/logo.png" alt="Tombol Volume logo" width="140">
</p>

# Tombol Volume

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue.svg" alt="GPL-3.0 License"></a>
  <a href="https://github.com/andrian219/TombolVolume-Android/releases/latest"><img src="https://img.shields.io/github/v/release/andrian219/TombolVolume-Android?label=Version&amp;color=informational" alt="Latest version"></a>
  <a href="https://github.com/andrian219/TombolVolume-Android/releases"><img src="https://img.shields.io/github/downloads/andrian219/TombolVolume-Android/total?label=Downloads" alt="Downloads"></a>
</p>

<p align="center">
  <a href="https://github.com/andrian219/TombolVolume-Android/releases/latest"><img src="https://img.shields.io/badge/Download_APK-Latest-1DB954?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Download the latest APK" height="40"></a>
</p>

Tombol Volume is an Android application by Riel Labs with two small buttons that float above other applications: a volume button and a power button. The application displays no advertisements and requires no internet permission.

## App Screenshots

<p align="center">
  <img src="docs/tampilan-pengaturan.jpg" alt="Tombol Volume settings" width="720">
</p>

<p align="center">
  <em>Settings: button colour, opacity, and size.</em>
</p>

## Features

### Volume Button

- Tap once to display the device's built-in volume panel.
- Tap twice to mute or restore media sound (can be disabled in settings).

### Power Button

- Tap once to display the device's built-in power menu, the same as holding the physical power button. The application does not turn the device off directly; the final choice remains with the user on the system menu.
- Tap twice to lock the screen.

### Settings

- Show or hide the volume button and power button separately.
- Choose the button colour.
- Adjust button opacity (transparency) and size; the minimum size is 28 dp.
- Lock the button positions so they do not shift.
- The position of each button is remembered by the application.
- Colour, opacity, and size changes apply immediately to both buttons.

## Installation

1. Download `TombolVolume-v1.1.0.apk` from the **Releases** page of this repository.
2. Install the APK file on an Android 8.0 or newer device.
3. Open the application, then enable the buttons you wish to use.
4. Allow the application to display over other applications when Android asks.

## Permissions and Privacy

- **Display over other applications**: required so the buttons can float above other applications.
- **Accessibility service**: required only for the power button, so the application can ask Android to display the built-in power menu and lock the screen. The Tombol Volume accessibility service does not read screen contents.
- **Notifications and foreground service**: used so the buttons remain displayed while enabled.
- The application requests no internet permission and displays no advertisements.

## Building from Source

Requirements: JDK 17, Gradle 8.7, and Android SDK 34.

```bash
gradle assembleDebug
```

The built APK file is located in `app/build/outputs/apk/debug/`. Fixed signing configuration is optional and is read from the environment variables `KEYSTORE_TETAP`, `KEYSTORE_PASSWORD`, and `KEY_PASSWORD`; the keystore file is not included in this repository.

Application package: `com.riellabs.tombolvolume`

## License

This project is licensed under the GPL-3.0 License. See the [LICENSE](LICENSE) file for full details.

## Support

<p align="center"><a href="https://trakteer.id/riel283"><img src="https://img.shields.io/badge/Support_on-Trakteer-BF1E2E?style=for-the-badge" alt="Support on Trakteer" height="40"></a></p>
