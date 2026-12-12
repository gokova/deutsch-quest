# Design System (Soft & Modern)

This document outlines the visual guidelines, design tokens, component specifications, and rules for building UI with Compose Multiplatform. All UI components, screens, and additions should adhere to these principles across Android and iOS.

---

## 1. Core Philosophy

The application follows a **"Soft & Modern"** aesthetic. The goal is to create a calming, friendly, and approachable user experience:
*   **Accessible Color Harmony:** A vibrant, accessible primary blue paired with soft pastel tonal containers.
*   **Organic Shapes:** Friendly, rounded geometry (`8.dp` to `32.dp`) avoiding harsh rectangular edges.
*   **Tonal Depth Over Drop Shadows:** Clean surfaces separated by subtle background-to-surface tonal shifts rather than harsh drop shadows.
*   **Accessibility First:** High contrast (WCAG AA compliant, >= 4.5:1 for body text) paired with minimum `48.dp` interactive touch targets.
*   **Responsive Layouts:** Designed to adapt cleanly across phone portrait, phone landscape, and tablet widths.

---

## 2. Guidelines for AI Agents & Developers ("Theme-First Rule")

### Rule 1: Single Source of Truth (`:core:ui`)
All design system tokens, color palettes, typography hierarchies, shape definitions, spacing tokens, and reusable foundational components reside exclusively in the `:core:ui` module (`com.gokova.deutschquest.core.ui.theme`).
*   **Do not** create app-local or feature-local theme overrides or duplicate `Theme.kt` / `Color.kt` files.
*   **Do not** define platform-specific hardcoded color resources for Compose screens.

### Rule 2: No Ad-Hoc / In-Place Theming
*   **Never hardcode raw colors:** Do not use `Color(0xFF...)` or `Color.Blue` directly inside feature composables. Always reference `MaterialTheme.colorScheme.*`.
*   **Never use arbitrary dimensions:** Do not use random paddings like `Modifier.padding(13.dp)`. Use the spacing tokens from `MaterialTheme.spacing` (e.g., `MaterialTheme.spacing.medium`).

### Rule 3: Workflow for New Widgets
When building a new widget or component for which no explicit component style currently exists:
1.  **Do NOT do in-place styling** by guessing hex colors or arbitrary paddings inside the screen file.
2.  **Inspect the Design System:** Check if existing semantic roles (`primaryContainer`, `secondaryContainer`, `surfaceContainer`, `MaterialTheme.shapes`, `MaterialTheme.spacing`) fit the widget.
3.  **Validate Accessibility:** Ensure the new component meets WCAG AA contrast (>= 4.5:1) and minimum `48.dp` interactive touch targets.
4.  **Preview Coverage:** Annotate every new reusable component or screen with `@StandardPreviews` or multiplatform `@Preview`.

---

## 3. Design Tokens

### 3.1 Colors
*   **Primary:** `md_theme_light_primary` (#2065C0) / `md_theme_dark_primary` (#82B1FF)
*   **Primary Container:** `md_theme_light_primaryContainer` (#D8E6FF) / `md_theme_dark_primaryContainer` (#00458E)
*   **Background:** `md_theme_light_background` (#F8F9FA) / `md_theme_dark_background` (#191C20)
*   **Surface:** `md_theme_light_surface` (#FFFFFF) / `md_theme_dark_surface` (#191C20)

### 3.2 Spacing Tokens (`MaterialTheme.spacing`)
*   `none = 0.dp`
*   `micro = 2.dp`
*   `extraSmall = 4.dp`
*   `small = 8.dp`
*   `iconSmall = 12.dp`
*   `medium = 16.dp`
*   `large = 24.dp`
*   `extraLarge = 32.dp`
*   `extraExtraLarge = 48.dp`
*   `screenHorizontal = 24.dp`
*   `minTouchTarget = 48.dp`

### 3.3 Shape Tokens (`MaterialTheme.shapes`)
*   `extraSmall`: 4.dp (tags, chips, indicators)
*   `small`: 8.dp (badges, small action buttons)
*   `medium`: 16.dp (cards, content containers)
*   `large`: 24.dp (primary buttons, hero cards)
*   `extraLarge`: 32.dp (dialogs, bottom sheets, modal surfaces)
