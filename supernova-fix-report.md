# Supernova Fork Fix Report

This report summarizes the implementation and verification of the 4 requested improvements for the Supernova launcher fork (base version v0.3.5, with Japanese localization).

---

## Item 1: Bug: Swipe-up over a widget sometimes does not open the app drawer
- **Root Cause & Design:**
  App widgets (hosted via `SupernovaWidgetHostView`) handle touch events internally (such as scrolling inside list/scroll views, or handling clicks and custom touch streams). Previously, `WidgetController.trackWidgetScroll` decided whether a widget claimed a touch gesture at `ACTION_DOWN`. However, many scrollable or interactive widget views (like stacks, flippers, or edge content) do not claim ownership until touch movement exceeds touch slop (`ACTION_MOVE`). Furthermore, widgets without explicit scrollable flags could consume vertical drag gestures that were intended as an upward flick to open the app drawer.
- **Files Changed:**
  - `app/src/main/java/com/supernova/launcher/ui/WidgetController.kt`
  - `app/src/main/java/com/supernova/launcher/widget/SupernovaWidgetHost.kt`
- **How it Works:**
  - Deferred widget touch claim evaluation until `ACTION_MOVE` exceeds touch slop.
  - Added `canScrollContentVertically` checks. If a user performs a clear upward flick (`dy < 0` and `-dy > abs(dx) * 1.2`) on a widget that cannot scroll further upward in that direction, the gesture is released from the widget and reaches the launcher's gesture detector / drawer opener.

---

## Item 2: Drawer "All" tab reorderable like other tabs
- **Root Cause & Design:**
  The app drawer tab bar pinned the "All" tab at the front and excluded it from the reorderable group tab list (`TabReorder`). Users requested ability to reorder the "All" tab alongside category group tabs and persist its relative position.
- **Files Changed:**
  - `app/src/main/java/com/supernova/launcher/data/LauncherPreferences.kt`
  - `app/src/main/java/com/supernova/launcher/data/Models.kt`
  - `app/src/main/java/com/supernova/launcher/data/Pref.kt`
  - `app/src/main/java/com/supernova/launcher/ui/DrawerController.kt`
  - `app/src/main/java/com/supernova/launcher/ui/LauncherViewModel.kt`
  - `app/src/main/java/com/supernova/launcher/ui/TabReorder.kt`
  - `app/src/main/java/com/supernova/launcher/ui/settings/groups/GroupListBuilder.kt`
  - `app/src/main/java/com/supernova/launcher/ui/settings/groups/GroupListRow.kt`
  - `app/src/main/java/com/supernova/launcher/ui/settings/preview/SettingsPreviewView.kt`
- **How it Works:**
  - Introduced `drawerAllTabIndex` preference (`Pref.drawerAllTabIndex`) to persist the index of the "All" tab among reorderable tabs.
  - Updated `TabReorder` and `DrawerController` tab building logic to treat `null` (representing the "All" tab) as a reorderable entry alongside `DrawerGroup` items.
  - Updated settings preview and group list representations to reflect the reordered position of the "All" tab.

---

## Item 3: Drag an app into a folder inside the app drawer
- **Root Cause & Design:**
  In the app drawer, long-press dragging an app previously only supported dropping onto workspace drop zones or home screen targets, ignoring folder items present within the drawer list.
- **Files Changed:**
  - `app/src/main/java/com/supernova/launcher/LauncherActivity.kt`
  - `app/src/main/java/com/supernova/launcher/ui/AppDrawerAdapter.kt`
  - `app/src/main/java/com/supernova/launcher/ui/DrawerController.kt`
  - `app/src/main/java/com/supernova/launcher/ui/LiveDragController.kt`
  - `app/src/main/res/values/ids.xml`
- **How it Works:**
  - Tagged drawer folder entries in `AppDrawerAdapter` with `R.id.tag_drawer_folder`.
  - Added folder hit-testing in `DrawerController` (`folderTargetAt`) and maintained drawer openness during in-drawer drags (`drawerKeptForDrag`).
  - Added visual highlight feedback on target folders during hover and committed app addition to the folder group via `addAppToDrawerFolder` upon release.

---

## Item 4: Configurable search default
- **Root Cause & Design:**
  The search overlay action when pressing Enter/search supported opening top hits, web searches, or the first app. To provide more user control over search defaults (configurable search default action), a dedicated setting was added in the Search settings section.
- **Files Changed:**
  - `app/src/main/java/com/supernova/launcher/data/SettingEnums.kt` (`SearchDefaultAction` enum extended with `PLAY_STORE`)
  - `app/src/main/java/com/supernova/launcher/ui/SearchController.kt`
  - `app/src/main/java/com/supernova/launcher/ui/settings/SettingsCatalogue.kt`
  - `app/src/main/res/values/strings.xml`
  - `app/src/main/res/values-ja/strings.xml`
- **Settings Location:**
  - Settings -> Search -> Search window group -> Default search key action (`search_default_action`), offering options: Open top hit, Web search, Open first app, and Search Google Play (`search_default_play_store`).
- **How it Works:**
  - `SearchDefaultAction` preference is persisted via `Pref.searchDefaultAction`.
  - When the user presses the search/Enter key in the search overlay, `SearchController.onSearchAction` inspects the configured default action and routes the query accordingly.

---

## Verification Results
- **Lint:** `./gradlew :app:lintDebug` -> `BUILD SUCCESSFUL` (0 new errors/warnings).
- **Release Build:** `./gradlew :app:assembleRelease` -> `BUILD SUCCESSFUL`.
- **Unit Tests:** `./gradlew :app:testDebugUnitTest` -> `BUILD SUCCESSFUL`.
- **Status:** All requested features implemented, verified, and committed.
