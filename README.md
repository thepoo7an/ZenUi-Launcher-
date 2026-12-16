# ZenUI Launcher

A serene, distraction-free React + TypeScript launcher application rewritten from the Android Jetpack Compose codebase (`thepoo7an/ZenUi-Launcher-`).

## Features

- **Two-Page Home Workspace**:
  - **System Hub (Page 0)**: ASUS System Performance Mode selector (Zen Balanced, Dynamic Turbo, Super Saver), RAM/Storage/Battery telemetry, Quick Optimize, Focus status card, and Quick Memo & Focus card.
  - **Desktop (Page 1)**: Dynamic Zen Clock widget (Editorial Serif, Swiss Minimal, Studio Mono; long-press or right-click to cycle), desktop folders & pinned apps, quick-search pill, bottom dock, and double-tap gesture actions.
- **All Apps Drawer & Smart Search**:
  - Live app search with inline math expression evaluation (`24*7+10`), quick-jump Settings shortcuts, category filter chips, grid / A–Z list toggle, and an interactive A–Z scrubber.
- **Mindful Focus & 4-7-8 Breathing**:
  - Focus timer presets (5m, 15m, 25m, 45m), start/pause/reset controls, and a guided 4-7-8 breathing visualizer.
  - Per-app **Mindful Pause (5s)** gate with daily intention reminder before launching selected apps.
- **ASUS Control Center, Edge Tool & Lock Screen**:
  - Pull-down / header-triggered Control Center with Wi-Fi, Mobile Data, Bluetooth, Airplane, Flashlight, Ringer, Theme, Auto-Rotate, System Mode, Brightness & Volume sliders, and Quick Appearance Studio.
  - Floating **ASUS Edge Tool** drawer with pinned mini-apps and built-in **Mini Calculator**.
  - **iOS Liquid Glass Lock Screen** with swipe/tap unlock and **Night StandBy Desk Mode** (with optional red night tint).
  - Keyboard-accessible **Volume HUD** (`ArrowUp` / `ArrowDown` outside text fields).
- **Dynamic Monet & Zen Styling**:
  - Wallpaper Monet color extraction, curated Zen accent palettes, 4 icon shapes, 4 icon pack styles, 5 wallpapers, custom app labels, folders CRUD, and `localStorage` persistence.

## Browser Adaptations

- **App Catalog**: Curated 22-app workspace stored in client state replaces Android `PackageManager`; opening **Settings** navigates to ZenUI Style & System Settings while other apps open an interactive launch preview modal.
- **System Controls**: Battery, network status, device memory, and storage estimates use Web APIs (`navigator.getBattery`, `navigator.onLine`, `navigator.deviceMemory`, `navigator.storage.estimate`) with responsive fallbacks. Brightness and Flashlight adjust visual screen filters and overlays inside the web viewport.
- **Gestures & Persistence**: Long-press or right-click opens app actions and clock-style switching; preferences persist in `localStorage`.

## Scripts

- `npm run dev` — Start development server on port 3000
- `npm run build` — Type-check and build production bundle
- `npm run lint` — Run ESLint
