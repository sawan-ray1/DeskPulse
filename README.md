<div align="center">

<img src="app/src/main/res/drawable-nodpi/ex_eye_gaze.jpg" alt="DeskPulse IT Wellness Companion" width="100%" style="max-height: 280px; object-fit: cover; border-radius: 16px;" />

# DeskPulse

### Evidence-Based Microbreak, Hydration & Posture Companion for IT Engineers

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-1B6B50?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Min_SDK-26_(Android_8.0%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=black)](https://developer.android.com/)
[![Offline First](https://img.shields.io/badge/Privacy-100%25_On--Device-196E8D?style=for-the-badge)](#)

*Built for software engineers, DevOps, and remote IT professionals sitting 9–10 hours a day — combining verified clinical ergonomics with a calm, user-controlled habit loop.*

</div>

---

## Why DeskPulse? (The 9–10 Hour WFH Reality)

Long, uninterrupted coding and debugging blocks (6–7 hours straight) quietly trigger four compounding health issues. Instead of unrealistic gym routines that break workday flow, **DeskPulse** translates peer-reviewed medical guidance into **2-minute microbreaks every 30 minutes** (plus a **5-minute metabolic reset every 90 minutes**):

| IT Lifestyle Symptom | Clinical Root Cause | DeskPulse Protocol | Verified Medical Source |
| :--- | :--- | :--- | :--- |
| **Blurry Eyes & Strain** | Screen focus cuts normal blinking (~15/min) by **50%+**, evaporating tears and locking ciliary muscles. | **20-20-20 Far Gaze + 10 Slow Blinks** (20s) + closed-eye cool compress guidance *(never blasting open eyes with tap water)*. | [American Academy of Ophthalmology (AAO)](https://www.aao.org/) |
| **Weight Gain & Fatigue** | Continuous sitting ($\le 1.5$ METs) suppresses *lipoprotein lipase* (fat-clearing enzyme) and spikes post-meal blood glucose. | **2-min stand/stretch every 30m** + **5-min indoor walk every 3rd break** (shown to cut post-meal blood sugar spikes by **~58%**). | Columbia Univ. (Dr. Keith Diaz) & [WHO](https://www.who.int/) |
| **Lower & Upper Back Pain** | Static lumbar flexion and keyboard hunch compress discs and tighten pectoral muscles. | **35–40s Desk Resets**: Seated Lower-Back Twist, Chest & Scapular Opener, Desk-Edge Spine Decompression. | [Mayo Clinic](https://www.mayoclinic.org/) & [NHS](https://www.nhs.uk/) |
| **Knee & Leg Stiffness** | 90°+ knee bend + deep seat edges compress popliteal veins behind the knee, stalling venous return. | **45–50s Lower-Body Pumps**: Calf Raises/Ankle Pumps, Seated Knee Extensions, Standing Quad Stretch, Sit-to-Stand + 2-finger seat check. | [NHS Physiotherapy Guidance](https://www.nhs.uk/) |

### The Work-Life Balance Math (Default 9-Hour Shift)
- **Sprint Cadence**: `30 min` focused coding + `1-tap 15 min Meeting Snooze` for live calls/incidents.
- **Break Cadence**: `18` daily microbreaks (`2 min` standard, `5 min` every 3rd break) = **~45+ minutes** of zero-gym NEAT movement.
- **Steady Hydration**: `2,400 ml ÷ 18 breaks` ≈ **133–150 ml sipped per break** — full hydration without chugging or constant interruptions.

---

## Visual Walkthrough

<div align="center">
<table>
  <tr>
    <td align="center" width="20%">
      <strong>Today Cockpit</strong><br/>
      <img src="docs/screenshots/01_dashboard.png" width="170" alt="Dashboard Cockpit" />
    </td>
    <td align="center" width="20%">
      <strong>Guided Break</strong><br/>
      <img src="docs/screenshots/02_guided_break.png" width="170" alt="User-Controlled Guided Break" />
    </td>
    <td align="center" width="20%">
      <strong>Relief & Ergonomics</strong><br/>
      <img src="docs/screenshots/03_relief_library.png" width="170" alt="Relief Library & Desk Audit" />
    </td>
    <td align="center" width="20%">
      <strong>Weekly Progress</strong><br/>
      <img src="docs/screenshots/04_stats.png" width="170" alt="Stats & Streaks" />
    </td>
    <td align="center" width="20%">
      <strong>Rules, Themes & Tones</strong><br/>
      <img src="docs/screenshots/05_rules.png" width="170" alt="Rules Themes & Tones" />
    </td>
  </tr>
</table>
</div>

---

## Key Features

- **User-Controlled Guided Break Engine** — Tapping **Break Now** opens in a calm **`READY`** state so you can read the steps, match the real-person pose photo, or **Switch Stretch** before starting the timer. Hydration has zero countdown pressure.
- **11 Real-Person Exercise Photographs** — Static, crisp `4:3` home-office reference photos (`res/drawable-nodpi/ex_*.jpg`) with zero distracting animations.
- **6 Synthesized Musical Timer Tones** — Pure PCM `AudioTrack` chimes (`Zen Singing Bowl`, `Crystal Bell`, `Ascending Chime`, `Soft Woodblock`, `Gentle Double Pulse`, `Calm Harp`) with instant tap-to-preview.
- **3 Signature Studio Themes** — Switch live between **Botanical Linen** (warm cream & forest sage), **Espresso Copper** (warm dark roast & copper gold), and **Nordic Mist** (crisp sky & cobalt blue).
- **Interactive 5-Point Ergonomic Desk Audit** — Verify monitor height, 20–28" eye distance, 2-finger behind-knee clearance, lumbar curve, and elbow angles.
- **Gamified Habit Loop & Analytics** — Live Wellness Score (`0–100%`), glucose-spike protection estimate, NEAT calorie burn, 7-day Canvas bar chart, daily 1–5 comfort check-ins, XP levels, streaks, and 6 achievement badges.
- **Reliable Background Reminders** — `AlarmManager` + `BOOT_COMPLETED` receiver + Android 13+ notification channel with direct **Start Guided Break** action.

---

## Architecture

```mermaid
flowchart LR
    UI["Jetpack Compose UI<br/>(Dashboard · GuidedBreak · Relief · Stats · Rules)"] --> VM["DeskPulseViewModel<br/>(StateFlow · Sprint & Break Engine)"]
    VM --> CALC["WellnessCalculator<br/>(Score · Sip Math · Glucose Shield · Stretch Rotation)"]
    VM --> REPO["WellnessRepository<br/>(SharedPreferences + JSON History)"]
    VM --> AUDIO["TonePlayer<br/>(44.1kHz PCM AudioTrack Synthesizer)"]
    VM --> NOTIF["NotificationHelper & Receivers<br/>(AlarmManager · BootReceiver)"]
```

### Project Structure
```text
app/src/main/java/com/deskpulse/wellness/
├── MainActivity.kt                    # Edge-to-edge host, floating pill nav bar & theme switcher
├── audio/TonePlayer.kt                # Real-time PCM chime synthesizer (6 tones)
├── data/WellnessRepository.kt         # On-device JSON persistence & 60-day history
├── model/
│   ├── WellnessModels.kt              # Domain models, TimerTone, UserSettings, DailyStats
│   ├── WellnessCatalog.kt             # Verified AAO / Mayo / NHS / Columbia exercise catalog
│   └── WellnessCalculator.kt          # Hydration math, Wellness Score, badges & stretch rotation
├── notification/
│   ├── NotificationHelper.kt          # Channel setup & AlarmManager scheduling
│   ├── BreakReminderReceiver.kt       # Plays chosen tone & shows break notification
│   └── BootReceiver.kt                # Restores pending alarms after device reboot
├── ui/
│   ├── theme/Theme.kt                 # Botanical Linen, Espresso Copper & Nordic Mist palettes
│   ├── components/PremiumComponents.kt# GlassCard, GlowingProgressRing & ExercisePhoto
│   └── screens/                       # Dashboard, GuidedBreakOverlay, ReliefLibrary, Progress, Settings
└── viewmodel/DeskPulseViewModel.kt    # Reactive timers, comfort check-ins & audio/haptic feedback
```

---

## Build & Run

### Prerequisites
- JDK 17–25 (tested with Android Studio JBR / OpenJDK 25)
- Android SDK (`compileSdk 36`, `minSdk 26`)

### Compile & Run Unit Tests
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Test on Laptop with BlueStacks
1. Enable **Android Debug Bridge (ADB)** in BlueStacks (`Settings -> Advanced`).
2. Run the included helper script:
   ```powershell
   .\run_in_bluestacks.ps1
   ```

---

<div align="center">
  <sub>Built with Kotlin & Jetpack Compose • Created by <a href="https://github.com/sawan-ray1">@sawan-ray1</a></sub>
</div>

