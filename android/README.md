<div align="center">

<img width="100%" alt="header" src="https://capsule-render.vercel.app/api?type=waving&height=210&text=Mykin%20Catcher&fontAlign=50&fontAlignY=36&fontSize=56&desc=OAuth%20Callback%20Catcher%20for%20Mykin%20ID%20Login&descAlign=50&descAlignY=58"/>

<p>
  <img alt="java" src="https://img.shields.io/badge/Java-Android-f89820?logo=openjdk&logoColor=white"/>
  <img alt="minsdk" src="https://img.shields.io/badge/minSdk-23-111111"/>
  <img alt="targetsdk" src="https://img.shields.io/badge/targetSdk-33-111111"/>
  <img alt="author" src="https://img.shields.io/badge/by-Yuurisandesu-111111"/>
</p>

<p>
  <b>Mykin Catcher</b> is a tiny Android app that catches an OAuth callback for Mykin ID login.<br/>
  When a Mykin bot prints a short login link for its Google OAuth flow, opening that link on a phone ends on a <code>kinapp://callback</code> address that no browser can open. This app registers that address, reads the authorization code and the state value from it, and forwards both straight into the state URL so the login finishes without needing a desktop browser.<br/>
  Built and distributed by <b>Yuurisandesu</b>.
</p>

</div>

---

## Table of Contents

- [Why This App Exists](#why-this-app-exists)
- [Requirements](#requirements)
- [Building the APK](#building-the-apk)
- [Installing on a Phone](#installing-on-a-phone)
- [How It Works](#how-it-works)
- [File Structure](#file-structure)
- [Disclaimer](#disclaimer)

---

## Why This App Exists

Several bots in this account use a Google OAuth login flow to add an account. The flow normally expects the final redirect to land on a web page where the code is read from the address bar and pasted back into the bot by hand. On a phone, the redirect instead lands on a custom scheme link such as `kinapp://callback?code=...&state=...`, and no browser on Android can open a link with no matching app, so the flow would normally get stuck right there with an error page.

This app is that matching app. It does nothing on its own, it only exists so Android has somewhere to send that one link, and once it catches it, it does the one thing a human would otherwise have to do manually: forward the code to wherever the bot's own login step is waiting for it.

---

## Requirements

- Android Studio, or a plain JDK with the Android SDK command line tools
- An Android phone or emulator running Android 6.0 (API 23) or later

---

## Building the APK

### Clone the repository

```bash
git clone https://github.com/Yuurisan-N1/Mykin-ID.git
cd Mykin-ID/android
```

### With Android Studio

1. Open Android Studio and choose **Open**, then select the `android` folder you just cloned
2. Let Gradle sync finish
3. Build the APK from **Build > Build Bundle(s) / APK(s) > Build APK(s)**
4. The finished file appears under `app/build/outputs/apk/`

### From the command line

With the Android SDK and `javac` available, from inside the `android` folder:

```bash
javac -d out -cp "$ANDROID_HOME/platforms/android-33/android.jar" \
  src/com/yuurisan/kincatcher/MainActivity.java
```

A full signed APK still needs a Gradle wrapper and a build config; the command above only compiles the single source file to check it for errors. Using Android Studio is the simplest path to an installable APK.

---

## Installing on a Phone

1. Copy the built APK to the phone, or build directly from Android Studio with the phone connected over USB with developer options and USB debugging turned on
2. Open the APK file on the phone and allow installation from the source it came from if asked
3. The app only needs to be installed once; it has no interface to interact with beyond its home screen

The app never needs to be opened by hand. Android hands it the callback link automatically the moment a `kinapp://callback` address is opened anywhere on the phone, because the app registered itself for that exact scheme and host at install time.

---

## How It Works

The app registers two intent filters in its manifest: one so it shows up as a normal launchable app with its own icon, and one so Android routes any `kinapp://callback` link straight to it.

When a `kinapp://callback` link is opened:

1. The app reads the `code` and `state` query parameters from the link
2. If either parameter is missing, or if `state` does not look like a web address, the app simply closes without doing anything
3. Otherwise, the app opens the system browser with the `state` URL, appending `&code=<the code>` to it, and then closes itself

The `state` parameter is expected to already be the bot's own callback page URL, carried through the entire OAuth round trip by the login provider, so appending the code to it is exactly the step a human would otherwise copy and paste by hand.

Opening the app directly from its icon, with no callback link involved, shows a plain home screen with the app name and a button linking to the GitHub account it was published from; this screen exists only so the app is a valid, launchable Android app and has nothing to do with the login flow itself.

---

## File Structure

```text
android/
├── res/
│   ├── mipmap-hdpi/
│   │   └── ic_launcher.png              # App icon, hdpi density
│   ├── mipmap-mdpi/
│   │   └── ic_launcher.png              # App icon, mdpi density
│   ├── mipmap-xhdpi/
│   │   └── ic_launcher.png              # App icon, xhdpi density
│   ├── mipmap-xxhdpi/
│   │   └── ic_launcher.png              # App icon, xxhdpi density
│   └── mipmap-xxxhdpi/
│       └── ic_launcher.png              # App icon, xxxhdpi density
├── src/
│   └── com/
│       └── yuurisan/
│           └── kincatcher/
│               └── MainActivity.java    # Callback catcher and plain home screen
├── AndroidManifest.xml                  # App identity, intent filters, kinapp scheme registration
├── icon-512.png                         # Source icon at full resolution
└── README.md                            # This file
```

---

## Disclaimer

This app is built for educational and technical exploration purposes. Use it wisely and at your own responsibility.