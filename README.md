# AntiBurnout Companion

This is our Android app for the CA3 Mobile Integration project. We're Denis and Roman, and we built
it with Kotlin and Jetpack Compose.

It's the phone side of our UDP project, AntiBurnout. That's a desk with pressure and motion sensors
that keeps track of how long you've been sitting and working, and reminds you to take breaks. The
app shows you what the desk recorded, gives you break ideas, lets you keep a little mood journal and
helps you plan your work day.

## Where the data comes from

The app doesn't talk to the real Raspberry Pi or our FastAPI server. Instead there's a `mock-api/`
folder in this repo with JSON files that look exactly like our UDP database:

- `mock-api/sessions.json` is a week of desk sessions and the alerts from each one. It matches our
  `session` and `alert` tables.
- `mock-api/breaks.json` is a list of break ideas, each with a category, a length and a photo. This
  one is new for the app.

The app downloads these files from GitHub. If we want it to use the real server one day, we only
have to change one web address.

## What's in the app

### Setup and theme (Denis)

- A Jetpack Compose project with Material 3, already set up for Navigation, Retrofit, Coil, Room
  and DataStore.
- Our own calm green colours for light and dark mode, with our own text styles and rounded shapes.
- `Session`, `Alert` and `BreakIdea` data classes. `@SerialName` matches them up with the field
  names in the JSON.

## Built with

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel and StateFlow, Retrofit with
kotlinx.serialization, Coil, Room and DataStore.
