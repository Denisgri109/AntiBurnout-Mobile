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

## Running it

Open the project in a recent Android Studio (it uses AGP 9 and Kotlin 2.2) and let Gradle sync.
Then run `app` on an emulator or a phone with Android 8.0 (API 26) or newer. It needs internet for
the desk data and the break photos. On a tablet emulator the bottom bar turns into a side rail.

To run the tests:

- Local tests: right-click `app/src/test` and pick *Run 'Tests in ...'*, or run
  `./gradlew testDebugUnitTest`.
- The Room test needs an emulator running. Run `app/src/androidTest`, or
  `./gradlew connectedDebugAndroidTest`.

## Course topics

| Topic | Where it is in the app |
| --- | --- |
| Composables, state and previews | Every screen in `ui/` has a `@Preview` |
| Logging and the activity lifecycle | `MainActivity` logs each lifecycle callback, and the Sessions and Breaks ViewModels log what they load |
| Lists and cards | `LazyColumn` in Sessions and Journal, `LazyVerticalGrid` in Breaks, a `LazyRow` of filter chips |
| Material Design 3 | Our own green colours in light and dark mode, text styles, shapes, top bar, bottom bar and rail, cards, chips, sliders, a switch and a floating button |
| Animation | `animateContentSize` on session cards, `animateFloatAsState` on the break timer, `Animatable` on the Home ring, `AnimatedVisibility` when a break ends |
| Architecture | ViewModels with UI state, `StateFlow`, repositories and a hand-made `AppContainer` |
| Navigation | `NavHost` with enum routes, one route with an argument (`SessionDetail/{sessionId}`), and tabs that remember their state |
| Coroutines | Network calls in `viewModelScope`, and the break timer counting down with `delay` |
| Retrofit | `AntiBurnoutApiService` with kotlinx.serialization |
| Coil | Break photos with `AsyncImage`, a placeholder and an error image |
| Screen sizes | Window size classes pick the bottom bar or the rail, and the Breaks grid fits more columns on wide screens |
| Room | The check-in journal (`CheckIn`, `CheckInDao`, `AntiBurnoutDatabase`) |
| DataStore | Settings saved with Preferences DataStore |
| Testing | 24 local tests (ViewModels with fakes, plain functions and the mock JSON) and 2 Room tests that run on a device |

## What's in the app

### Setup and theme (Denis)

- A Jetpack Compose project with Material 3, already set up for Navigation, Retrofit, Coil, Room
  and DataStore.
- Our own calm green colours for light and dark mode, with our own text styles and rounded shapes.
- `Session`, `Alert` and `BreakIdea` data classes. `@SerialName` matches them up with the field
  names in the JSON.

### Navigation and screen sizes (Roman)

- A `NavHost` with a route for each screen. The top bar shows the screen's title, a back arrow on
  inner screens and a settings button.
- Phones get a bottom bar. Tablets, and phones turned sideways, get a rail down the side instead.
  The window size class decides which one, like in the Reply codelab.
- Every tab remembers where you were when you switch away and come back.
- `MainActivity` logs every lifecycle callback, from `onCreate` to `onDestroy`, under the tag
  `MainActivity` (like the Dessert Clicker codelab).

### Desk sessions from the internet (Denis)

- `AntiBurnoutApiService` uses Retrofit to download `sessions.json`, and kotlinx.serialization turns
  it into our data classes (same idea as the Mars Photos and Amphibians codelabs).
- `AppContainer` and `AntiBurnoutApplication` make one shared repository for the whole app. This is
  manual dependency injection.
- `SessionsViewModel` has a `SessionsUiState` that's either Loading, Success or Error. It logs what
  it loaded, or why it failed.
- The Sessions screen is a `LazyColumn` of cards grouped by day. Each card shows the times, how long
  you were at the desk, a presence bar and how many alerts there were. With no internet you get a
  Retry screen.
- Tests: `SessionsViewModelTest` uses a fake repository, and `MockDataTest` checks the JSON still
  fits our data classes.

### Break ideas and the break timer (Roman)

- `breaks.json` comes down through the same Retrofit service, into a `BreaksRepository`.
- The Breaks screen is a `LazyVerticalGrid` that fits two columns on a phone and more on a tablet.
  Each photo loads with Coil's `AsyncImage`. You see a placeholder while it loads and a
  broken-image icon if it fails (Mars Photos and Amphibians codelabs again).
- The chips at the top filter the ideas to Stretch, Eyes, Breathe or Move.
- Tap a card to open the break timer. `BreakTimer` counts down with a coroutine and `delay`, a lot
  like `RaceParticipant` in the Race Tracker codelab. The ring around the clock is animated with
  `animateFloatAsState`, and a message fades in when the break is over.
- The timer lives in `BreaksViewModel`, so it doesn't stop when you turn the phone.
- Tests: `BreakTimerTest` checks start, finish, pause and reset using virtual time.
  `BreaksViewModelTest` checks loading, errors, the filter and the timer.

### Check-in journal with Room (Denis)

- After working you can log a quick check-in: a mood face, energy and stress from 1 to 5, and a
  note if you want one.
- Check-ins are saved on the phone in a Room database (`CheckIn` entity, `CheckInDao`,
  `AntiBurnoutDatabase`), so they're still there after you close the app.
- `OfflineCheckInsRepository` goes into the `AppContainer`, which now gets the app's `Context` so it
  can open the database.
- `JournalViewModel` turns the DAO's `Flow` into a `StateFlow` with `stateIn`, so the list updates
  on its own when you add or delete a check-in (like the Inventory codelab).
- The Journal screen is a `LazyColumn` of cards with a + button for a new check-in and a bin icon to
  delete one.
- Tests: `JournalViewModelTest` runs locally with a fake repository. `CheckInDaoTest` runs on an
  emulator using an in-memory database.

### Settings and the day planner (Roman)

- Settings (the gear in the top bar) saves your name, focus length, break length, daily desk limit
  and dark mode using Preferences DataStore, like the Dessert Release codelab.
  `UserPreferencesRepository` gives them back as one `Flow<UserPreferences>`.
- Dark mode changes the whole app right away, because `MainActivity` reads the setting before it
  picks the theme.
- The Planner is our take on the Tip Time codelab. You type how many hours you want to work and it
  tells you how many focus sessions and breaks that works out to, and roughly when you'll finish.
  If that's more than your daily limit, you get a warning in red.
- `planDay()` is a plain function, so `DayPlanTest` can test it the same way Tip Time tests
  `calculateTip()`.
- The "Coming soon" placeholder is gone, since every tab has a real screen now.

### Session details and burnout risk (Denis)

- Every day in the Sessions list now has a burnout risk label: Low, Medium or High.
- The score is out of 100 and comes from three things: how long you sat compared with your daily
  limit, how many desk alerts you ignored, and how far your longest sitting went past an hour.
  `burnoutScore()` is a plain function, so `BurnoutRiskTest` can check it without an emulator.
- Session cards open and close with an arrow to show their alerts (time, type, and whether you took
  the break). `animateContentSize` makes the card grow smoothly, like the Woof codelab.
- Tapping a card opens a details screen. The session id is passed as a navigation argument
  (`SessionDetail/{sessionId}`), the way the Navigation codelab passes data between screens.

### Home dashboard and polish (Denis)

- Home says hi using the name from Settings ("Good morning, Denis"). `greetingFor()` picks the
  greeting from the hour, and `GreetingTest` checks it.
- A ring fills up to show the latest day's desk time against your daily limit, using `Animatable`,
  with that day's burnout risk next to it.
- Your last journal check-in is shown underneath, plus buttons to take a break or add a check-in.
- A new app icon in our green.
- Two small fixes from testing on the emulator: inner screens like the break timer keep their tab
  lit up in the bottom bar, and the clock and icons at the top of the phone follow our dark mode
  switch.

## Who did what

| Commit | Who | What |
| --- | --- | --- |
| 1 | Denis | Project setup, theme and mock UDP data |
| 2 | Roman | Navigation with a bottom bar and tablet rail |
| 3 | Denis | Desk sessions from the mock API with Retrofit |
| 4 | Roman | Break ideas with Coil photos and a break timer |
| 5 | Denis | Check-in journal saved with Room |
| 6 | Roman | Settings with DataStore and the day planner |
| 7 | Denis | Session details, expanding cards and burnout risk |
| 8 | Denis | Home dashboard and final polish |

## Built with

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel and StateFlow, Retrofit with
kotlinx.serialization, Coil, Room and DataStore.
