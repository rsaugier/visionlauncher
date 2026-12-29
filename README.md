# Vision Launcher

*[Version française](README.fr.md)*

## Why this app

[Guided Vision](https://support.google.com/accessibility/android/answer/18365638?hl=en), a mode of Gemini Live, describes aloud what the phone's camera sees and answers questions about it. It can help blind and low-vision people with things like reading a label or finding an object.

But starting it almost requires being able to see. You have to find the right app or a small accessibility button, wait without knowing whether it is working, then find your way back to the home screen. One wrong tap can leave you stuck on an unfamiliar screen.

Vision Launcher removes these obstacles, so that a person who cannot read the screen can start and stop Guided Vision without help:

- **One action:** the home screen is a single button that covers almost the whole screen, ready as soon as the phone is on.
- **Sound at every step:** the phone says what is happening, including when something fails.
- **A simple way to stop:** say goodbye to Gemini or press the power button, and the phone returns to the button by itself.

The app does not replace Gemini: it only makes it easier to reach. A sighted person sets up the phone once.

> **Warning:** Guided Vision can make mistakes. Google states that it is not a mobility aid, and must not be used for navigation or obstacle detection.

This is an independent project, not affiliated with Google.

## What the user hears and does

1. The home screen says: "Home. To see, touch the middle of the screen."
2. A tap anywhere on the button makes the phone vibrate and say "Opening vision. Please wait."
3. A tick every 2 seconds means that Gemini is still starting. It stops when the camera opens.
4. The user talks with Gemini.
5. To finish, the user says goodbye to Gemini or briefly presses the power button. The phone returns to the button.

If something goes wrong, the app says what to do, aloud and on screen. With TalkBack on, the app skips its welcome message, because TalkBack already announces the screen.

## Phone setup

This must be done once by a sighted person, and takes several steps in the Android settings. The names below are those of a recent Pixel-style Android in English; other brands may place them elsewhere.

### What you need

- A phone with Android 12 or later.
- The Gemini app, up to date and signed in to a Google account. Do not compare Gemini version numbers: Google changed the numbering, and 1.0.411 (December 2026) is newer than 1.0.1009.
- Guided Vision available on that phone. Google is rolling it out gradually.
- A computer to build the app and install it: there is no ready-made download yet.

### 1. Prepare Guided Vision

1. In Gemini, tap the profile picture, then Settings, and turn on **Use Guided Vision in Live**.
2. Start Gemini Live once with the camera, and accept the microphone and camera permissions.
3. In the Android settings, open **Accessibility > Guided Vision**, turn on **Guided Vision shortcut**, and choose **Accessibility button**.

Guided Vision must be the **only** shortcut on the Accessibility button. With several, Android may show a menu instead of opening Guided Vision.

### 2. Install the app

1. On the phone, turn on [USB debugging](https://developer.android.com/studio/debug/dev-options), then connect the phone to the computer.
2. [Build and install the app](#build).

### 3. Turn on the Vision Launcher service

1. In the Android settings, open **Accessibility > Vision Launcher** and turn on the service.
2. Leave the **Vision Launcher shortcut off**. If it is on, the big button no longer opens Guided Vision.

If you copied the APK to the phone instead of installing it over USB, Android 13 or later may refuse with a "Restricted setting" message. Open **Settings > Apps > Vision Launcher**, then the three-dot menu, and choose **Allow restricted settings**.

### 4. Test, then make it the home screen

1. Open **Vision Launcher**, listen to the welcome message, and tap the button. Guided Vision should open.
2. Say goodbye to Gemini. After a few seconds, the phone should return to the button.
3. If this works, open **Settings > Apps > Default apps > Home app** and choose **Vision Launcher**.

### 5. Recommended settings

- **Three-button navigation**, so that the Home button is always in the same place.
- **No PIN**, if the user accepts the risk: anyone who picks up the phone can then use it. With a PIN, it must be entered after every restart and each time the screen locks, before Vision Launcher can open.

### Going back

To return to the previous home screen, open the settings from the notification shade and choose another app in **Apps > Default apps > Home app**.

## Troubleshooting

| What the app says | What to do |
| --- | --- |
| "Vision is not available…" | Install, enable or update Gemini. If it is up to date, Google may have changed Guided Vision: see [Limits](#limits). |
| "Someone must turn on Vision Launcher in the accessibility settings…" | Turn on the Vision Launcher service (step 3). Android turns it off if the app is force-stopped. |
| "Vision is blocked by its own shortcut…" | Turn off the Vision Launcher shortcut (step 3). |
| "…choose Guided Vision as the only shortcut of the Accessibility button." | Repeat step 1, and remove any other shortcut from the Accessibility button. |
| "Vision did not open…" | Try again. If it still fails, tap the Accessibility button of Android itself: if that fails too, the problem is in Gemini or its settings. |
| "Vision did not start…" | No camera opened within 45 seconds. Check the internet connection, and that Gemini may use the camera. |
| Nothing, or English on a phone set to another language | Install a voice for the phone's language in the text-to-speech settings of Android. |

For the logs, connect the phone and run `adb logcat -s VisionLauncher`.

## How it works

The app has no network access and does not use the camera or the microphone itself. It has three classes, in [`app/src/main/java`](app/src/main/java/io/github/rsaugier/visionlauncher):

| Class | Role |
| --- | --- |
| `MainActivity` | The home screen: the button, the spoken messages and the setup checks. |
| `VisionService` | The accessibility service, which presses the Accessibility button and returns to the home screen. |
| `SessionWatcher` | Follows a Guided Vision session from the outside, to know when it starts and ends. |

### Opening Guided Vision

The big button asks Android to press its own Accessibility button (`GLOBAL_ACTION_ACCESSIBILITY_BUTTON`), whose shortcut is Guided Vision. Only an accessibility service may do this, which is why Vision Launcher must be turned on in the accessibility settings. The service receives no events and cannot read the screen.

Version 0.1 started the target of that shortcut directly: `com.google.android.apps.bard/.shellapp.VisualInterpreterShortcutActivity`. In our tests with Gemini 1.0.411, this activity closed at once when an app or adb started it, and opened Gemini when the system did.

Android offers a shortcut for every accessibility service, and an app cannot hide or lock it. So before each launch, the app checks that Guided Vision is the only shortcut of the Accessibility button. If it is not, the app says so instead of opening Android's menu.

### Following the session

Android tells any app when a camera or the microphone is in use, without giving access to images or sound.

- **Start:** the app ticks every 2 seconds until a camera opens. If the home screen is still showing after 5 seconds, or if no camera has opened after 45 seconds, the app says so aloud.
- **End:** when the cameras and the microphone have all been free for 4 seconds, the service returns to the home screen. A camera pause alone does not end the session, because the microphone stays in use. Putting Gemini Live on hold frees both, so it does end it.
- **Phone calls:** the service never leaves the screen of a ringing or ongoing call.

### Ending with the power button

Switching the screen off during a session also returns to the home screen, except during a phone call. Gemini then closes the camera but, on our phone without a lock screen, keeps listening. An app cannot stop another one, so the service takes the audio focus for up to 10 seconds to ask Gemini to be quiet. In our test (Gemini 1.0.411, December 2026), Gemini then released the microphone at once.

According to Google, the conversation goes on if "Use Gemini without unlocking" is on in the Gemini settings (Gemini on lock screen), and is put on hold if it is off.

### Limits

- The app relies on undocumented parts of Android and Gemini: the name of the Guided Vision activity and the `accessibility_button_targets` setting. Google may change them.
- It has only been tested on one phone, a Fairphone 3.

## Languages

The app follows the phone's language, for both the displayed and the spoken messages: English, Arabic, Dutch, French, German, Hindi, Italian, Japanese, Polish, Portuguese, Spanish and Turkish. On Android 13 or later, you can also choose a language for this app only, in **Settings > Apps > Vision Launcher > Language**.

If the phone has no voice for its language, the app speaks English.

All translations except English and French are machine-made and have not been reviewed by native speakers. Corrections are welcome.

### Adding or correcting a translation

1. Copy [`app/src/main/res/values/strings.xml`](app/src/main/res/values/strings.xml) to `values-xx/strings.xml`, where `xx` is the language code. Leave out `app_name`.
2. Set `tts_language` to the same code: it chooses the voice.
3. Translate the messages. Most are read aloud, so keep them short and easy to follow by ear.
4. For Guided Vision and the Accessibility button, use the names shown by Android and Gemini in that language, so that a helper can find them. Google's [help page](https://support.google.com/accessibility/android/answer/18365638) has them: change its language at the bottom of the page.
5. Run `gradlew lintDebug`, which reports missing messages. The language is added to the Android settings automatically.

## Build

You need the Android SDK (platform 35) and JDK 17 or later. [Android Studio](https://developer.android.com/studio) includes both: open the folder, connect the phone, and click Run.

From the command line, with the phone connected:

```
gradlew installDebug
```

On macOS or Linux, use `./gradlew`. To get only the APK, run `gradlew assembleDebug`; it is written to `app/build/outputs/apk/debug`.

`install.bat` (Windows) installs an APK named `VisionLauncher-<version>.apk` from this folder and keeps a log, which helps when someone else has to do it. The expected version is set at the top of the file.

An APK built on another computer has a different signature, so Android refuses it as an update. Uninstall Vision Launcher first, then repeat steps 2 to 4 of the setup.

## Licence

[MIT](LICENSE)
