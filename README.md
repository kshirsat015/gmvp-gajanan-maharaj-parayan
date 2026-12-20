# GMVP — Gajanan Maharaj Vaishvik Parayan (गजानन महाराज वैश्विक पारायण)

Native Android app built with **Kotlin + Jetpack Compose + Material 3 + Firebase**, targeting **10th January** launch.

## Features Implemented
- **Mandir Background & Sacred Theme**: Atmospheric temple interior backdrop (`res/drawable/mandir_bg.jpg`), lotus-lamp emblem (`res/drawable/app_lotus_lamp.jpg`), saffron/kumkum/brass-gold Material 3 light & dark palettes, and edge-to-edge layout.
- **Onboarding & Language Support**: Multi-page onboarding with live **Marathi (`मराठी`) / English** UI toggle. **Adhyay text stays strictly Marathi.**
- **Gmail SSO (Credential Manager + Firebase Auth)**: Wired directly to Firebase Auth; gracefully provides **Preview Mode** until `app/google-services.json` is dropped in.
- **Shri Gajanan Vijay Granth Reader (All 21 Adhyays)**:
  - Strictly Marathi drop-in loader (`app/src/main/assets/granth/`)
  - **1 Page / Day ("1 page day wachaych")** & Full Adhyay reading modes
  - Font size controls (`A-` / `A+`)
  - **Opening Temple Bell & Ending Arzav Music** (`TempleAudioManager` with automatic synthesized fallback until custom audio is supplied)
  - **Simultaneous Sequential Progression** (`read 10 → next 11`, wrapping `21 → 1`)
- **Kalnirnay / Indian Calendar, Streaks & Reminders**:
  - Monthly Panchang grid highlighting **Guruvar (Thursday)**, **Ekadashi**, Pournima, Amavasya & **10 Jan** launch milestone behind a pluggable `KalnirnayDataSource` interface
  - **Streak Calendar heatmap** + **Previous History** tab
  - **Reminders**: Guruvar, Ekadashi-to-Ekadashi cycle, Daily 1-page, and **Custom Additional Schedules** via `AlarmManager` + boot persistence
- **Groups & Sakhali Parayan**:
  - Search groups by name, city, or invite code
  - **Strict caps**: Max **21 members per group**, max **3 joined groups per user**, **unlimited** group creation as admin
  - Create group with **photo, title, location, welcome message, and mode** (`Sakhali`, `Simultaneous`, `Random Allocation`)
  - **Random Adhyay allocator** (zero duplicates)
  - **Floating Adhyay handover** (Release → Pick Up) with pickup alert banner & FCM Cloud Function escalation
  - **Group Chat** with pinned welcome message & system alerts
  - **Group Photo Sharing (max 10 photos)** + full-screen swipeable **Screen of Photos** viewer
- **Global Leaderboard ("Jagat Kiti Chaluye")**: Global parayans, active users, cities/countries, top devotees, top locations, top groups.
- **Parayan Audio Recording**: Record M4A/AAC chants with live timer, playback preview, and upload to Firebase Storage.
- **About Us & All Credits**: Dedication, Granth attribution, Firebase status indicator, and sign out.

## Plug-In Checklist (Ready for Your Verified Assets)

### 1. Connect Live Firebase
1. Create a Firebase project and register Android package `com.gmvp.parayan` (and `com.gmvp.parayan.debug` for debug builds) with your SHA-1 fingerprint.
2. Enable **Authentication → Google**, **Cloud Firestore**, **Firebase Storage**, and **Cloud Messaging**.
3. Download `google-services.json` and place it at:
   ```
   app/google-services.json
   ```
   Gradle automatically detects it and enables the `com.google.gms.google-services` plugin!
4. Deploy backend security rules & Cloud Function from `firebase/`:
   - `firebase/firestore.rules` (enforces 21-member cap, 3-joined-group cap, 10-photo cap)
   - `firebase/storage.rules` (enforces 5 MB image cap, 30 MB audio cap)
   - `firebase/functions/index.js` (sends FCM pickup alerts for unclaimed floating Adhyays)

### 2. Add Verified Marathi Shri Gajanan Vijay Granth Text
Drop `adhyay_01.json` through `adhyay_21.json` into:
```
app/src/main/assets/granth/
```
See `app/src/main/assets/granth/README_GRANTH.txt` for the exact JSON schema. No unverified text is embedded in the app.

### 3. Add Custom Bell & Arzav Music Audio
Drop your audio files into `app/src/main/res/raw/`:
- `temple_bell.mp3` (or `.wav`)
- `arzav_ending.mp3` (or `.wav`)

Until these are supplied, `TempleAudioManager` plays a serene synthesized brass bell chime and devotional tanpura ending cadence automatically.

### 4. Plug in Official Kalnirnay Feed (Optional)
Implement `KalnirnayDataSource` in `data/calendar/KalnirnayEngine.kt` with your licensed Kalnirnay API/JSON feed.

## iOS Parity Blueprint (Next Step)
- Both iOS (SwiftUI) and Android share the exact same **Firebase Auth, Firestore collections (`users`, `groups`, `messages`, `photos`, `recordings`, `stats/global`), Storage paths, and FCM topics (`group_{groupId}`)**.
- Next deliverable: **One-Page Launch Website** directing users to Google Play & Apple App Store with general info, About Us, and download links.
