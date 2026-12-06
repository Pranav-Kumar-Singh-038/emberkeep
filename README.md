# Emberkeep

Emberkeep is a simple, private task and habit tracker for Android. Create habits, dailies, to-dos and rewards, and view your upcoming repeating tasks in the built-in calendar. Everything is stored locally on your device, with no accounts, social features or ads.

## Features

- Habits, dailies, to-dos and rewards
- Calendar view of upcoming scheduled tasks, filterable by daily, weekly, monthly and yearly
- Light and dark themes, multiple color themes and languages
- Daily reminder notifications
- Fully offline; your data stays on your device

## Setup

1. Clone the repository:
   ```sh
   git clone https://github.com/Pranav-Kumar-Singh-038/emberkeep.git
   cd emberkeep
   ```
2. Copy the example config files:
   ```sh
   cp habitica.properties.example habitica.properties
   cp habitica.resources.example habitica.resources
   ```
3. Open the project in Android Studio, let Gradle sync, then run the `app` configuration.
   To build from the command line:
   ```sh
   ./gradlew :Habitica:assembleProdDebug
   ```

The app is fully offline and does not require a server account.
