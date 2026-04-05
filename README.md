# Link Strip

**Link Strip** is a lightweight Android utility designed to clean tracking parameters from URLs before you share them. It helps protect your privacy and keeps your shared links clean and concise.

## Features

-   **Automatic Cleaning**: Strips common tracking parameters like `utm_source`, `fbclid`, `gclid`, `igshid`, and more by default.
-   **System Share Integration**: Appears in the Android system share menu as **"Strip & Share"**. Share any text containing a link to Link Strip to clean it instantly.
-   **Auto-Share Mode**: When enabled, the app will automatically re-open the share dialog with the cleaned link immediately after stripping, minimizing interruptions.
-   **Aggressive Mode**: Optionally strip *all* query parameters except for those you've explicitly whitelisted (e.g., keeping `v` for YouTube or `id` for specific stores).
-   **Custom Whitelist**: Easily manage a list of parameters that should never be removed.
-   **Dark Mode Only**: A sleek, modern interface designed exclusively for dark mode.
-   **Privacy Focused**: Processes everything locally on your device. No data is sent to external servers.

## How to Use

1.  Find a link you want to share in any app (Browser, Twitter, Instagram, etc.).
2.  Tap the **Share** button.
3.  Select **Strip & Share** from the list of apps.
4.  Link Strip will process the link:
    -   If **Auto-share** is on: The system share dialog will pop up again with the clean link.
    -   If **Auto-share** is off: You can review the original and cleaned links, adjust settings, and then tap **Share Cleaned Link**.

## Screenshots

![Link Strip](screenshots/Link%20Strip.png)

## Installation

1.  Clone this repository.
2.  Open the project in **Android Studio**.
3.  Build and run the app on your Android device (Minimum SDK 24).

## Configuration

The app includes a default list of trackers and a starting whitelist for common functional parameters (`v`, `id`, `q`). You can customize these directly within the app's settings.

---

**Link Strip** - Keep your links clean and your sharing private.