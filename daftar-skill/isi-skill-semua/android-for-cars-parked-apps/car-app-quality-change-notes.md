# Car app quality — change notes (detail)

Dated history of the car app quality guidelines, condensed to each change and
its current effect. Superseded wording is not reproduced; the current criteria
are in the main document
(`~/workspace/custom-skills/android-for-cars-parked-apps/references/android/docs/quality-guidelines/car-app-quality/index.md`)
and in `~/workspace/custom-skills/android-for-cars-parked-apps/car-app-quality-driving-categories.md`. Open this file only to date a rule,
check whether a criterion was removed, or resolve a conflict with older advice.
Source: https://developer.android.com/docs/quality-guidelines/car-app-quality

- **September 2026** — Games parked category graduated from beta to general
  availability; games can publish to all Google Play track types.
- **August 2026** — EP-4 added: Android Automotive OS screenshots required in
  the Play listing for Media, Messaging (templated), Calling, Navigation,
  POI, IOT, and Weather; optional (recommended when car-specific) for parked
  categories.
- **May 2026** — VC-1 updated to require Gemini as well as Google Assistant
  voice commands (Media, Navigation; note also lists Media (templated)).
  TH-1 added: custom Car App Library theming (1.9+) must support light and
  dark theme (note lists Media (templated), Messaging (templated),
  Navigation, POI, IOT, Weather; the current criteria table omits Media
  (templated) — follow the table). MFT-1 updated to allow the minimized
  control panel (Car App Library 1.9+) as an alternative to navigating to
  `MediaPlaybackTemplate`. MFT-3 added: handle `SHOW_MEDIA_PLAYBACK` intents.
- **May 2025** — "Communication - messaging notifications" replaces
  "Messaging"; "Communication - templated messaging" and
  "Communication - calling" added, with TMF-1 and CF-1 to CF-3. EP-3 added
  (Games responsiveness). DO-1 scoped to Android Automotive OS only; DO-2
  added (Games on Android Auto not significantly pillarboxed). DL-1 and
  DL-2 deep-link criteria added. DD-4 added (video audio while driving on
  capable devices; DD-2 still applies elsewhere). CP-1 removed — the former
  requirement to support both x86_64 and ARM CPUs no longer applies.
- **December 2024** — Weather category and WE-1 to WE-5 added. MR-1 map
  theming added, replacing NF-8 (removed). NF-9 updated: no weather
  information on the cluster display. SA-1 exception added: parked canvas
  animations relevant to the driving task are allowed.
- **May 2024** — Car quality tiers (Car ready / Car optimized / Car
  differentiated) introduced. DD-3, AR-1, AR-2, MC-1, UX-1 to UX-3, PE-1,
  and NF-9 added. DR-1, DR-2, and DR-3 removed for the Video category.
- **July 2023** — Browsers category added; SD-1 and SD-2 browser
  sensitive-data criteria added.
- **April 2023** — Games category added; IN-2 (no heads-up notifications)
  added. SF-1 removed (former rule: proceed to home page after sign-in).
  AF-1 removed as a criterion (former rule: no distraction-optimized
  activities; the DD-2/DD-3 driving rules still govern parked apps).
- **December 2022** — IOT criteria added (now IT-1: allowed/forbidden
  while-driving device control).
- **May 2022** — "Parking & Charging" replaced by "Point of Interest"; the
  old parking/charging-only list restrictions were removed. SA-1 no longer
  bans progress bars. IU-1 broadened: any app may show images that aid
  driving decisions. Permitted-categories wording dropped its games-specific
  clause. VI-1, NF-2 (extra map information goes on the safe area, not the
  right side), and PF-1 wording updated.
- **April 2022** — Original Video criteria: landscape/portrait support,
  not launchable/visible while driving with audio stopping, sign-in flow
  (later SF-1, removed), no driver-optimized activities (later AF-1,
  removed), x86_64 + ARM support (later CP-1, removed), no navigation dead
  ends (now AN-1).
- **November 2021** — VI-1 narrowed from a broad ban on phone-screen visual
  information while interacting with the car to the current rule: warn the
  user to look at the phone only when safe. PA-1 expanded: simple flows with
  recent/favorite shortcuts; no payment-method setup, multi-item purchases,
  or recurring-payment commitments.
