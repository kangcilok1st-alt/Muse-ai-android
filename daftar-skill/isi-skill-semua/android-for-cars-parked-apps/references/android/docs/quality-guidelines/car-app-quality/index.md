# Car app quality guidelines

Quality checklists and tests for apps on Android Auto and Android Automotive
OS. Complete the applicable items while designing and developing, and filter
by your app's category — many requirements apply only to specific categories.
The tiers below decide which guidelines an app must meet for Google Play.
This copy is curated for the parked-app categories (Video, Games, Browsers);
driving-category criteria and the dated change history are in the detail
files at the end. Source:
https://developer.android.com/docs/quality-guidelines/car-app-quality

**September 2026 update:** the Games category is generally available and can
publish to all Google Play track types.

## Test your app

Test against the applicable criteria before submitting to Google Play, on
each platform users can reach the app through:

- **Android Automotive OS:** the
  [Android Emulator](https://developer.android.com/studio/run/emulator) —
  [test using the Automotive OS emulator](https://developer.android.com/training/cars/testing/emulator).
- **Android Auto:** the Desktop Head Unit (DHU) —
  [test using the DHU](https://developer.android.com/training/cars/testing/dhu).

## App categories

Select your categories to filter the guidelines. Platform support:

| Category | Android Auto | Android Automotive OS |
|---|---|---|
| Media | ✔ | ✔ |
| Media (templated) labs | ✔ | ✔ |
| Communication - messaging notifications | ✔ | |
| Communication - templated messaging labs | ✔ | |
| Communication - calling labs | ✔ | |
| Navigation | ✔ | ✔ |
| Point of Interest (POI) | ✔ | ✔ |
| Internet of Things (IOT) | ✔ | ✔ |
| Weather | ✔ | ✔ |
| Video | | ✔ |
| Games | ✔ | ✔ |
| Browsers labs | | ✔ |

See [Supported app categories](https://developer.android.com/training/cars#supported-app-categories).

## Car quality tiers

Tiers are cumulative: a *Car differentiated* app must also meet the
applicable *Car optimized* and *Car ready* requirements. Each tier also pulls
in relevant [Adaptive app quality guidelines](https://developer.android.com/docs/quality-guidelines/large-screen-app-quality)
for the activities the app implements; the large-screen items that are tier
requirements only for [parked apps](https://developer.android.com/training/cars/parked)
are listed with each tier below.

- **Tier 3 - Car ready:** large-screen compatible and usable while parked,
  with no car-optimized features required. Parked categories must meet all
  Tier 3 requirements for Google Play. Through the
  [Car ready mobile apps program](https://developer.android.com/training/cars/car-ready-mobile-apps),
  qualifying mobile apps can be made downloadable on Android Automotive OS
  vehicles with Google built-in.
- **Tier 2 - Car optimized:** a great experience on the center stack display,
  with car-specific capabilities across driving or parked modes depending on
  category. Categories built for use while driving must meet all applicable
  Tier 2 requirements for Google Play.
- **Tier 1 - Car differentiated:** adapts across car hardware and driving /
  parked modes, designed for center console, instrument cluster, and
  additional screens such as panoramic displays.

## Tier 3 - Car ready criteria

- **PC-1 — Permitted Categories** (All): no features outside the app types
  intended for cars.
- **EP-1 — Expected Performance** (All): works as expected and as described
  in the Google Play listing.
- **EP-2 — Expected Performance** (Media, Messaging (templated), Calling,
  Navigation, POI, IOT, Weather, Video, Games, Browsers): relaunching from
  the home screen restores the previous state as closely as possible.
- **EP-3 — Expected Performance** (Games): responsive to input; no freezing
  or stuttering during gameplay.
- **EP-4 — Expected Performance** (Media, Messaging (templated), Calling,
  Navigation, POI, IOT, Weather; Android Automotive OS only): the Play
  listing must include Automotive OS screenshots. Parked-category screenshots
  are optional, but recommended if the app has car-unique features or differs
  significantly from mobile/tablet.
  [Provide Automotive OS screenshots](https://developer.android.com/training/cars/distribute#opt-in-aaos)
- **DO-1 — Display Orientation** (Video, Games, Browsers; Android
  Automotive OS only): distributable to devices with fixed screen
  orientations.
  [Required Automotive OS features](https://developer.android.com/training/cars/parked/automotive-os#required-features)
- **DO-2 — Display Orientation** (Games; Android Auto only): not
  significantly pillarboxed on landscape displays.
  [Support common Android Auto screen sizes](https://developer.android.com/training/cars/parked/auto#support-screen-sizes)
- **AR-1 — App Rendering** (all Automotive OS categories): interactive UI
  must not be obstructed by system bars or display cutouts.
  [Window insets and display cutouts](https://developer.android.com/training/cars/parked/automotive-os#insets-and-cutouts)
- **DD-3 — Driver Distraction** (Video, Games, Browsers): must not be
  launchable or usable while driving and must not play audio. An app that
  plays audio must instead meet DD-2 (Tier 2).
  [Driver distraction requirements](https://developer.android.com/training/cars/parked/automotive-os#driver-distraction)
- **IN-2 — Irrelevant Notifications** (Video, Games, Browsers): no
  [heads-up notifications](https://developer.android.com/training/cars/platforms/automotive-os/notifications#hun).
- **AN-1 — App Navigability** (Video, Games, Browsers): users can navigate
  the whole app without dead ends.
- **SD-1 — Sensitive Data** (Browsers): must not save or allow access to
  passwords or payment information unless the user can block access with a
  profile lock.
  [Block access to sensitive data](https://developer.android.com/training/cars/parked/browser#block-sensitive)
- **SD-2 — Sensitive Data** (Browsers): before syncing password or payment
  data to the car, prompt the user to authenticate and notify them on the
  car screen that their data will be synchronized.
  [Block access to sensitive data](https://developer.android.com/training/cars/parked/browser#block-sensitive)

Large-screen guidelines that are Tier 3 requirements only for parked apps:

- **LS-C1 — Configuration and continuity:** in cars, configuration changes
  are primarily caused by moving an app between displays, e.g. to or from a
  [distant display](https://developer.android.com/training/cars/testing/emulator/distant-display).
- **LS-C2 — Configuration and continuity:** no additional car guidance.

## Tier 2 - Car optimized criteria (parked categories)

Driving-category Tier 2 criteria (PE-1, SA-1, AD-1, IU-1, VI-1, AC-1, ST-1,
VC-1, DR-1 to DR-3, VD-1 to VD-3, TH-1, GB-1, DD-1, PA-1, NA-1, IN-1, MA-1,
MF-1 to MF-5, NF-1 to NF-7, PF-1, IT-1, WE-1 to WE-5, MR-1, MFT-1, MFT-3)
are in the driving-categories detail file.

- **DD-2 — Driver Distraction** (Video, Games, Browsers): while driving the
  app must not be launchable and its UI must not be visible; audio stops when
  driving starts and cannot be unpaused while driving. Exception: video apps
  supporting audio while driving may continue playback on supported devices
  (DD-4).
  [Driver distraction requirements](https://developer.android.com/training/cars/parked/automotive-os#driver-distraction)
- **MC-1 — Media Controls** (Video): integrate with a media session,
  supporting play/pause or stop as the content requires, with title and
  thumbnail metadata for every media item.
  [MediaSession playback](https://developer.android.com/media/media3/session/control-playback)
- **DL-1 — Deep Links** (Video, Games, Browsers; Android Automotive OS
  only): support deep links.
  [Handling Android App Links](https://developer.android.com/training/app-links)

Large-screen guidelines that are Tier 2 requirements only for parked apps:

- **LS-M2 — Multi-window and multi-resume:** an activity on a distant display
  loses the top resumed position when the user interacts with an activity on
  the main display.
- **LS-U1 / LS-U2 — UX:** some car landscape screens have much greater aspect
  ratios than other large-screen devices; test with the Automotive Ultrawide
  [hardware profile](https://developer.android.com/training/cars/testing/emulator#bundled-profiles).
  LS-U2 guidance is the same as LS-U1.
- **LS-U3 — UX:** touch-target sizes must meet LS-U3 to qualify as Car
  optimized; Car differentiated uses UX-1 instead.

## Tier 1 - Car differentiated criteria (parked categories)

Driving-category Tier 1 criteria (NF-9, TMF-1, CF-1 to CF-3, DL-2, MFT-2)
are in the driving-categories detail file.

- **DD-4 — Driver Distraction** (Video): support audio while driving on
  capable devices; on devices without that support, DD-2 still applies.
  [Audio while driving](https://developer.android.com/training/cars/parked/video#audio-while-driving)
- **AR-2 — App Rendering** (Video, Games, Browsers): render into display
  cutouts to use the full screen while every UI element stays interactable.
  [Irregularly shaped displays](https://developer.android.com/training/cars/parked/automotive-os#irregular-displays)
- **UX-1 — User Experience** (Video, Games, Browsers): touch targets at
  least 64dp.
- **UX-2 — User Experience** (Video, Games, Browsers): touch targets at
  least 24dp apart and 24dp from screen edges.
- **UX-3 — User Experience** (Video, Games, Browsers): font sizes at least
  24sp.

Large-screen guidelines that are Tier 1 requirements only for parked apps:

- **LS-U4 — UX** and **LS-I3 — Keyboard, mouse, and trackpad:** keyboards are
  uncommon in cars, but rotary input devices rely on the same APIs as
  keyboard tab navigation, so LS-U4 (and LS-I3, same guidance) must be met
  for rotary input to work.

## Frequently asked questions

**What happens after submission?** Car apps get an additional manual review
beyond normal Play review, tested against the applicable criteria.

**How are failures reported?** The Play team contacts the email address in
the [Google Play Console](https://play.google.com/console/) account
associated with the app. For publishing steps, see
[Distribute to cars](https://developer.android.com/training/cars/distribute);
for violations and appeals, see
[managing policy violations and appeals](https://support.google.com/googleplay/android-developer/answer/9899142).

**If the app also targets other devices and fails the car requirements, does
it still ship elsewhere?** No. Once car approval begins, updates are not
available for distribution on any device until the app is approved. Use a
separate release for other-device updates, and do not use the production APK
for Android Auto prototyping.

## Detail Files

- `~/workspace/custom-skills/android-for-cars-parked-apps/car-app-quality-driving-categories.md`
  — full Tier 2 and Tier 1 criteria for Media, Messaging, Calling,
  Navigation, POI, IOT, and Weather. Open with
  `muse.read` when auditing a driving-category app, or when a parked audit
  needs a criterion ID listed above without its text.
- `~/workspace/custom-skills/android-for-cars-parked-apps/car-app-quality-change-notes.md`
  — dated change history from November 2021 to September 2026, including
  removed criteria (CP-1, NF-8, SF-1, AF-1, DR-1 to DR-3 for Video). Open
  with `muse.read` to date a rule or check whether older advice still
  applies.
