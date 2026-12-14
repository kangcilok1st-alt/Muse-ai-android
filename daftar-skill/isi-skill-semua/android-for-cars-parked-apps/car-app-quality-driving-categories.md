# Car app quality — driving-category criteria (detail)

Full Tier 2 / Tier 1 criteria for categories used while driving. Parked
categories (Video, Games, Browsers) and all Tier 3 criteria are covered in
the main document:
`~/workspace/custom-skills/android-for-cars-parked-apps/references/android/docs/quality-guidelines/car-app-quality/index.md`.
Open this file only when auditing Media, Messaging, Calling, Navigation,
Point of Interest (POI), Internet of Things (IOT), or Weather apps.
Source: https://developer.android.com/docs/quality-guidelines/car-app-quality

## Tier 2 — Car optimized

- **PE-1 — Parked Experiences** (Media, Navigation, POI, IOT, Weather;
  Android Automotive OS only): except for setup, settings, and sign-in flows
  while parked, the app must not provide functionality through its own
  activities.
- **SA-1 — Screen Animation** (Media, Messaging, Calling, Navigation, POI,
  IOT, Weather): no animated elements such as animated graphics or video.
  Exception: canvas animations while parked, if relevant to the driving task.
- **AD-1 — Visual or Text Ads** (Media, Messaging, Calling, Navigation, POI,
  IOT, Weather): no text-based advertising other than the advertiser's name
  or the product name.
- **IU-1 — Image Usage** (Media, Messaging, Calling, Navigation, POI, IOT,
  Weather): no images on screen, except a single static image for content
  context in the background of the consumption screen (e.g. album art,
  advertiser logo), icons in the content navigation drawer, images and
  photographs that aid driving decision-making, and a navigation image for
  lane or junction guidance.
- **VI-1 — Visual Information on Phone** (Media, Messaging (templated),
  Calling, Navigation, POI, IOT, Weather; Android Auto only): if the user
  must go to the phone screen (e.g. for a permission request), display a
  message telling them to look at the phone only when safe.
  [Media errors](https://developer.android.com/training/cars/media/errors) ·
  [Handle user input](https://developer.android.com/training/cars/apps#handle-user-input)
- **AC-1 — App Doesn't Crash** (Messaging (templated), Calling, Navigation, POI, IOT, Weather):
  users must be able to complete tasks in five screens or fewer. See
  [Template restrictions](https://developer.android.com/training/cars/apps#template-restrictions).
  (The source page labels AC-1 "App Doesn't Crash"; the stated test is the
  five-screen limit.)
- **ST-1 — Scrolling Text** (Media, Messaging, Calling, Navigation, POI,
  IOT, Weather): no automatically scrolling text.
- **VC-1 — Voice Commands** (Media, Navigation): support Gemini and Google
  Assistant voice commands. (The May 2026 change note also lists Media
  (templated); the current criteria table does not — follow the table.)
  [Media voice actions](https://developer.android.com/training/cars/media/voice-actions) ·
  [Navigation intents](https://developer.android.com/training/cars/apps/navigation#support-navigation-intents)
- **DR-1 / DR-2 / DR-3 — Delayed Response** (Media, Messaging (templated),
  Calling, Navigation, POI, IOT, Weather): app-specific buttons respond
  within 2 seconds; app launches within 10 seconds; content loads within
  10 seconds.
- **VD-1 — Contrast** (Media, Messaging, Calling, Navigation, POI, IOT,
  Weather): icons and colors meet Android Auto contrast requirements.
  [Contrast](https://developers.google.com/cars/design/android-auto/design-system/color#contrast)
- **VD-2 — Contrast** (Media): provide white icon sets the system colorizes
  for automatic contrast compensation.
- **VD-3 — Contrast** (Media): provide colors the system can optimize for
  in-vehicle readability.
- **TH-1 — Theming** (Messaging (templated), Navigation, POI, IOT, Weather):
  apps adding custom theming to Car App Library components with version 1.9
  or higher must support light and dark theme. Note: the May 2026 change
  note also lists Media (templated) for TH-1; the current criteria table
  does not. Follow the table, and check the live page before relying on
  either for templated media.
- **GB-1 — Grey Buttons** (Media): interactive elements that are
  intentionally disabled must be nonfunctional.
- **DD-1 — Driver Distraction** (Navigation): the navigation audio channel
  is only for navigation apps and navigation instructions.
  [Voice guidance](https://developer.android.com/training/cars/apps/navigation#voice-guidance)
- **PA-1 — Payments** (Navigation, POI, IOT, Weather): purchase flows must be
  simple, using shortcuts such as recent or favorite purchases. Not allowed:
  setup of payment methods, selecting multiple items for purchase, or
  commitment to recurring payments such as subscriptions.
  [Purchase using an existing payment method](https://developers.google.com/cars/design/create-apps/sample-flows/purchase-with-existing-method)
- **NA-1 — Notification Ads** (Media, Messaging, Calling, Navigation, POI,
  IOT, Weather): no advertisements through notifications.
- **IN-1 — Irrelevant Notifications** (Media, Messaging, Calling,
  Navigation, POI, IOT, Weather): notifications only when relevant to the
  driver's needs. Good: a new message arrived. Bad: a new album release; for
  weather, anything not tied to imminent alerts for the current location,
  route, or destination.
- **MA-1 — Media Autoplay** (Media): no autoplay on startup or without a
  user-initiated action to select the app or its media.
  [Implement play commands](https://developer.android.com/training/cars/media#playback-commands)
- **MF-1 to MF-5 — Messaging Functionality** (Messaging): MF-1 receive
  incoming messages; MF-2 messages properly grouped and in correct order;
  MF-3 user can reply; MF-4 short-form messaging patterns only (long-form
  such as email not permitted); MF-5 a peer-to-peer messaging service, not
  notification services such as weather, stocks, or sport scores.
  [Extend messaging notifications to Android Auto](https://developer.android.com/training/cars/communication/notification-messaging)
- **NF-1 to NF-7 — Navigation Functionality** (Navigation): NF-1 provide
  turn-by-turn directions; NF-2 draw only map content on the navigation template
  surface, with text directions, lane guidance, and estimated arrival time
  on the template components (extra drive information such as speed limit
  and road obstructions may go on the safe area of the map); NF-3 text
  directions must also trigger navigation notifications; NF-4 send next-turn
  information to the cluster display; NF-5 provide no turn-by-turn
  notifications, voice guidance, or cluster information while another
  navigation app is giving instructions; NF-6 handle navigation requests
  from other apps; NF-7 provide a "test drive" mode that simulates driving.
  [Turn-by-turn notifications](https://developer.android.com/training/cars/apps/navigation#turn-by-turn-notifications) ·
  [Navigation metadata](https://developer.android.com/training/cars/apps/navigation#navigation-metadata) ·
  [Start, end, and stop navigation](https://developer.android.com/training/cars/apps/navigation#starting-ending-stopping-navigation) ·
  [Navigation intents](https://developer.android.com/training/cars/apps/navigation#support-navigation-intents) ·
  [Simulate navigation](https://developer.android.com/training/cars/apps/navigation#simulating-navigation)
- **PF-1 — Point of Interest Functionality** (POI): provide meaningful
  functionality relevant to driving.
- **IT-1 — Internet of Things Functionality** (IOT): while driving, allowed:
  view current device state (garage door open/closed, light on/off, security
  armed/disarmed, washer running/completed); simple one-touch on/off or
  open/close control, including pre-programmed scenes and routines; notify
  about events at home or another location (routine/scene, security alert,
  door state change). Not allowed while driving: setup of any kind (selecting
  devices, systems, or locations); creation, modification, or reordering of
  scenes or routines; fine-grained control such as thermostat temperature or
  lighting level.
- **WE-1 to WE-5 — Weather Functionality** (Weather): WE-1 weather content
  relevant to the current or a user-specified location; WE-2 map-tile
  weather readable without complex legends — at most three legends,
  multi-legend views at most three colors (single-legend may use more);
  WE-3 forecast icons and symbols easily readable; WE-4 forecast-interval
  customization not possible through templates; WE-5 at most five unique
  weather map annotations in one view
  (e.g. temperature, wind, humidity, radar, lightning, road conditions).
- **MR-1 — Map Rendering** (Navigation, POI, Weather): apps that draw maps
  must by default draw a light- or dark-themed map as instructed; users may
  be allowed to always use light or dark.
  [Support dark theme](https://developer.android.com/training/cars/apps#dark-theme)
- **MFT-1 — Media Functionality (templated)** (Media (templated)): the user
  must be able to navigate to the `MediaPlaybackTemplate` from media
  browsing views, or the app supports the minimized control panel (Car App
  Library 1.9 or higher).
  [Build templated media apps](https://developer.android.com/training/cars/apps/media)
- **MFT-3 — Media Functionality (templated)** (Media (templated)): handle
  the `androidx.car.app.media.action.SHOW_MEDIA_PLAYBACK` intent action by
  directing the user to the `MediaPlaybackTemplate`.
  [System media playback intents](https://developer.android.com/training/cars/apps/media#sys-media-playback-intents)

## Tier 1 — Car differentiated

- **NF-9 — Navigation Functionality** (Navigation): support rendering on
  cluster displays, rendering only map tiles there. Navigation apps that
  also support weather must not put weather information on the cluster.
  [Drawing to the cluster display](https://developer.android.com/training/cars/apps/navigation#drawing_to_the_cluster_display)
- **TMF-1 — Templated Messaging Functionality** (Messaging (templated)):
  each conversation's self property is accurate; users can send a message
  with the button provided for each conversation; conversations refresh as
  messages are sent and received.
  [Display conversations](https://developer.android.com/training/cars/communication/templated-messaging#display-conversations)
- **CF-1 to CF-3 — Calling Functionality** (Calling): CF-1 initiate,
  accept, decline, and leave calls; CF-2 during a call show call name and
  icon, and for meetings/group calls the participant count and actively
  speaking participant, and let the user mute; CF-3 calls started while
  Android Auto is not connected continue and are displayed when the user
  connects.
  [Build calling experiences](https://developer.android.com/training/cars/communication/calling#integrate-telecom)
- **DL-2 — Deep Links** (Media, Navigation, POI, IOT, Weather; Android
  Automotive OS only): support deep links.
  [Media apps](https://developer.android.com/training/cars/media/automotive-os#support-deep-links) ·
  [Templated apps](https://developer.android.com/training/cars/apps/automotive-os#support-deep-links)
- **MFT-2 — Media Functionality (templated)** (Media (templated)): use
  templates beyond basic browsing and playback, e.g. expanded playback
  controls or driving-relevant settings. Tip from the source: make a car
  version of a feature unique to the mobile app.
  [Build templated media apps](https://developer.android.com/training/cars/apps/media)
