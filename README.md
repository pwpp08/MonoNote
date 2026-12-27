# 📓 MonoNote — The Ultimate Digital Notepad

> **Simplify your life with MonoNote.**  
> A sleek, ultra-minimalist, 100% local-first digital notepad and to-do application for Android built with **Kotlin** and **Jetpack Compose**, inspired by the **shadcn/ui** design philosophy.

---

## ✨ Key Features

### 🔔 1. Interactive Lockscreen & Homescreen Notification (Killer Feature)
- **Always Accessible:** Keeps your active tasks directly in your notification shade and lockscreen.
- **Direct Interactivity:** Tap checkboxes directly from the notification to complete tasks **without opening the app**.
- **Dynamic Previews:** Displays the top 3–5 active tasks with an elegant `+X more items` overflow badge.
- **Show / Hide In-App Toggle:** Turn off or restore the persistent notification with a single tap. When disabled, it is dismissed completely.
- **Boot Recovery:** `BootReceiver` automatically restores the persistent notification and all scheduled reminders when the device reboots.

### 🎨 2. Pure Monochrome shadcn Design System
- **Zinc Aesthetics:** Refined palette from `Zinc-50` to `Zinc-950` with pure black and crisp 1px borders.
- **Standard Dark & Light Modes:** Tailored contrast for night use with minimal eye strain.
- **shadcn-style Components:** Includes custom `MonoButton`, `MonoCard`, `MonoCheckbox`, `MonoBadge`, `MonoTextField`, and `MonoEmptyState`.

### ⚡ 3. Drag-and-Drop Checklist & Nested Subtasks
- **Intuitive Reordering:** Long-press and drag tasks to prioritize your day effortlessly.
- **Hierarchical Subtasks:** Create nested subtask checklists within any root task.
- **Collapsible Completed Archive:** View and restore completed items at any time.

### ⏰ 4. Time-Based Reminders & Exact Alarms
- **Schedule Alarms:** Set exact date and time alerts via Android `AlarmManager`.
- **Heads-up Alerts:** High-priority reminder alerts with quick "Mark Complete" notification actions.

### 🔒 5. 100% Local-First & Private
- **Zero Cloud Dependence:** All notes and tasks are securely stored on-device using **Room SQLite Database**.
- **Instant Response:** Zero latency, zero login requirements, fully functional offline.

---

## 🏗️ Project Architecture

```
app/src/main/
├── AndroidManifest.xml
├── java/com/mononote/app/
│   ├── MonoNoteApplication.kt       # Notification channel creation & app init
│   ├── MainActivity.kt              # Compose NavHost & permission launcher
│   ├── data/
│   │   ├── local/
│   │   │   ├── MonoNoteDatabase.kt  # Room SQLite Database singleton
│   │   │   ├── converters/          # TypeConverters for lists and metadata
│   │   │   └── dao/                 # TaskDao & NoteDao with reactive Flows
│   │   ├── model/                   # TaskItem (with subtasks) & NoteItem
│   │   └── repository/              # TaskRepository, NoteRepository, UserPreferences
│   ├── notifications/
│   │   ├── MonoNotificationManager.kt  # RemoteViews & NotificationCompat builder
│   │   ├── TaskActionReceiver.kt       # Handles inline notification task completion
│   │   ├── ReminderReceiver.kt         # Fires scheduled exact alarm alerts
│   │   ├── BootReceiver.kt             # Restores notifications on device boot
│   │   └── AlarmScheduler.kt           # Exact alarm scheduler with AlarmManager
│   └── ui/
│       ├── theme/                   # Pure Zinc palette, Theme, & Typography
│       ├── components/              # shadcn-inspired components & drag-and-drop
│       ├── screens/                 # HomeScreen, NotesScreen, NoteEditor, Settings
│       └── viewmodel/               # HomeViewModel, NotesViewModel, SettingsViewModel
└── res/
    ├── drawable/                    # Monochrome icons & launcher assets
    ├── layout/                      # Custom RemoteViews layouts for Notification Shade
    └── values/                      # Colors, strings, and themes
```

---

## 🚀 Getting Started

### Requirements
- **Android Studio Iguana | Jellyfish | Koala (2024.1+)** or newer.
- **JDK 17** (configured in Android Studio under `Settings > Build, Execution, Deployment > Build Tools > Gradle`).
- **Android SDK 34** (Min SDK 26, Target SDK 34).

### Running the App
1. Open Android Studio.
2. Select **Open** and choose the `mononote antigravity` folder.
3. Allow Gradle to sync dependencies.
4. Run on an Android Device or Emulator running **Android 8.0 (API 26) through Android 14+ (API 34)**.
