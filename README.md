<p align="center">
  <img src="docs/icon.png" width="128" alt="Doomsday Trainer icon">
</p>

<h1 align="center">Doomsday Trainer</h1>

<p align="center">
  An Android app for practising John Conway's <b>Doomsday algorithm</b>:<br>
  work out the day of the week for any date, in your head.
</p>

---

## What it does

The app shows you a random date. You work out the weekday and tap it, and the app keeps track of how fast and how accurate you are.

- **Random dates** from a year range you choose. There are presets for 1900–2099, 2000–2099, 1800–2199 and 1600–2999, or you can enter any range from 1583 to 9999.
- **A timer** that runs from the moment a date appears until you answer.
- **Statistics**: average answer time, number correct and wrong, current streak and best streak. They're saved between sessions and you can reset them at any time.
- **Step-by-step explanations**: tap *How is this calculated?* to see the full working for the date on screen, from the century anchor to the final weekday. If you open it before answering, the round doesn't count toward your stats.
- **Numbered weekday buttons** (Sun = 0 … Sat = 6), matching the numbers you use in the calculation.

## The method

The app teaches the Doomsday algorithm with the "twelves" method for the year offset:

1. **Century anchor.** The anchors repeat every 400 years: 1600s Tuesday, 1700s Sunday, 1800s Friday, 1900s Wednesday.
2. **Year offset.** Take the last two digits of the year, *yy*.
   *a* = *yy* ÷ 12, *b* = the remainder, *c* = *b* ÷ 4. The offset is *a* + *b* + *c*.
3. **The year's doomsday** = anchor + offset, mod 7.
4. **A doomsday date in the month.** These dates always share the year's doomsday weekday:
   | Month | Date | Memory aid |
   |---|---|---|
   | January | 3rd (4th in leap years) | |
   | February | last day (28th or 29th) | |
   | March | 14th | Pi Day, 3/14 |
   | April, June, August, October, December | 4/4, 6/6, 8/8, 10/10, 12/12 | even months: the doubles |
   | May, September | 5/9, 9/5 | "I work 9-to-5 at 7-Eleven" |
   | July, November | 7/11, 11/7 | "I work 9-to-5 at 7-Eleven" |
5. **Count from there** to your date, mod 7, and add the result to the doomsday.

**Example: 18 December 2026.** The 2000s anchor is Tuesday (2). For 26: *a* = 2, *b* = 2, *c* = 0, so the offset is 4. The doomsday is 2 + 4 = 6, a **Saturday**. The December doomsday is 12/12. 18 − 12 = 6, and Saturday + 6 = **Friday**.

## Building and running

The app is written in Kotlin with Jetpack Compose. It needs Android 8.0 (API 26) or newer.

1. Clone the repository and open the folder in **Android Studio** (*File → Open*).
2. Let Gradle sync. If Android Studio reports a missing SDK platform, install **Android API 37** from *Tools → SDK Manager*.
3. Choose an emulator or a connected phone and press **Run**.

From the command line:

```bash
./gradlew assembleDebug   # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew test            # runs the unit tests
```

## Project layout

```
app/src/main/java/com/doomsday/trainer/
├── Doomsday.kt            # the algorithm and the step-by-step explanation
├── TrainerViewModel.kt    # rounds, timer and saved statistics
├── MainActivity.kt
└── ui/                    # Compose screens: trainer, explanation sheet, year-range dialog
```
