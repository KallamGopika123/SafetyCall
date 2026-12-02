# SafetyCall

SafetyCall is an Android personal-safety app. In danger, you can trigger a **realistic fake incoming call** by saying a keyword or pressing a shortcut. While you "talk" on the fake call, you can secretly send an **SOS message** or your **live location** to your emergency contact by pressing a key on the dial pad.

**Requires:** Android 7.0 (API 24) or newer. Works best on a real phone with a SIM card (it sends SMS).

---

## How it works

### 1. First-time setup
1. Open the app and grant the permissions it asks for (see the list below).
2. Save your **emergency contact**: enter a name and phone number. The name is shown as the caller name on the fake call.

### 2. Ways to trigger the fake call
| Method | What to do |
|---|---|
| **SOS button** | Tap the SOS button on the main screen. |
| **Voice keywords** | Turn on the microphone toggle, then say a distress word such as *help, SOS, danger, emergency, save me, call police, bachao*. |
| **Volume keys** | On the SOS screen, hold **Volume Up + Volume Down** together for 1.5 seconds. If voice detection is off, this turns it on; if it is already on, it triggers the call. |

### 3. The fake call
- The phone shows an **incoming call screen** with your contact's name, ringtone and vibration. It can pop up over the lock screen.
- Tap **Accept** to open the in-call screen with a running call timer, so anyone nearby sees a normal phone call. Tap **Reject** to dismiss it.

### 4. Secretly send an alert during the call
On the fake call's dial pad:
- Press **1** to send an SOS SMS to your emergency contact.
- Press **2** to send your current location to your emergency contact.

### Good to know
- After a keyword triggers a call, the microphone **stops listening** until you press the SOS button or use the volume keys again. This avoids repeated false triggers.
- There is a **15-second cooldown** between voice triggers.
- Voice detection runs as a background (foreground) service with a notification, and restarts after the phone reboots.

---

## Permissions used

| Permission | Why it is needed |
|---|---|
| SMS | Send the SOS message |
| Location | Send your position |
| Microphone | Listen for distress keywords |
| Phone / Calls | Fake call and emergency calling |
| Display over other apps | Show the call screen on top of other apps and the lock screen |
| Notifications / Foreground service | Keep voice detection running |
| Receive boot completed | Restart the service after reboot |

---

## How to install (APK)

1. Go to the **Releases** page of this repository and download `app-debug.apk` on your phone.
2. Tap the APK. If Android blocks it, tap **Settings** and enable **Allow from this source**, then go back and tap **Install**.
3. **Play Protect warning:** tap **More details → Install anyway**.
   If there is no such option, open **Play Store → profile icon → Play Protect → Settings (gear)**, turn off **Scan apps with Play Protect**, install the app, then turn it back on.
4. **Android 13 and newer, restricted settings:** if a permission is greyed out, long-press the app icon → **App info** → tap **⋮** (top right) → **Allow restricted settings**.
5. Open the app and allow all permissions, including **Display over other apps** (Settings → Apps → SafetyCall → Display over other apps → on).
6. In phone settings, set the app's battery usage to **Unrestricted** so voice detection keeps running in the background.
7. Save your emergency contact, and test the app once.

---

## Build from source

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone the repo:
   ```bash
   git clone https://github.com/kallamgopika123/SafetyCall.git
   ```
3. In Android Studio choose **File → Open**, select the `SafetyCall` folder, and wait for Gradle sync.
4. Connect a phone (USB debugging on) and click **Run**.

To build an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

---

## Project structure

```
app/src/main/java/com/example/safetycall/
├── MainActivity.java          Entry screen
├── PermissionActivity.java    Asks for all permissions
├── RegisterContactActivity.java  Saves emergency contact
├── SosActivity.java           SOS button, mic toggle, volume-key shortcut
├── VoiceService.java          Background keyword detection
├── IncomingCallActivity.java  Fake incoming call screen
├── FakeCallActivity.java      In-call screen and secret keypad actions
├── SmsHelper.java             Sends SMS
├── LocationHelper.java        Gets location
└── BootReceiver.java          Restarts service after reboot
```

---

## Disclaimer

SafetyCall is a personal-safety aid and is **not a replacement for calling emergency services**. SMS delivery and location accuracy depend on your SIM, network and device. Always test the app before relying on it.
