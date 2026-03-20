# 🔥 Code Tracker

A full-featured Android app to track your **LeetCode** and **Codeforces** daily coding streaks — with hourly notifications, deep analytics, and home screen widgets.

Built with **Jetpack Compose · Hilt · Retrofit · WorkManager · Glance Widgets · DataStore**

---

## 📁 Folder Structure

```
CodeTracker/                          ← Root project
│
├── .gitignore                        ← Git ignore rules
├── README.md                         ← This file
├── build.gradle                      ← Root Gradle config (plugin versions)
├── settings.gradle                   ← Project name + module includes
├── gradle.properties                 ← JVM args, AndroidX flags
├── gradlew / gradlew.bat             ← Gradle wrapper scripts
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar        ← Wrapper binary (auto-downloaded)
│       └── gradle-wrapper.properties ← Gradle 8.2 distribution URL
│
└── app/                              ← App module
    ├── build.gradle                  ← App dependencies + build config
    ├── proguard-rules.pro            ← Proguard / R8 rules
    │
    └── src/main/
        │
        ├── AndroidManifest.xml       ← Permissions, activities, receivers, widgets
        │
        ├── java/com/codetracker/
        │   │
        │   ├── CodeTrackerApp.kt     ← Application class: notification channels + WorkManager setup
        │   ├── MainActivity.kt       ← Entry point, splash screen, Compose host
        │   │
        │   ├── data/
        │   │   ├── api/
        │   │   │   ├── CodeforcesApi.kt      ← Retrofit interface: Codeforces REST API
        │   │   │   └── LeetCodeApi.kt        ← Retrofit interface: LeetCode GraphQL
        │   │   ├── models/
        │   │   │   └── Models.kt             ← All data classes (stats, settings, API responses)
        │   │   └── repository/
        │   │       └── TrackerRepository.kt  ← Single source of truth: fetch + streak logic
        │   │
        │   ├── di/
        │   │   └── NetworkModule.kt          ← Hilt DI: Retrofit + OkHttp instances
        │   │
        │   ├── notifications/
        │   │   └── BootReceiver.kt           ← Restart WorkManager after device reboot
        │   │
        │   ├── ui/
        │   │   ├── screens/
        │   │   │   ├── Navigation.kt         ← NavHost: home / settings / analysis routes
        │   │   │   ├── HomeScreen.kt         ← Dashboard: streaks, today status, platform stats
        │   │   │   ├── SettingsScreen.kt     ← Profile setup, notification hours, widget guide
        │   │   │   └── AnalysisScreen.kt     ← Rating progress, milestones, insights
        │   │   ├── theme/
        │   │   │   ├── Theme.kt              ← Cyberpunk dark palette + MaterialTheme setup
        │   │   │   └── Typography.kt         ← Custom type scale
        │   │   └── viewmodel/
        │   │       └── MainViewModel.kt      ← UiState management, refresh logic
        │   │
        │   ├── widget/
        │   │   ├── StreakWidget.kt           ← Glance 2×2 widget: live streak numbers
        │   │   ├── StreakWidgetReceiver.kt   ← AppWidgetReceiver for streak widget
        │   │   ├── StatsWidget.kt            ← Glance 4×2 widget: solved count + today status
        │   │   ├── StatsWidgetReceiver.kt    ← AppWidgetReceiver for stats widget
        │   │   └── WidgetEntryPoint.kt       ← Hilt EntryPoint for widget → repo access
        │   │
        │   └── workers/
        │       └── DailyReminderWorker.kt    ← Hourly WorkManager task: fetch + notify
        │
        └── res/
            ├── values/
            │   ├── strings.xml               ← App name, widget descriptions
            │   ├── colors.xml                ← Color resources
            │   └── themes.xml                ← AppTheme + SplashScreen theme
            ├── xml/
            │   ├── streak_widget_info.xml    ← Widget metadata (size, update period)
            │   ├── stats_widget_info.xml     ← Widget metadata (size, update period)
            │   └── network_security_config.xml ← HTTPS enforcement for API domains
            └── mipmap-{hdpi,xhdpi,xxhdpi,xxxhdpi}/
                ├── ic_launcher.png           ← App icon (72/96/144/192 px)
                └── ic_launcher_round.png     ← Round icon variant
```

---

## ✨ Features

| Feature | Details |
|---|---|
| 🧩 LeetCode Tracking | Streak, total solved, difficulty breakdown (Easy/Medium/Hard), acceptance rate, global ranking |
| ⚡ Codeforces Tracking | Rating, rank, max rating, today's solves, streak, recent submissions with verdicts |
| 🔔 Hourly Notifications | Fires every hour within your set quiet window until today's challenge is complete |
| 📊 Analysis Screen | Rating progress bar, difficulty distribution, milestone tracker, AI-style personalized insights |
| 🏠 Home Screen Widgets | **Streak Widget** (2×2) and **Stats Widget** (4×2) — both update every hour |
| 🌑 Cyberpunk Dark UI | Deep navy `#090E1A` base with neon cyan / purple / green accents — zero white backgrounds |
| 💾 Persistent Settings | DataStore preferences survive reboots; WorkManager restarts via `BootReceiver` |

---

## 🚀 GitHub Setup & Push

### 1 — Create a new repo on GitHub
Go to https://github.com/new, name it `CodeTracker`, set it to **Public** or **Private**, and **do NOT** initialize with README (you already have one).

### 2 — Initialize and push
```bash
cd CodeTracker
git init
git add .
git commit -m "feat: initial commit — CodeTracker Android app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/CodeTracker.git
git push -u origin main
```

### 3 — Verify on GitHub
Your repo should show the full source tree with all 21 Kotlin files.

---

## 🛠️ Local Development Setup

### Requirements
- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK 17** (bundled with Android Studio)
- **Android SDK 34** (install via SDK Manager)
- Min device/emulator: **Android 8.0 (API 26)**

### Steps
```bash
# 1. Clone your repo
git clone https://github.com/YOUR_USERNAME/CodeTracker.git
cd CodeTracker

# 2. Open in Android Studio
# File → Open → select the CodeTracker folder
# Click "Sync Now" when Gradle prompts

# 3. Run
# Connect device or start emulator, press ▶️
# Grant Notifications permission on first launch

# 4. Configure
# Tap ⚙️ Settings → enter your handles → SAVE & REFRESH
```

---

## 📱 Adding Home Screen Widgets

1. Long-press your Android **home screen**
2. Tap **Widgets**
3. Scroll to find **Code Tracker**
4. Drag **Streak Widget** (2×2, compact) onto your home screen
5. Optionally also drag **Stats Widget** (4×2, wide) for full detail
6. Both widgets **auto-refresh every hour** alongside notifications

---

## 🌐 APIs Used

| Platform | Base URL | Type | Auth |
|---|---|---|---|
| Codeforces | `https://codeforces.com/api/` | REST | None — public |
| LeetCode | `https://leetcode.com/graphql` | GraphQL | None — public |

No API keys, no accounts, no tokens required.

---

## 🔔 Notification Logic

```
Every hour (via WorkManager PeriodicWork):
  ↓
  Fetch fresh data from Codeforces + LeetCode APIs
  ↓
  Is current hour within notifyStart..notifyEnd? (user-configurable)
  ↓ YES
  Is today's challenge complete on ALL active platforms?
  ↓ NO → Fire notification with streak-at-risk warning
  ↓ YES → Skip notification, update widgets silently
```

Notifications resume automatically after device reboot via `BootReceiver`.

---

## 🎨 Color Palette

| Token | Hex | Used For |
|---|---|---|
| `Background` | `#090E1A` | App background |
| `Surface1` | `#0F1629` | Cards |
| `Surface2` | `#141D35` | Input fields |
| `NeonCyan` | `#00E5FF` | Primary accent, titles |
| `NeonPurple` | `#7C4DFF` | Secondary accent, analysis |
| `NeonGreen` | `#00E676` | Success, streak done, easy problems |
| `LeetCodeOrange` | `#FFA116` | LeetCode branding |
| `CodeforcesBlue` | `#1890FF` | Codeforces branding |
| `StreakFire` | `#FF5722` | Streak warnings, pending status |
| `TextPrimary` | `#E8F0FE` | Main text |
| `TextSecondary` | `#8899BB` | Subtitles, labels |
| `TextMuted` | `#445577` | Disabled / timestamps |

---

## 🐛 Troubleshooting

| Problem | Fix |
|---|---|
| "User not found" | Username is case-sensitive — check exact spelling on the platform |
| No notifications arriving | Settings → Apps → Code Tracker → Notifications → Enable |
| Widget shows stale data | Widgets update every hour; open the app and tap 🔄 to force refresh |
| Codeforces streak shows 0 | Calculated from last 200 submissions — requires recent activity |
| LeetCode "today" still pending | The LeetCode calendar API can have a 10–15 min delay |
| Gradle sync fails | File → Invalidate Caches → Restart, then Sync again |

---

## 📦 Tech Stack

```
Language        Kotlin 1.9.10
UI              Jetpack Compose (BOM 2024.01.00)
DI              Hilt 2.48
Networking      Retrofit 2.9.0 + OkHttp 4.12.0
Background      WorkManager 2.9.0
Widgets         Glance 1.0.0
Storage         DataStore Preferences 1.0.0
Navigation      Navigation Compose 2.7.6
Splash          Core SplashScreen 1.0.1
Min SDK         26 (Android 8.0)
Target SDK      34 (Android 14)
```
