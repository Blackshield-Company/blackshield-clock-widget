# Play submission guide: Blackshield Clock

Prepared Dec 10, 2026. Nothing here has been uploaded, tagged, or released. Every step in sections 2 to 7 is for synth to do in Play Console.

Developer account: Blackshield Company LLC, developer ID 5051384507817472883 (organization account).

## 0. Status at a glance

| Item | State |
|---|---|
| Release AAB builds, targetSdk 36 | Done (app/build/outputs/bundle/release/app-release.aab, versionCode 3 / versionName 1.2, unsigned) |
| AAB signed with an upload key | NOT DONE. No upload keystore exists yet. See section 3. |
| Store listing text and graphics | Done, in `fastlane/metadata/` |
| Price | $0.99 USD |
| Data safety and content rating answers | Drafted below |
| Account 72-hour wait | Account converted Dec 9, about 10:29 PM ET. Google says wait 72 hours before submitting new apps, so earliest is about Sat Dec 12, 10:29 PM ET. |
| 12 testers for 14 days rule | Applies to new personal accounts only. This is an organization account, so it should not apply. Confirm in Console (Testing and release) before planning around it. |
| Trader status | Required for paid apps from an organization. Deadline for existing apps is Feb 1, 2027. Fill it in now if Console asks. |

## Clock specific: exact alarm

The manifest now declares only `SCHEDULE_EXACT_ALARM`. `USE_EXACT_ALARM` was removed because Play restricts it to alarm, timer and calendar apps, and a widget clock does not qualify. Android 14 and newer deny SCHEDULE_EXACT_ALARM by default on fresh installs, so the widget checks `canScheduleExactAlarms()`, falls back to inexact ticks if it is off, and the app shows a banner that opens Settings, Alarms & reminders.

If Console shows a "Use of exact alarm permission" declaration under App content, answer it honestly: core feature is a home-screen clock widget that must redraw on the minute; the permission is user-controlled and the widget degrades gracefully without it. If Play still rejects it, the fallback is to remove SCHEDULE_EXACT_ALARM entirely and ship with inexact ticks (one-line manifest change plus delete the banner).

Testing caveat: the decision logic is unit tested (ExactAlarmPolicyTest, 5 tests passing). The full runtime path on a real device or emulator has NOT been exercised, because the box has no emulator. Check on a phone during internal testing: install, add the widget, toggle Alarms & reminders off and on, and watch the minute tick.

## 1. Before you start (do these first, in order)

1. Wait out the 72 hours (about Sat Dec 12, 10:29 PM ET).
2. Play Console, Setup, Payments profile (merchant account). Paid apps cannot be created until this exists. It needs the LLC legal name, address, tax info (US: EIN) and a bank account for payouts. Use the Blackshield Company LLC business bank details.
3. Important: a free app can never be switched to paid later. A paid app can be made free, but not back. Create this app as PAID from the start. Do not publish a free version first.
4. Make the upload key (section 3).

## 2. Create the app

1. All apps, Create app.
2. App name: see `fastlane/metadata/.../title.txt`.
3. Default language: English (United States).
4. App or game: App. Free or paid: Paid.
5. Accept the declarations (developer program policies, US export laws).
6. Package name is fixed by the first upload and cannot change: `com.synthalorian.clockwidget`.

## 3. Upload key and Play App Signing

Play App Signing is on by default for new apps. Two keys exist:
- Upload key: you hold it. You sign each AAB with it.
- App signing key: Google holds it and re-signs what users download.

There is no upload keystore on synthesis or the box yet (checked ~/.keystores, nothing named blackshield-upload.* anywhere under /home/synth). To create one, run this yourself in a terminal. It prompts for the password, so nothing secret is printed or stored in shell history:

~~~
./tools/make-upload-key.sh
~~~

That writes ~/.keystores/blackshield-upload.jks and ~/.keystores/blackshield-upload.creds (both chmod 600), which is exactly where app/build.gradle looks. Back both up somewhere private (password manager plus an offline copy). If the upload key is ever lost, Google can reset it, but it takes a support request. Never commit either file.

Then build the signed AAB:

~~~
./gradlew bundleRelease
# output: app/build/outputs/bundle/release/app-release.aab (signed with the upload key)
# verify: jarsigner -verify app/build/outputs/bundle/release/app-release.aab
~~~

On first upload choose "Use Google-generated key" for app signing.

## 4. Store listing

Main store listing: paste from fastlane/metadata/android/en-US/ (title.txt, short_description.txt, full_description.txt). Upload images/icon.png, images/featureGraphic.png and images/phoneScreenshots/1.png to 3.png.

Graphics already prepared (24-bit PNG, no alpha, except the icon which must keep alpha): icon 512x512, feature graphic 1024x500, phone screenshots 1080x2400. Screenshots are rendered previews of the widget (generated by tools/make_play_screenshots.py), not device captures. Take a real home-screen capture on a phone after you install from internal testing and swap it in if you want.

Category: Personalization. Contact email, website and privacy policy URL: see section 6.

## 5. App content declarations (draft answers)

### Data safety
- Does your app collect or share any of the required user data types? No.
- Because nothing is collected, the encryption-in-transit and deletion-request questions are skipped.
- Permissions to mention if asked: SCHEDULE_EXACT_ALARM and RECEIVE_BOOT_COMPLETED. Neither is a data type.
- Reason it is true: no INTERNET permission in the manifest, no SDKs, no analytics, no accounts.

### Content rating (IARC questionnaire)
- Email address for the rating certificate: the Blackshield contact email.
- Category: Utility, Productivity, Communication, or Other.
- Violence, sexual content, profanity, controlled substances, gambling: No to all.
- User-generated content, user interaction, shares location, digital purchases inside the app: No to all.
- Expected result: Everyone (ESRB E, PEGI 3, USK 0).

### Other forms
- Target audience: 18 and over. Do not select under-13 groups, which would pull the app into the Families policy.
- Ads: No ads.
- News app: No. COVID-19 app: No. Government app: No. Financial features: None. Health apps: None.
- Advertising ID: No (the app does not use it).
- App access: All functionality available without special access.
- Trader status: declare as a trader (a business selling paid apps). Contact details are shown publicly on the listing.

## 6. Privacy policy URL (must stay public)

https://github.com/Blackshield-Company/blackshield-clock-widget/blob/master/PRIVACY.md

Play needs this URL reachable without login. If the repo were made private it would 404 and the listing would be rejected or pulled. If synth makes repos private later, host the policy on a public page first.

## 7. Pricing and countries

1. Pricing: set the default price to $0.99 USD. Play converts it into local prices; review the table.
2. Countries: keep every country where paid apps are available. Nothing in the app is region-restricted.
3. Play fee: 15 percent on the first $1M of yearly earnings for enrolled developers, so about $0.84 of $0.99 before local tax handling.

## 8. Release

1. Testing, Internal testing (recommended first): upload the signed AAB, add Blackshield emails as testers, install from the Play link on a real phone, and check the app.
2. When happy: Production, Create new release, upload the same AAB (or promote), paste the release notes from `changelogs/`, Review release.
3. Send for review. First review of a new app can take several days.
4. Do not tag or publish releases on GitHub until synth approves.

## 9. After approval

- Tag the matching git version and push it only after synth says yes.
- F-Droid is a separate later step.
