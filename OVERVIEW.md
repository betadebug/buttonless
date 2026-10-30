# Buttonless – Project Overview & Technical Architecture

## 1. Executive Summary & Problem Statement

**Buttonless** is a utility application designed to solve a critical hardware accessibility challenge: controlling Android system volume when physical volume buttons are broken, unresponsive, sticky, or physically inaccessible.

Rather than running heavy background services, requesting risky accessibility permissions, or drawing persistent screen-overlay buttons that interfere with touchscreen gestures, **Buttonless leverages Android's native Quick Settings (QS) Tile architecture, App Shortcuts, and lightweight Home Screen Widgets**.

With Buttonless, users can trigger the **official Android native floating volume slider** or manage system audio streams through multiple non-intrusive entry points with zero background battery drain and complete tactile confirmation.

---

## 2. Core Concept & Key Mechanism

### The Fundamental Mechanism
When users press a physical volume rocker, the Android OS calls internal audio APIs to display the floating volume panel. Buttonless programmatically reproduces this exact behavior without hardware input:

```kotlin
audioManager.adjustSuggestedStreamVolume(
    AudioManager.ADJUST_SAME,
    AudioManager.USE_DEFAULT_STREAM_TYPE,
    AudioManager.FLAG_SHOW_UI
)
```

- **`AudioManager.ADJUST_SAME`**: Directs Android to keep the volume level identical (no unintended volume jumps or muting).
- **`AudioManager.USE_DEFAULT_STREAM_TYPE`**: Dynamically targets whichever audio stream is currently relevant (e.g., active media playback, incoming ringtone, or in-call audio).
- **`AudioManager.FLAG_SHOW_UI`**: Instructs the Android System UI framework to inflate and display the native floating volume slider dialog.

Once the floating panel appears, the user can use Android's native sliders or tap the three-dots expand icon to adjust all audio streams.

---

## 3. Complete App Feature Suite

Buttonless provides a comprehensive, lightweight suite of volume management features designed for instant accessibility from anywhere in the OS:

### 1. Dynamic Quick Settings Tile
- **Live Volume Subtitle (Android 10+ / API 29+)**: The tile dynamically displays the active media volume level (e.g., `"Media: 75%"` or `"Muted"`) as soon as the notification shade expands.
- **Adaptive Visual Icons**: Automatically switches icons based on stream state (`round_volume_off_24` when muted or 0%, `round_volume_down_24` below 50%, and `round_volume_up_24` at 50% or above).
- **Active / Inactive Tile State**: Sets `Tile.STATE_ACTIVE` when media sound is active/unmuted and `Tile.STATE_INACTIVE` when muted.
- **Secure Lock Screen Support**: Safely prompts for unlock using `unlockAndRun` before triggering the volume panel when the device is locked.

### 2. Instant Access Extensions (Shortcuts & 1x1 Home Widget)
- **App Launcher Shortcuts (`shortcuts.xml`)**:
  - *"Volume Panel"*: Immediately opens the system floating volume slider without launching the full dashboard.
  - *"Mute / Unmute Media"*: Headless one-tap media mute toggle powered by `MuteToggleActivity`, providing immediate tactile feedback and toast notification.
  - Shortcuts can be long-pressed on the launcher and pinned directly to the home screen as 1x1 icons.
- **1x1 Home Screen Widget (`VolumeWidgetProvider`)**:
  - A clean, circular Material 3 trigger button placed on the home screen.
  - Uses `PendingIntent.getActivity()` with zero background memory footprint or battery consumption.

### 3. Interactive Multi-Stream Dashboard & Audio Hub
- **Multi-Stream Sliders**: Interactive Material 3 sliders for all major Android audio streams:
  - 🎵 **Media Volume** (`STREAM_MUSIC`)
  - 🔔 **Ring Volume** (`STREAM_RING`)
  - 💬 **Notification Volume** (`STREAM_NOTIFICATION`)
  - ⏰ **Alarm Volume** (`STREAM_ALARM`)
- **Direct Stream Mute / Unmute**: Each slider includes an interactive mute icon button to toggle silence or restore volume levels.
- **Ringer Mode Selector**: Dedicated Material 3 filter chip group for switching between **Normal**, **Vibrate**, and **Silent** modes with live synchronization to system audio events.

### 4. Tactile Haptic Feedback Engine
- **Tactile Rocker Emulation**: Restores the physical sensation of hardware volume buttons by vibrating on:
  - Primary button, tile, shortcut, and widget taps (`performClick`).
  - Slider scrubbing steps (`performTick`).
  - Reaching minimum or maximum volume boundaries (`performLimit`).
- **Modern & Legacy Compatibility**: Utilizes Android 12+ `VibratorManager` with seamless fallback to legacy `Vibrator`.
- **In-App Toggle**: User-facing toggle switch on the dashboard to enable or disable haptic feedback at will.

### 5. Adaptive Quick Settings Onboarding
- **Android 13+ (API 33+)**: One-tap in-app trigger communicating with `StatusBarManager.requestAddTileService` to display the official system addition prompt.
- **Android 12 and Below (API 28–32)**: Automatically presents interactive, numbered manual instructions to drag the tile into active Quick Settings.

---

## 4. Architectural Design & SOLID Principles

Buttonless is engineered following modern Android development practices, **MVVM (Model-View-ViewModel)** architecture, and the **SOLID** design principles.

```
┌────────────────────────────────────────────────────────────────────────────────┐
│                                  VIEW LAYER                                    │
│  MainActivity (Compose) | VolumeTriggerActivity | MuteToggleActivity            │
│  VolumeTileService (QS) | VolumeWidgetProvider (1x1 Widget)                     │
└──────────────────────────────────────┬─────────────────────────────────────────┘
                                       │ Observes State / Dispatches Events
                                       ▼
┌────────────────────────────────────────────────────────────────────────────────┐
│                               VIEWMODEL LAYER                                  │
│             MainViewModel (StateFlow<MainUiState>)                             │
└──────────────────────────────────────┬─────────────────────────────────────────┘
                                       │ Calls Repository & Haptics Abstractions
                                       ▼
┌────────────────────────────────────────────────────────────────────────────────┐
│                          MODEL / REPOSITORY LAYER                              │
│  VolumeRepository (Interface)      ◄── SystemVolumeRepository (AudioManager)   │
│  HapticsManager (Interface)        ◄── SystemHapticsManager (VibratorManager)  │
│  Domain Models (AudioStreamType, RingerMode, StreamUiModel)                   │
└────────────────────────────────────────────────────────────────────────────────┘
```

### SOLID Principles Compliance
1. **Single Responsibility Principle (SRP)**:
   - `VolumeTileService`: Solely manages Quick Settings tile lifecycle, dynamic state rendering, and click delegation.
   - `VolumeTriggerActivity` & `MuteToggleActivity`: Transient trampoline activities that execute an audio action, emit tactile feedback, and finish in 0 ms.
   - `VolumeWidgetProvider`: Delivers remote widget layout and click dispatch.
   - `SystemVolumeRepository`: Encapsulates all interactions with `AudioManager`, `ContentObserver`, and system broadcasts.
   - `SystemHapticsManager`: Solely handles hardware vibrator interactions and effects.
   - `MainViewModel`: Exclusively manages UI presentation state and reactive volume observation without referencing Android views or UI contexts.
   - `MainActivity`: Pure declarative UI rendering with Jetpack Compose.
2. **Open/Closed Principle (OCP)**:
   - The data layer relies on abstract contracts (`VolumeRepository`, `HapticsManager`). New audio triggers or alternative output controllers can implement these interfaces without changing existing presentation logic.
3. **Liskov Substitution Principle (LSP)**:
   - `FakeVolumeRepository` or `NoOpHapticsManager` in test suites satisfy complete contracts without unexpected behavior.
4. **Interface Segregation Principle (ISP)**:
   - Interfaces are segregated by domain purpose (`VolumeRepository` for audio management, `HapticsManager` for tactile effects).
5. **Dependency Inversion Principle (DIP)**:
   - ViewModels and Activities depend on abstract interfaces (`VolumeRepository`, `HapticsManager`) rather than concrete platform implementations.

---

## 5. End-to-End Execution Flow (Tile / Shortcut / Widget to Volume Slider)

When a user taps the Quick Settings tile, launcher shortcut, or home widget, modern Android background activity launch restrictions prevent background services from directly launching system dialogs. Buttonless solves this gracefully using a **Transparent Trampoline Activity pattern**.

### Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Trigger as QS Tile / Widget / Shortcut
    participant Trampoline as VolumeTriggerActivity
    participant Haptics as SystemHapticsManager
    participant Repo as SystemVolumeRepository
    participant OS as Android AudioSystem

    User->>Trigger: Taps Tile, Shortcut, or 1x1 Home Widget
    Trigger->>Haptics: performClick() (tactile confirmation)
    alt From Quick Settings Shade
        Trigger->>Trampoline: startActivityAndCollapse(pendingIntent)
    else From Widget or Shortcut
        Trigger->>Trampoline: startActivity(pendingIntent)
    end
    Trampoline->>Trampoline: disableWindowTransitions()
    Trampoline->>Repo: showVolumePanel()
    Repo->>OS: adjustSuggestedStreamVolume(ADJUST_SAME, DEFAULT, FLAG_SHOW_UI)
    OS-->>User: Native Floating Volume Panel appears on screen
    Trampoline->>Trampoline: finish() & disableWindowTransitions()
```

### Trampoline Activity Highlights
- **Invisible Theme**: Uses `@style/Theme.Buttonless.Transparent` (`android:windowBackground="@android:color/transparent"` and `android:windowIsTranslucent="true"`).
- **Disabled Transitions**: Overrides window transitions (`overrideActivityTransition` on Android 14+; `overridePendingTransition(0, 0)` on older versions) so no flicker occurs.
- **Manifest Attributes**: Configured with `android:excludeFromRecents="true"`, `android:noHistory="true"`, and `android:taskAffinity=""`, ensuring it never clutters the user's Recent Apps overview.

---

## 6. Codebase Component Directory

| Package / File | Role | Description |
| :--- | :--- | :--- |
| **`service/VolumeTileService.kt`** | Service | Quick Settings `TileService` handling dynamic volume percentage subtitle, adaptive icons (mute/down/up), tile state, haptic feedback, and notification panel collapse. |
| **`ui/VolumeTriggerActivity.kt`** | Trampoline View | Transparent, transient Activity launched by tile/widget/shortcut to invoke `volumeRepository.showVolumePanel()`, emit haptics, and exit in 0 milliseconds. |
| **`ui/MuteToggleActivity.kt`** | Trampoline View | Transparent, transient Activity launched by launcher shortcut to toggle media mute with toast feedback and tactile click. |
| **`widget/VolumeWidgetProvider.kt`** | Widget View | 1x1 Home Screen Widget providing instant access to the native volume slider with zero battery consumption. |
| **`data/model/AudioStreamType.kt`** | Domain Model | Enum encapsulating audio streams (`MEDIA`, `RING`, `NOTIFICATION`, `ALARM`) with string and drawable resources. |
| **`data/model/RingerMode.kt`** | Domain Model | Enum wrapping Android `AudioManager` ringer modes (`NORMAL`, `VIBRATE`, `SILENT`). |
| **`data/model/StreamUiModel.kt`** | UI Model | Presentation data class for individual stream volume levels, ranges, and mute states. |
| **`data/repository/VolumeRepository.kt`** | Domain Interface | Contract declaring volume panel triggers, multi-stream get/set/observe, ringer mode controls, and media mute toggle. |
| **`data/repository/SystemVolumeRepository.kt`** | Data Source | Concrete repository implementation using `AudioManager`. Implements real-time reactive Flow observation for volume and ringer modes. |
| **`haptics/HapticsManager.kt`** | Domain Interface | Abstraction for tactile haptic feedback (`performClick`, `performTick`, `performLimit`). |
| **`haptics/SystemHapticsManager.kt`** | Haptic Service | Concrete implementation supporting Android 12+ `VibratorManager` with legacy `Vibrator` fallback. |
| **`ui/viewmodel/MainViewModel.kt`** | Presentation | Exposes `StateFlow<MainUiState>`, manages multi-stream sliders, ringer modes, haptics toggle, and tile request events. |
| **`ui/viewmodel/MainUiState.kt`** | UI State Model | Immutable data class representing stream states, ringer mode, haptic toggle, and feedback messages. |
| **`ui/components/StreamVolumeSlider.kt`** | Compose View | Reusable stream volume slider with level indicators, icon, and mute toggle. |
| **`ui/components/RingerModeSelector.kt`** | Compose View | Material 3 FilterChip group for Normal, Vibrate, and Silent ringer modes. |
| **`MainActivity.kt`** | Dashboard View | Modern Jetpack Compose UI integrating multi-stream sliders, ringer mode selector, haptic feedback toggle, and setup guides. |
| **`ui/theme/*`** | Styling | Material Design 3 color palette, typography, and theme definitions. |

---

## 7. Real-Time Volume & Ringer Observation

The app actively tracks audio changes in real-time using coroutine `callbackFlow` pipelines:

```kotlin
override fun observeVolume(streamType: Int): Flow<Int> = callbackFlow {
    // 1. Emit current volume immediately
    trySend(getStreamVolume(streamType))

    // 2. Listen to Settings.System database changes
    val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            trySend(getStreamVolume(streamType))
        }
    }
    context.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, contentObserver)

    // 3. Register broadcast receiver for immediate hardware/system volume events
    val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            trySend(getStreamVolume(streamType))
        }
    }
    ContextCompat.registerReceiver(context, volumeReceiver, IntentFilter("android.media.VOLUME_CHANGED_ACTION"), ContextCompat.RECEIVER_EXPORTED)

    // 4. Safely clean up observers upon cancellation
    awaitClose {
        context.contentResolver.unregisterContentObserver(contentObserver)
        context.unregisterReceiver(volumeReceiver)
    }
}.distinctUntilChanged()
```

Ringer mode transitions are similarly observed via `AudioManager.RINGER_MODE_CHANGED_ACTION`, keeping the dashboard perfectly synchronized with system state, hardware accessories, and external Bluetooth devices.

---

## 8. Privacy, Permissions & Battery Optimization

- **Zero Invasive Permissions**: Unlike alternative apps that demand `SYSTEM_ALERT_WINDOW` (Draw over other apps), Accessibility Services (which can read screen contents), or notification listeners, Buttonless requires **no invasive permissions**.
- **System-Sanctioned Permissions**:
  - `android.permission.BIND_QUICK_SETTINGS_TILE`: Binds exclusively to the Quick Settings subsystem.
  - `android.permission.VIBRATE`: Standard normal permission for tactile haptic feedback.
- **Zero Idle Resource Drain**: Buttonless runs no background services, no persistent foreground notifications, and no periodic alarms. Memory is consumed only when the dashboard is open or during the millisecond a tile, widget, or shortcut is tapped.
- **Offline & Private**: The app makes zero network calls and stores no user telemetry.

---

## 9. Platform Compatibility

- **Minimum SDK**: Android 9.0 (API level 28 / Pie)
- **Target SDK**: Android 16 / Latest (API level 37)
- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose (Material 3) + Splash Screen API
- **Reactive Stack**: Kotlin Coroutines & Flow
