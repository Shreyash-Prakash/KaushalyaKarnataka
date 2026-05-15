# Kaushalya-Karnataka (Project #92)

**Hyper-Local Blue-Collar Skill Showcase** — Android app for VTU *Android App Development using GenAI*.

Connect local skilled workers (electricians, plumbers, carpenters, painters, masons) with customers in Karnataka towns through digital profiles, transparent service pricing, reviews, and AI-generated skill bios.

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository |
| Local DB | Room (offline browsing) |
| Backend | Firebase Firestore (real-time sync) |
| GenAI | Google Gemini API |
| Min SDK | 26 (Android 8.0+) |

## Features (MVP)

- Worker profile cards (name, trade, location, phone, services)
- Editable **Service Card** catalogue (`Fan Repair: Rs.200`)
- Category search/filter (Electrician, Plumber, Carpenter, Painter, Mason…)
- **Hire Me** → simulated local notification to worker
- Star ratings (1–5) + Review Wall with average rating
- **Room DB** offline cache + **Firestore** sync when configured
- **Gemini** auto-generated 3-sentence skill bio
- Dark / Light theme toggle
- Admin screen to grant/revoke **Verified Worker** badge
- Leaderboard of top-rated workers
- Share profile via WhatsApp / any app
- ImagePicker for job portfolio photos
- Kannada strings (`values-kn`) + English default

## Open in Android Studio

1. **Android Studio Ladybug (2024.2+) or newer**
2. **File → Open** → select the `KaushalyaKarnataka` folder
3. Let Gradle sync (Android Studio will download the Gradle wrapper if needed)

## Configuration

### 1. `local.properties` (project root)

Copy `local.properties.example` to `local.properties`:

```properties
sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=your_gemini_api_key_from_aistudio_google_com
```

Get a Gemini key: [Google AI Studio](https://aistudio.google.com/apikey)

### 2. Firebase (optional but required for real-time sync)

1. Create a project at [Firebase Console](https://console.firebase.google.com/)
2. Add Android app with package `com.sjc.kaushalyakarnataka`
3. Download `google-services.json` → place in `app/`
4. Enable **Firestore** in test mode (or set security rules for production)
5. Collections used: `workers`, `reviews`

Without Firebase, the app still runs with **sample workers** stored in Room.

### 3. Firestore security rules (demo)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read: if true;
      allow write: if true; // tighten for production with Firebase Auth
    }
  }
}
```

## Project Structure

```
app/src/main/java/com/sjc/kaushalyakarnataka/
├── data/          # Models, Room, Firestore, Repository
├── ui/            # Compose screens, theme, navigation
├── viewmodel/     # Home, Detail, Edit, Admin ViewModels
├── util/          # Gemini bio, notifications, theme prefs
├── KaushalyaApp.kt
└── MainActivity.kt
```

## Demo Data

On first launch, four sample workers around Chikkaballapur district are seeded (electrician, plumber, carpenter, painter) with service cards and reviews.

## Student Details (from project document)

- **Name:** Shreyash Prakash  
- **USN:** 1SJ22AD043  
- **College:** SJ C Institute of Technology, Chikkaballapur  
- **Program:** Android App Development using GenAI (VTU Kinetics)

## Success Criteria Checklist

- [x] Editable Service Cards  
- [x] Category search/filter  
- [x] Average star rating from reviews  
- [x] Firebase Firestore sync (when configured)  
- [x] Hire Me simulated notification  
- [x] Offline Room browsing  
- [x] Gemini AI skill bio  
- [x] Admin Verified badge toggle  

## License

Academic project — confidential per VTU project guidelines.
