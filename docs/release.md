# Releasing Pinfold on Google Play

A store release starts with a tag such as `v0.1.2` on `main`. The tag starts the workflow
`store release` (`.github/workflows/release.yml`), which tests the game, builds it, signs it with
the upload key and puts it on Google Play's **internal testing** track. Moving a release on to the
closed test or to production is done by hand in Play Console. The rules for tags, version numbers
and keys are in decision 0031.

This page has:

- [Make a release](#make-a-release): the three commands, when to release, which number to use.
- [Crash reports](#crash-reports): where crashes show up, what a report holds, a test crash.
- [Analytics](#analytics): what the game reports, the funnel to level 10, checking events.
- [Ads](#ads): the rewarded ads, Google's consent form, and checking them on a phone.
- [Privacy](#privacy): the privacy policy page, what the store build sends, and the Data safety
  answers.
- [Terms](#terms): the terms of service page, and where its link goes.
- [Before production](#before-production): the last check before a build goes to production:
  Google Play's rules, security, and what should not ship, answered for the build checked.
- [The money setup](#the-money-setup): **start here for anything about money.** How the money
  reaches you, every console step for the Shop, the ads, payouts, taxes and the store forms, in
  order, with what is set up and what is left.
- [What is set up](#what-is-set-up): what exists in Play Console, Google Cloud and GitHub, and
  which rights each account has. Tasks that work in those consoles build on it.
- [If something goes wrong](#if-something-goes-wrong) and [Keys and secrets](#keys-and-secrets).
- [Setting it up from nothing](#setting-it-up-from-nothing): the full walkthrough, step by step,
  for redoing any part of the setup, such as a new upload key.

**Reading the commands.** Open this page in a Markdown preview (in VS Code: Cmd+Shift+V) or on
GitHub, so each command shows in its own box. Copy a whole box, from its first character to its
last, and paste it in the terminal. Run every command from the repository folder (`cd ~/dots`, or
wherever the repository is).

## Make a release

1. Pick the next version (see [Version numbers](#version-numbers)).
2. Tag the newest `main` and push the tag (here `v0.1.2`):

   ```sh
   git fetch origin
   ```

   ```sh
   git tag v0.1.2 origin/main
   ```

   ```sh
   git push origin v0.1.2
   ```

3. Open
   [github.com/Pavelya/dots/actions/workflows/release.yml](https://github.com/Pavelya/dots/actions/workflows/release.yml)
   and click the newest run, the one with your tag beside it. It takes about six minutes. When it
   is green and its last step says "is out on the internal track", internal testers get the update
   from Google Play, usually within minutes.

Nothing else is needed: no step in Play Console, no upload by hand.

The run keeps the signed build and R8's mapping file as an artifact, `pinfold-<version>-bundle`.
Google Play also gets the mapping file inside the build, and the run sends it to Firebase
Crashlytics, so both show crash reports with the real code names.

**Dry run.** `gh workflow run release.yml -f version=0.0.1`, or Actions > "store release" > Run
workflow on any branch. It builds and signs the game and uploads nothing. Use it after changing the
upload key or the workflow.

### When to release

Not after every merge. Every merge to `main` already builds a test APK (`dots-debug-apk` in the
`test` run) for a quick look. Release to the internal track when the game should be tried on a
phone the way players will get it:

- after a group of tasks that change what the player sees or hears (a new world, the shop);
- before showing the game to someone;
- before the closed test (R-06), which starts from an internal release.

### Version numbers

Each tag is `v` plus three numbers; the version code follows from them (decision 0031).

- **Patch** (`v0.1.2`, `v0.1.3`, ...) for ordinary builds.
- **Minor** (`v0.2.0`) when something big lands, such as the end of a phase.
- **`v1.0.0`** for the launch (R-07).

A number is used once and must be higher than every one before. A broken build is fixed on `main`
and released with the next patch number, never by moving a tag. The one exception is a run that
failed for a reason outside the code (see the first row of [If something goes
wrong](#if-something-goes-wrong)): re-run it, same tag.

## Crash reports

Crashes of store builds show up in two places (decision 0032). Debug builds from GitHub send
nothing.

| Where | What it shows |
| --- | --- |
| **Firebase Crashlytics**: [console.firebase.google.com](https://console.firebase.google.com/) > `pinfold` > Crashlytics | Every crash of every player within minutes, grouped by cause, with the stack trace and the phone. The top of the page shows **crash-free sessions** and crash-free users, per version. The closed test (R-06) needs crash-free sessions at least 99.5%. |
| **Android vitals**: Play Console > Pinfold > Monitor and improve > Android vitals | Crashes and ANRs (the app froze for 5 seconds), but only from players who share usage and diagnostics with Google, about a day late. Google Play ranks apps by these numbers, so check them before each move to closed testing or production. |

**After each release,** look at Crashlytics the next day: any new issue in the new version gets a
task card (`Q-` letter) with its stack trace.

**What a report holds.** Only what Crashlytics collects by itself: the stack trace, the app's
state and the phone's model and Android version at the moment of the crash, and a random ID for the
installation. The app adds no names, levels or IDs of its own. The privacy policy and the Data
safety form describe it: [Privacy](#privacy).

**A test crash.** To check that reports arrive, crash a store build on purpose. This needs the
phone connected to the Mac by USB with USB debugging on (Settings > About phone > tap Build number
seven times, then Settings > System > Developer options > USB debugging), and `adb`, which Homebrew
installs:

```sh
brew install --cask android-platform-tools
```

With Pinfold from Google Play open on the phone:

```sh
adb shell am crash io.github.pavelya.pinfold
```

The game closes. Open it again: Crashlytics sends the report when the game starts. Within about
five minutes Crashlytics lists a new issue, `CrashedByAdbException` (on Android 11 and older,
`RemoteServiceException`), for that version. Close the issue in Crashlytics afterwards, so it
doesn't count against the next releases' numbers.

## Analytics

Store builds report a few game events to Google Analytics for Firebase (decision 0033), to see
where players get stuck or leave. Debug builds from GitHub send nothing; they write each event to
the phone's log instead (`adb logcat -s Analytics`).

| Event | When | With |
| --- | --- | --- |
| `first_open` | The first time the game opens after an install. Firebase sends it by itself. | |
| `level_start` | A new game of a campaign level: from the map, Play again or Retry. | `level_name` (`1-4`), `level_number` (counted from the first level: 1-1 is 1), `world` |
| `level_end` | The level's game ended. | the same, plus `success` (1 passed, 0 failed) and `stars` |
| `booster_used` | A booster was used in a level. | `booster` (`wall`, `hint`, `bomb`, `double-dot`, `undo`), `level_name`, `level_number`, `world` |
| `daily_puzzle_done` | An attempt at a daily puzzle ended. | `puzzle_number`, `success` |

Practice games (a replay of the tutorial), free play and two players send none of them. Firebase
also counts sessions and time in the game by itself. Nothing sent names a player: no advertising
ID, no Android ID, no account; only a random ID per installation, which lets a funnel follow one
installation from level to level.

**Where to look.** [analytics.google.com](https://analytics.google.com/), account `Pinfold`.
Firebase also shows a summary under Analytics > Dashboard. New events appear in reports after
about a day; DebugView (below) shows them within seconds.

**The funnel to level 10.** In Google Analytics: **Explore** > **Funnel exploration**. Set the
date range, then edit **Steps** (a funnel has at most 10):

| Step | Event | Condition |
| --- | --- | --- |
| Install | `first_open` | |
| Level 1 started | `level_start` | `level_number` = 1 |
| Level 1 passed | `level_end` | `level_number` = 1 and `success` = 1 |
| Level 2 | `level_end` | `level_number` = 2 and `success` = 1 |
| Level 3 | `level_end` | `level_number` = 3 and `success` = 1 |
| Level 4 | `level_end` | `level_number` = 4 and `success` = 1 |
| Level 5 | `level_end` | `level_number` = 5 and `success` = 1 |
| Level 6 | `level_end` | `level_number` = 6 and `success` = 1 |
| Level 8 | `level_end` | `level_number` = 8 and `success` = 1 |
| Level 10 | `level_end` | `level_number` = 10 and `success` = 1 |

Leave "Make open funnel" off, so every player starts at the install. The chart shows how many
installations reached each step and where the rest stopped. The exploration is saved under Explore
for next time. Explorations look back at most 2 months, the data kept (Part 7).

To see where players fail, a **Free form** exploration with the dimension `level_name`, the metric
**Event count** and a filter on the event `level_end` and `success` = 0 lists failures per level.

**Checking events on a phone (DebugView).** This needs a store build on the phone, from Google
Play, the phone connected by USB with USB debugging on, and `adb` (as in [A test
crash](#crash-reports)). Turn on debug mode for Pinfold:

```sh
adb shell setprop debug.firebase.analytics.app io.github.pavelya.pinfold
```

Open the game and play a level. In Firebase: **Analytics** > **DebugView** (or in Google
Analytics: **Admin** > **DebugView**). The phone appears at the top within a minute, and each
event shows as it happens; click one to see its parameters. Check that no parameter holds anything
but what the table above says. Then turn debug mode off again:

```sh
adb shell setprop debug.firebase.analytics.app .none.
```

**Nothing before the consent form's answer.** A store build collects nothing until Google's
consent form (C-03) has the player's answer, or Google has said no answer is needed where the
player is: the manifest keeps collection off, and the game turns it on then. In the EU, the EEA
and the UK the answer also decides whether Analytics may keep its ID on the phone (consent mode).
To check it, see [Ads](#ads).

**The privacy policy and the Data safety form** describe what Analytics collects, the events
above and what Firebase adds by itself: [Privacy](#privacy). A new event or parameter changes them
too.

## Ads

Rewarded ads come from AdMob (C-03, decision 0041), in the two places of
`docs/design/money.md`: the Result of a failed level from World 2, and a chest of two boosters.
At most 3 a day, none for 24 hours after a purchase, and none with Show ad offers off (Settings >
Privacy). Players in the EU, the EEA and the UK first answer Google's consent form, which opens
over the loading screen the first time and again from Settings > Privacy > Ad choices.

| Build | Ads | Consent form |
| --- | --- | --- |
| Debug (GitHub, POC tests) | Google's test ads, marked "Test Ad": they earn and cost nothing. | Shown where the law needs it; anywhere with the developer menu's **Ads as in the EU**. |
| Store | Real ads from the ad unit in `app/build.gradle.kts`. | Shown where the law needs it. |

The game sends no advertising ID: the app has no permission to read it, and every ad is limited
to content rated PG. The IDs of the AdMob app and the ad unit are in `app/build.gradle.kts`; they
are not secrets.

**Checking ads and the consent form on a debug build.** Install the newest `dots-debug-apk` from a
CI run.

1. Settings > tap the version line 7 times > developer menu > **Ads as in the EU** on > **Forget
   the consent answer**. Close the game (swipe it away) and open it. *Worked when:* Google's
   consent form opens over the loading screen, and the map or Level 1 comes only after the answer.
   If Google takes longer than 5 seconds, the game opens without the form, and the next start asks
   again. To see it as a new player does, also choose Campaign progress > **A new player**; clearing
   the app's data would turn **Ads as in the EU** off.
2. Answer it. Settings > Privacy. *Worked when:* **Ad choices** is listed, opens the same form, and
   **Show ad offers** is on.
3. Developer menu > Campaign progress > **Halfway through World 2**. Lose a level of World 2. *Worked when:*
   Result offers "Watch an ad for one … on your retry" below Retry. Watch the test ad to its end:
   the offer turns into "One … ready for your retry", and Retry starts with one more of that booster.
4. Lose again and close the ad early. *Worked when:* the offer stays, and nothing is given.
5. Watch two more ads (3 in all today). Lose again. *Worked when:* no offer.
6. Show ad offers off, or a level of World 1: *Worked when:* no offer.

**Checking that nothing leaves the phone before the answer, on a store build.** Uninstall the
game. Turn on DebugView's debug mode ([Analytics](#analytics)), install the newest internal
release from Google Play and open it in the EU. *Worked when:* DebugView shows nothing from the
phone while the consent form is open, and events (`first_open`, then `level_start`) once it is
answered.

**The privacy policy and the Data safety form** describe what AdMob and the consent form send:
[Privacy](#privacy). Play Console > App content > Ads: **Yes, my app contains ads**.

## Privacy

The privacy policy is the page `site/privacy/index.html`, at
[pavelya.github.io/dots/privacy/](https://pavelya.github.io/dots/privacy/). The workflow `pages`
(`.github/workflows/pages.yml`) publishes the folder `site/` to GitHub Pages each time it changes
on `main`, within a minute or two. The game opens the page from Settings > Privacy > Privacy
policy; Play Console (App content > Privacy policy) and AdMob's consent form link to the same
address. Decision 0019 explains why there is no domain of our own.

**The policy and the Data safety form say the same thing,** and both name every library of the
store build that sends data off the phone. `PrivacyPolicyTest` (part of `:cli:test`) reads the
store build's libraries from `app/build.gradle.kts` and fails when one is neither Android's or
Kotlin's own nor named in the policy and in this section. A task that adds a library, an event, a
sign-in or anything else that leaves the phone changes three things in the same pull request: the
policy (with a new date at the top), this section, and, once merged, the form in Play Console.

### What the store build sends

| Library | What it sends | Why | Shared |
| --- | --- | --- | --- |
| **Firebase Crashlytics** (`firebase-crashlytics`, with Firebase installations) | Crash logs; diagnostics (the app's state, the phone's model, Android version, memory); device or other IDs (the Crashlytics installation UUID and the Firebase installation ID). From the first start, in every country. Kept 90 days. | Analytics | No: Google processes it for us. |
| **Google Analytics for Firebase** (`firebase-analytics`) | App interactions (the events of [Analytics](#analytics), sessions, time played); purchase history (Firebase logs `in_app_purchase` with the product, price and currency by itself); approximate location (country and region from the masked IP address); device or other IDs (the app instance ID). Only after Google's consent form has its answer or has said none is needed. Kept 2 months. | Analytics | No: Google processes it for us. |
| **Google AdMob** (`play-services-ads`) and **Google's consent form** (`user-messaging-platform`) | Approximate location (from the IP address); app interactions (ad taps, views); diagnostics (load time, hang rate); device or other IDs (the app set ID; no advertising ID, see [Ads](#ads)). | Advertising or marketing, analytics, fraud prevention | Yes, with Google: Google's page says "collected and shared". |
| **Google Play Billing** (`billing`) | Nothing to declare. Google Play takes the payment, and the game never sees payment details: Play's FAQ says data a payment service collects itself is not declared. The purchases still reach the form, through Analytics. | | |
| **In-App Review** (`review`) | Nothing to declare. The rating and review go to the Play Store's own process, which publishes them; the game never sees them. | | |
| **Play Age Signals** (`age-signals`) | Nothing to declare: Google's page says the library collects no data. It asks the Play Store app on the phone for the player's age range in US states with app store age laws; the game keeps the answer in memory only and sends it nowhere (decision 0044). | | |
| Android's and Kotlin's own (`androidx`, `org.jetbrains`) | Nothing: they work on the phone. | | |

Also not declared, on purpose: Android's backup of the progress file (Android's own service; the
developer never receives it), and emails the player writes in their own email app, or a game log a
tester shares (the player sends them through another app, not the game).

Where the answers come from: Google's pages for
[Firebase](https://firebase.google.com/docs/android/play-data-disclosure),
[Google Analytics](https://support.google.com/analytics/answer/11582702) and its
[automatic events](https://support.google.com/analytics/answer/9234069),
[the Google Mobile Ads SDK](https://developers.google.com/admob/android/privacy/play-data-disclosure),
[In-App Review](https://developer.android.com/guide/playcore/in-app-review#data-safety),
[Play Age Signals](https://developer.android.com/google/play/age-signals/overview),
[Firebase's retention times](https://firebase.google.com/support/privacy), and Play's guide to
[the Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469).
The UMP consent form has no page of its own; its requests are part of AdMob's.

### Filling in the forms

Both are in Play Console > Pinfold > **Policy and programs** > **App content**. The privacy policy
page must be live first: open
[pavelya.github.io/dots/privacy/](https://pavelya.github.io/dots/privacy/) and check that it shows.

**1. Privacy policy.** App content > **Privacy policy** > paste
`https://pavelya.github.io/dots/privacy/` > **Save**.

**2. Data safety.** App content > **Data safety** > **Start** (or **Manage**). Answer page by page:

*Data collection and security*

| Question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **Yes** |
| Is all of the user data collected by your app encrypted in transit? | **Yes** |
| Account creation | **My app does not allow users to create an account** (Pinfold has no accounts and no sign-in; games with friends online are parked, decision 0047) |
| Do you provide a way for users to request that their data is deleted? | **No**. Nothing the game sends names the player, so a request could not be matched; the policy says how long each part is kept. |

*Data types*: tick exactly these six, and nothing else.

| Category | Data type |
| --- | --- |
| Location | Approximate location |
| Financial info | Purchase history |
| App activity | App interactions |
| App info and performance | Crash logs |
| App info and performance | Diagnostics |
| Device or other IDs | Device or other IDs |

*Data usage and handling*: for each type, the same questions. Every one is **not** processed
ephemerally, and every one is **required** (players can't turn off crash reports, and outside the
EU and the UK nothing turns off analytics or the ads library).

| Data type | Collected | Shared | Why collected | Why shared |
| --- | --- | --- | --- | --- |
| Approximate location | Yes | Yes | Analytics; Advertising or marketing; Fraud prevention, security, and compliance | Analytics; Advertising or marketing; Fraud prevention, security, and compliance |
| Purchase history | Yes | No | Analytics | |
| App interactions | Yes | Yes | Analytics; Advertising or marketing; Fraud prevention, security, and compliance | Analytics; Advertising or marketing; Fraud prevention, security, and compliance |
| Crash logs | Yes | No | Analytics | |
| Diagnostics | Yes | Yes | Analytics; Advertising or marketing; Fraud prevention, security, and compliance | Analytics; Advertising or marketing; Fraud prevention, security, and compliance |
| Device or other IDs | Yes | Yes | Analytics; Advertising or marketing; Fraud prevention, security, and compliance | Analytics; Advertising or marketing; Fraud prevention, security, and compliance |

*Store listing preview*: check that it reads: data shared: location, app activity, app info and
performance, device or other IDs; data collected: the same plus financial info; data is encrypted
in transit; no way to request deletion. Then **Save**.

**3. Send them for review.** Play Console > **Publishing overview** > **Send changes for review**
(if Managed publishing is off, the changes go to review by themselves). *Worked when:* App content
lists Privacy policy and Data safety under **Actioned**, with no message from Play.

## Terms

The terms of service are the page `site/terms/index.html`, at
[pavelya.github.io/dots/terms/](https://pavelya.github.io/dots/terms/), published by the same
`pages` workflow as the privacy policy, with the same look. The two pages link to each other.
Google Play's trader declaration asks for this link
([Your public details](#your-public-details-and-trader-status)); from 1 March 2027 Google Play
shows it to players.

**What the page must keep saying,** because the game is built that way: the Shop sells looks only,
and every item can also be earned; Google Play takes the payment and handles refunds; a purchase
belongs to the Google account and comes back with Restore purchases; boosters are never sold; ads
are the player's choice and can be turned off; there are no accounts and no online play; and the
consumer rights of the player's own country always apply. There is no choice-of-law clause on
purpose: each player's own law applies. A task that changes any of these changes the page in the
same pull request, with a new date at the top.

**Where the link goes,** once you declare yourself a trader:

1. Play Console > **Manage account** > **Account details** > **About you**: the trader
   declaration, with the terms link if it asks for one.
2. Pinfold > **Policy and programs** > **App content**: the app's trader confirmation, with
   `https://pavelya.github.io/dots/terms/` as its terms of service.

## Licences

Settings > Credits and licences > Open-source licences shows three things: the libraries named in
`Credits.libraries`, the full text of each licence they use, and under "Notices from the libraries"
every open-source notice the store build carries.

The notices are made when the game is built. Google's `oss-licenses-plugin` reads every library
in the build: its licence from its Maven file, and the notices that Google's closed libraries
(Play services, Firebase, Billing and the rest) carry for the open-source code built into them.
It writes them into the build as `res/raw/third_party_licenses` and
`third_party_license_metadata`, so the list follows every library update by itself. Only store
builds get the list; debug builds get one placeholder entry.

Some notices need help from the app, and `Credits` gives it:

- **A licence's address.** A library known only from its Maven file has its licence's address as
  its notice. `Credits.licenceAddresses` says which licence the page prints for each address the
  build uses (Apache 2.0, the Android SDK License, the Play Core terms).
- **No copyright line.** The MIT and BSD licences let the code be shipped only with its copyright
  line. `Credits.noticeTexts` gives the app's own copy for notices that come without one
  (Protocol Buffers in DataStore, Checker Framework, archive-patcher's MIT part), from
  `app/src/main/assets/licences/`.

**The check.** CI's release-build job and the release workflow run
`.github/scripts/check-release-notices.sh` on the bundle. It prints how many notices the bundle
carries and fails when the list is missing, empty or a debug placeholder, lacks Protocol Buffers
or Checker Framework, has an address `Credits.licenceAddresses` doesn't know, or shows an MIT, BSD
or zlib notice without its copyright line. When a library update makes it fail, add the address
or a text in `Credits`, as its message says.

## Before production

The last check before a build goes to production: Google Play's rules, security, and what should
not ship. Run it on the commit that goes to production, once no other change to the app is left.
Run part 1 a first time during the closed test too, so a rejection reason turns up early. A
finding that would get the game rejected, or that is a security problem, gets its own card in
R-07's "Depends on"; anything smaller is fixed in the same pull request or gets a card below the
launch line.

**How to run it.**

1. Read Google's pages in [Sources](#sources), and note in the table what changed since the date
   there. Google's list of announcements is the quickest way to see what changed.
2. Build the store bundle of the commit: Actions > "store release" > Run workflow on its branch
   (a dry run, [Make a release](#make-a-release)). Download it:

   ```sh
   gh run download <run-id> -D ../bundle
   ```

3. Search it. The `.aab` is a zip file; `base/dex/classes.dex` is the code, `base/resources.pb`
   the texts, and the R8 mapping file (`app/build/outputs/mapping/release/mapping.txt` in the
   download) lists every class that is left. Each of these must print 0:

   ```sh
   cd ../bundle && mkdir aab && cd aab && unzip -q ../*/pinfold-*.aab
   ```

   ```sh
   for s in ca-app-pub-3940256099942544 "Developer menu" "Ads as in the EU" "In such a state" "Debug build" "Test log" "A year ahead" "A stand-in"; do echo "$s: $(grep -c -a -F "$s" base/dex/classes.dex) $(grep -c -a -F "$s" base/resources.pb)"; done
   ```

   ```sh
   grep -E "^io\.github\.pavelya\.dots\.[^ ]*(Developer|Fake|StandIn)[^ ]* -> " ../*/app/build/outputs/mapping/release/mapping.txt | wc -l
   ```

   The mapping file also names `DeveloperScreen` under `ComposeStackTrace`: that is Compose's
   table of source names for crash reports, not code, and it never reaches phones.
4. Fill in the right-hand column of each table for the build, and tick the owner's checks at the
   end as they are done.

**The build checked:** the commit of R-13's pull request, to be tagged `v0.9.13` for the closed
track, so the build that goes to production is one the testers played. Its bundle came from a dry
run of "store release" on that branch (run 49147941319, version 0.0.13 as dry runs use), on 13 December 2026.

### 1. Why games like ours get rejected

**What changed in Google's rules in the last year** (announcements of 9 December 2025 to
9 December 2026, read 13 December 2026):

- **New for every game: memory limits** (9 December 2026). From 15 February 2027, Android vitals
  measures memory in use (the 90th percentile over 7 days, from Android 16 phones). A game above
  the limit can lose visibility or have new installs paused. For games the limit is 2.25 GB in the
  foreground on a 4 GB phone, and 200 MB of pictures in the background. Pinfold is far below
  that, but it can only be read once players have it: R-08 checks Android vitals > Memory each
  month after the launch. The same requirement asks games with more than 50 MB of code to shrink
  it; Pinfold's code is 8.5 MB and R8 shrinks it.
- **Trader status** must be declared in Play Console (November 2026): done, as a trader
  ([Your public details](#your-public-details-and-trader-status)).
- **Japan's payment law** (29 October 2026): a developer who sells to players in Japan, from
  anywhere, authorises Google as its payment collection agent, in Payments Center, by
  1 December 2026; otherwise Google holds every payout, in every country, until it is done. The
  Shop sells in Japan, so this is an owner check below.
- **Android developer verification** (by 30 September 2026): Pinfold is registered.
- **Target API 36** for new apps and updates since 31 August 2026: the game targets 37.
- **Unrated apps are not allowed** (July 2026): Pinfold has its IARC rating (R-04).
- **Not for Pinfold:** anonymous chat aimed at children, contacts, location, SMS and call log,
  local network and geofencing permissions, account transfer, AppFunctions, subscriptions,
  alternative billing and external links in the US, personal loans, crypto, and government seals
  in listings. The game uses none of them.
- **No change** to the ads, Families, Data safety or User Data policies in that time.

| Check | This build |
| --- | --- |
| **Target audience and Families.** The age groups in Play Console match the content and the ads. A group under 13 brings the Families policy: Families-certified ad SDKs only, child-directed ads, no IDs. The listing must not look made for children. | Audience 13–15, 16–17, 18 and over (decisions 0005 and 0041), so the Families policy doesn't apply: it applies when "one of the target audiences for your app is children". Google notes 13–15 may count as children in some countries; the game's answer is decision 0044 (in US states with age laws, under 13 sees no ads and sends no Analytics). AdMob's ads are rated PG at most, and the game sends no advertising ID. |
| **Ads.** Rewarded ads only when the player chooses one, with the reward named first. No ad at the start of a level or as a surprise. "Contains ads" declared. Ad content fits the audience. Store builds use the real ad unit, debug builds Google's test unit. | Rewarded ads only, opted into from two places (Result of a failed level from World 2, a chest), each naming its booster; Google's policy on unexpected ads "does not apply to rewarded ads which are explicitly opted-in". No interstitial or banner. "Contains ads": yes. Maximum ad content rating PG. The store bundle holds only the unit `…/6766356268`; Google's test publisher `ca-app-pub-3940256099942544` is not in it (bundle search). |
| **In-app purchases.** Google Play Billing only. Purchases acknowledged (Google refunds those not acknowledged within 3 days). Prices from Google Play. Restore works. Random paid items show their odds. | Billing 9.1 only (`PlayBilling`). Every purchase is acknowledged as soon as Google Play reports it paid, and one that fails is tried again on the next refresh (`PlayStore.acknowledge`). Prices are Google Play's `formattedPrice`. Pending purchases wait for payment. Restore purchases answers the player (A-50). No random paid items: chests are free and give boosters only (decision 0027), so no odds are needed. |
| **Data safety and privacy policy.** The answers match what Crashlytics, Analytics, AdMob and the consent form collect at the versions that ship. The policy link works in Play Console and inside the game. Consent where the law asks for it. | No library was added since R-12; [Privacy](#privacy) and `PrivacyPolicyTest` cover the store build's libraries. The policy opens from Settings > Privacy and is set in App content (User Data policy: a link "in the designated field within Play Console, and … within the app itself"). Google's consent form opens first in the EU, the EEA and the UK, and Analytics collects nothing before its answer. No accounts, so no account deletion is needed. |
| **Store listing.** No other game's trademark. Screenshots and video show the real game. No "#1", "best" or ratings claims, no keyword lists, no misleading icon. Within Play's limits. | `docs/store/README.md`: name "Pinfold" (7 of 30 characters), short description 75 of 80, no ranking, price or pressure words, "dots" only for the pieces (decision 0010). Screenshots are the app's own screens from the tests; the video is recorded from real games (R-15). |
| **Broken or unfinished features.** Every button does something. No "coming soon" or stand-in screen can be reached. No dead links. No crashes in the pre-launch report. | The O-02 stand-in screens (Leaderboards and achievements, the Play Games backup) are removed with their routes and texts (decision 0047); the bundle holds none of their text. Before 1 January 2027 Today's puzzle says "The first puzzle comes on 1 January 2027", while the listing says "A puzzle every day": the feature works and says when it starts, so the risk is low, and it is gone once review falls in 2027. The puzzles run out on 1 January 2028 unless G-54 ships 2028's. Pre-launch report: owner's check. |
| **Declarations.** Content rating, ads, app access (no login), news, health, financial features and government apps match the game. | The answers in [App content: the short answers](#app-content-the-short-answers) still hold; nothing in the game changed them. Owner's check in Play Console. |
| **Technical requirements.** Target API meets the rule. Native libraries support 16 KB pages. No outdated or unsafe SDK version. | Target 37, minimum 24. The bundle's two androidx native libraries (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`, four ABIs each) have every LOAD segment aligned to 16 KB; the bundle stores them uncompressed with 16 KB page alignment, and in the APKs bundletool makes from it each starts on a 16 KB boundary (what `zipalign -c -P 16` checks). Google enforces this for updates from 1 February 2027. Dependabot keeps the libraries current (Billing 9.1, Ads 25.5, UMP 4.0, Firebase BoM 35.2) and shows no security alert; Play's SDK Index warnings: owner's check. |
| **Account.** Identity and contact details verified, trader status matches the terms page, the support email works. | Identity verified (R-01), trader with the terms link (R-09), developer verification registered. Support email: owner's check. |

### 2. Security

| Check | This build |
| --- | --- |
| **The store build is not debuggable and is shrunk.** | The bundle's manifest has no `debuggable` or `testOnly`; R8 and resource shrinking are on for release (`app/build.gradle.kts`). |
| **No debug-only code it can reach:** the developer menu, `FakeAge`, the debug build's "every item offered" (decision 0029), fake stores and fake ads. | All of it sits behind `debugBuild`, which is `BuildConfig.DEBUG`, false in store builds; R8 sees it never changes there and removes the code behind it. Bundle search: no class `DeveloperScreen`, `FakeAge` or `StandIn` in the mapping, and none of the developer menu's texts ("Developer menu", "Ads as in the EU", "In such a state", "A year ahead", "Test log", "Debug build") in the code or the resources. Fake stores and fake ads exist only in `app/src/test`. `NoStore` and `NoAds` ship on purpose: they are what a phone without Google Play gets. |
| **No secrets in the repository or its history.** | `gitleaks git --log-opts=--all` (gitleaks 8.30.1, 305 commits of every branch, 13 December 2026): one hit, the Firebase API key in `app/google-services.json`, which is public by design: it names the Firebase project and every copy of the app holds it. The AdMob app and ad unit IDs are public in the same way. A search of every path ever committed finds one key file, `app/poc-test.keystore`, the burned POC test key (decision 0017). GitHub's secret scanning and push protection are on. |
| **Manifest:** only the launcher activity is exported; no cleartext traffic. | Exported: `MainActivity` (the launcher), and three library parts only the system can call: WorkManager's `SystemJobService` (`BIND_JOB_SERVICE`), its `DiagnosticsReceiver` and the `ProfileInstallReceiver` (both `DUMP`). No `usesCleartextTraffic` and no network security config, so cleartext is off (the default from API 28). |
| **Backup:** a restored backup must not grant purchases Google Play doesn't confirm. | Backup and device transfer take only `datastore/progress.preferences_pb` (`BackupRulesTest`). The cache of Google Play's last answer about purchases is a separate file that is not backed up, so a restore on a new account starts with no purchases until Google Play answers for that account. |
| **Logs and Crashlytics hold no personal data.** | The store build logs only audio and vibration failures with file names; no custom Crashlytics keys or user IDs. |
| **Dependabot, code scanning and lint.** | Dependabot alerts are on, 0 open. Code scanning is not set up: owner's check. `:app:lintDebug` passes in CI with warnings as errors, its security checks included. |

### 3. Good practice Google checks (Android vitals and quality)

| Check | This build |
| --- | --- |
| **Crash and ANR rates** within Play's limits: user-perceived crashes under 1.09% and ANRs under 0.47%, and under 8% on any phone model, over 28 days. Above them Play may hide the game or warn on its listing. | Owner's check in Android vitals and Crashlytics (R-06 asks for 99.5% crash-free sessions). |
| **Behaviour changes of the target API.** | Edge-to-edge: `MainActivity` has called `enableEdgeToEdge()` from the start, so Android 16 removing the opt-out changes nothing. Predictive back is on by default from target 36: the game uses `BackHandler` and never overrides `onBackPressed`. Android 17 rules: the music stops when the game leaves the screen, so no background audio. |
| **Tablets and both orientations.** | Both orientations; held sideways, the parts above and below the board move beside it (`flows.md`, "Held sideways"; D-40). |
| **In-app review prompt.** No reward, no question first, no button, not after a loss. | Asked only after a level won with three stars, not in practice or the tutorial, at most once a month, with no reward and no question before it (`askForReview`). |
| **Start-up time and size.** | Bundle 34.5 MB, of which R8's mapping file is 6.6 MB (it never reaches phones). Download 27.4 MB on every phone type (bundletool 1.18.3 `get-size total`, 27,375,737 to 27,417,872 bytes). The largest files are the six music tracks (5.3 MB), the code (4.4 MB compressed) and the open-source notices (0.6 MB). Start-up time: owner's check in Android vitals. |

### 4. Clean-up: what should not ship

| Check | This build |
| --- | --- |
| **TODO, FIXME and XXX** in `app`, `engine` and `cli`. | None left. |
| **Task IDs, developer words or placeholder text** the player can see. | The only one, "A stand-in. O-02 builds this screen.", is removed. The developer menu's texts are left out of the store bundle (search above). |
| **Unused resources, code, assets and dependencies.** | Lint's unused-resource check fails the build. A search for code nothing calls found `Grounding.liveCount` and `PaperPage`'s footer slot, both removed. Every library is used; WorkManager and Fragment are direct on purpose (Q-09). |
| **Files committed by mistake, personal details.** | None: the scripts in the repository are the documented drawing and release tools. No personal email, phone number or home path in any file; the support address is public on purpose. Four early commits, from before decision 0017, carry a personal email in their author field; removing it would mean rewriting `main`'s history, which only the owner can choose. |
| **`versionName` and `versionCode`** are right for the tag. | They come from the tag (decision 0031): `v0.9.13` gives 0.9.13 and 9013, `v1.0.0` gives 1.0.0 and 1000000. |

### The owner's checks in Play Console

- [ ] App content: the content rating questionnaire, Ads, App access, News, Health, Financial
      features, Government apps and Target audience still match [App content: the short
      answers](#app-content-the-short-answers).
- [ ] Payments Center: the Japan authorisation (Google as payment collection agent) is done, or
      its invitation is answered now. Google also asks a few questions under Japan's Installment
      Sales Act after the first sale in Japan.
- [ ] Testing > Pre-launch report of the build: no crashes.
- [ ] Android vitals for the closed test: crash rate under 1.09%, ANR rate under 0.47%, and the
      start-up time noted here.
- [ ] No SDK warning on the release's page or under Policy status.
- [ ] The support email receives mail: send one from another account.
- [ ] GitHub's Security tab: no open secret scanning alert. Code scanning: turn on CodeQL's
      default setup (Settings > Code security > Code scanning), or decide it isn't needed.
- [ ] The four early commits with a personal email: keep them, or rewrite history (no task does
      this without your word).

### Sources

All read on 13 December 2026.

- Policy announcements: [9 December 2026](https://support.google.com/googleplay/android-developer/answer/19029379),
  [29 October 2026](https://support.google.com/googleplay/android-developer/answer/18100766),
  [15 July 2026](https://support.google.com/googleplay/android-developer/answer/17134731),
  [15 April 2026](https://support.google.com/googleplay/android-developer/answer/16926792),
  [28 January 2026](https://support.google.com/googleplay/android-developer/answer/16797260),
  [9 December 2025](https://support.google.com/googleplay/android-developer/answer/16671517),
  [the list of announcements](https://support.google.com/googleplay/android-developer/announcements/13412212)
  and [the deadlines](https://support.google.com/googleplay/android-developer/table/12921780).
- Memory and code size: [the requirement](https://support.google.com/googleplay/android-developer/answer/18852573)
  and [its enforcement](https://support.google.com/googleplay/android-developer/answer/18948494).
- Japan: [verifying as a developer selling into or out of Japan](https://support.google.com/paymentscenter/answer/17595997).
- Policies: [Ads](https://support.google.com/googleplay/android-developer/answer/9857753),
  [Payments](https://support.google.com/googleplay/android-developer/answer/9858738),
  [Families](https://support.google.com/googleplay/android-developer/answer/9893335),
  [Target audience and content](https://support.google.com/googleplay/android-developer/answer/9867159),
  [Metadata](https://support.google.com/googleplay/android-developer/answer/9898842),
  [Functionality and user experience](https://support.google.com/googleplay/android-developer/answer/9898783),
  [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469),
  [User Data](https://support.google.com/googleplay/android-developer/answer/9888076),
  [Enforcement](https://support.google.com/googleplay/android-developer/answer/9899234).
- Technical: [target API](https://developer.android.com/google/play/requirements/target-sdk),
  [16 KB page sizes](https://developer.android.com/guide/practices/page-sizes),
  [Android vitals](https://developer.android.com/topic/performance/vitals),
  [in-app review](https://developer.android.com/guide/playcore/in-app-review),
  [Android 16](https://developer.android.com/about/versions/16/behavior-changes-16) and
  [Android 17](https://developer.android.com/about/versions/17/behavior-changes-17) behaviour
  changes, [core app quality](https://developer.android.com/docs/quality-guidelines/core-app-quality).
  [Google Play SDK Index](https://play.google.com/sdks) shows its search only in a browser.

## The money setup

Pinfold earns money in two ways. The **Shop** sells six cosmetics through Google Play
(`docs/design/money.md`). **Rewarded ads** come from AdMob. Each needs settings in a Google
console, and Google Play also needs a few forms about the game before anyone outside the testers
can install it. This section is the map: how the money reaches you, which console does what, and
every step in order. The clicks for each step are in a numbered Part below, or in the task named.

### How the money reaches you

**The Shop.** A player pays Google Play. Google Play adds the country's sales tax or VAT and pays
it to that country itself; the prices in money.md already include it. Google keeps its fee and
pays you the rest once a month, around the 15th, for the month before, into the bank account of
your payments profile.

Google's fee for one-time purchases on your first $1 million a year:

| Where the player is | Fee | Since |
| --- | --- | --- |
| US, UK, EU and the rest of the EEA | 10% service fee + 5% billing fee = **15%** | 30 June 2026 |
| Australia, Japan | the same | 30 September 2026 |
| South Korea, Türkiye, South Africa | the same | 31 December 2026 |
| Everywhere else | **15%** if you are enrolled in the 15% service fee tier, 30% if not, until the new fees reach them | new fees from 30 September 2027 |

Of each dollar a player pays, after the tax, you keep about 85 cents.
[Step 50](#part-10-payouts-and-taxes) checks the enrolment for the last row.

**The ads.** AdMob counts what the ads earn and pays once a month, around the 21st, when the
balance is at least $100. Before its first payment, AdMob checks who you are and mails a PIN to
your address when the balance reaches $10. [Part 10](#part-10-payouts-and-taxes) has the steps.

**Taxes.** Two different things:

- **US tax form.** Google Play and AdMob each ask for US tax information, even if you don't live
  in the US. An individual outside the US fills in a **W-8BEN** online, inside each console; it
  takes about 10 minutes. Without it, Google can hold back payments or keep up to 30% of US
  earnings.
- **Your own income tax** at home. Google does not handle it: what Google pays you is income in
  your country. Ask a local accountant once, before the first payout, how to declare it.

### The places

| Place | What it does for money | Address |
| --- | --- | --- |
| **Play Console** | The app, the Shop's six products, refunds (Order management), the store forms (App content), the testing tracks and the launch. | [play.google.com/console](https://play.google.com/console) |
| **Payments profile** | Who Google Play pays: your name and address, bank account, US tax form. Opened from Play Console > Settings > Payments profile. | [pay.google.com](https://pay.google.com/) |
| **AdMob** | The ads, Google's consent form, and AdMob's own payments: identity, address PIN, bank, US tax form. | [admob.google.com](https://admob.google.com/) |
| **Firebase and Google Analytics** | No money. They appear on the Data safety form. | [console.firebase.google.com](https://console.firebase.google.com/) |
| **GitHub Pages** | The home page that the store listing names as Pinfold's website, the privacy policy page ([Privacy](#privacy)), the terms of service page ([Terms](#terms)) and the `app-ads.txt` file AdMob checks (C-07). | `pavelya.github.io` |

Play Console's and AdMob's payment settings are separate: fill in both.

### Every step, in order

✅ means it exists in the consoles today; [What is set up](#what-is-set-up) lists the details. ⬜
means it is still to do, by the step or task named. The stages follow the road to launch: the
Shop and the ads first, then the forms that start the closed test, then the launch.

**1. Accounts and the game**

| | Step | Where | Who, how |
| --- | --- | --- | --- |
| ✅ | Developer account, identity checked | Play Console | R-01 |
| ✅ | The app Pinfold, Play App Signing, the internal testing track | Play Console | R-02, [Parts 1 to 5](#setting-it-up-from-nothing) |
| ✅ | Pinfold registered for Android developer verification: Play Console's Home page shows each app's state. | Play Console | you, one look |
| ✅ | Crash reports and analytics | Firebase | [Parts 6 and 7](#part-6-crash-reports) |
| ✅ | AdMob account, the app, the rewarded ad unit `Booster`, ads up to PG, the EU and UK consent form | AdMob | C-03, [Part 9](#part-9-ads) |

**2. The Shop can sell, and both can pay you** (wave 2, before v0.3.0)

| | Step | Where | Who, how |
| --- | --- | --- | --- |
| ✅ | Tag a release that holds the Shop (any after 24 November 2026). Play Console allows products only once it has seen a build that can sell. | GitHub | you, [Make a release](#make-a-release) |
| ✅ | Payments profile | Play Console | you, [step 34](#part-8-the-shops-products) |
| ✅ | License testers, so your test purchases cost nothing | Play Console | you, step 35 |
| ✅ | The six products and their prices by country | Play Console | you, step 36 |
| ✅ | Buy, decline, pending, restore and refund on the phone | phone, Play Console | you, steps 37 and 38 |
| ⬜ | US tax form and bank account for Google Play | Payments profile | you, [steps 48 and 49](#part-10-payouts-and-taxes) |
| ⬜ | The 15% service fee tier | Play Console | you, step 50 |
| ⬜ | AdMob's payment details, identity and US tax form. AdMob keeps a new app at "Getting ready", with few ads, until these are done. | AdMob | you, step 51 |
| ⬜ | Japan: authorise Google as your payment collection agent under Japan's Payment Services Act, from the invitation in Payments Center or Play Console (due 1 December 2026). Until it is done, Google holds every payout, from every country. After the first sale in Japan, Google also asks a few questions under Japan's Installment Sales Act. | Payments Center | you, [Before production](#before-production) |
| ✅ | The US state regulations message, so US players can opt out of personalised ads (decision 0044): **Privacy & messaging** > **US state regulations** > **Create message**, for Pinfold, in English, with the privacy policy URL of step 44. **Publish**. Before the closed-test build. | AdMob | you |
| ✅ | An age rating for each of the six products, if Play Console asks for one (decision 0044): every item suits any age | Play Console | you |

**3. The store forms** (wave 3; Play reviews them, then the closed test can start)

Everything here is in Play Console, mostly under **Policy and programs > App content** (the search
box finds it). Play shows a list of what is missing on the Dashboard.

| | Step | Who, how |
| --- | --- | --- |
| ✅ | **Privacy policy**: the page is up ([Privacy](#privacy)); its URL goes in App content. | you, [Filling in the forms](#filling-in-the-forms), step 1 |
| ✅ | **Data safety**: what the game and its libraries collect, every answer written out. | you, [Filling in the forms](#filling-in-the-forms), step 2 |
| ✅ | **Ads**: Yes, the app contains ads. | R-04 |
| ✅ | **Content rating**: the IARC questionnaire. It asks about violence, gambling, user chat, purchases; the certificate covers every country. | R-04 |
| ✅ | **Target audience and content**: 13–15, 16–17 and 18 and over; not designed for children. | R-04 |
| ✅ | **The short questions**: see [App content: the short answers](#app-content-the-short-answers). | R-04 |
| ✅ | **Store listing** in English: name, short and full description, icon, feature graphic, screenshots, video ([`docs/store/`](store/README.md)). Store settings: category Games > Board, contact email, website `https://pavelya.github.io/dots/` (C-07 needs it). | R-05 |
| ✅ | **Your public details and trader status**: your address becomes public once Pinfold sells, and the trader question is separate. Read [Your public details](#your-public-details-and-trader-status) before step 34. | you, Play Console > Developer account > About you |

**4. The closed test** (wave 4)

| | Step | Who, how |
| --- | --- | --- |
| ⬜ | Promote a build to the closed track; at least **12 testers opted in for 14 days in a row**. This rule applies to personal developer accounts made after 13 November 2023, which Pinfold's is. | R-06 |
| ⬜ | Purchase and ad safety checks on two phones | C-04 |

**5. The launch** (wave 5)

| | Step | Who, how |
| --- | --- | --- |
| ⬜ | Apply for production access (Dashboard), then a staged rollout | R-07 |
| ⬜ | Link AdMob to the public listing, check that it verifies `app-ads.txt`, and wait for AdMob's review (2 to 3 days). Until then few real ads show. | C-07, [Part 11](#part-11-after-the-launch-admob-sees-the-store) |

**6. Every month after the launch**

- Around the 15th, Google Play's payout; around the 21st, AdMob's, once it passes $100.
- When AdMob's balance first passes $10, a PIN arrives by post (up to 3 weeks). Enter it within
  4 months ([step 52](#part-10-payouts-and-taxes)), or AdMob stops the ads.
- Refund requests and orders: Play Console > **Order management**.
- Keep the monthly statements (Play Console > Download reports > Financial; AdMob > Payments) for
  your tax return.

### App content: the short answers

The answers that follow from how Pinfold is built. The longer forms: Data safety in
[Privacy](#privacy); content rating and target audience in R-04.

| Question | Answer | Why |
| --- | --- | --- |
| App access | All functionality is available without special access | No sign-in. |
| Ads | Yes, my app contains ads | Rewarded ads (C-03). |
| Advertising ID | No, the app does not use it | The manifest removes the permission (decisions 0033 and 0041). |
| Government apps | No | |
| Financial features | My app doesn't provide any financial features | The Shop sells game items; that is not a financial feature. |
| Health | My app does not have any health features | |
| News app | No | |
| Target audience | 13–15, 16–17, 18 and over | Decision 0041; a younger group brings Google's Families rules. |

### Your public details and trader status

Two separate rules decide what players see about you. Neither one gives or takes away the right to
sell: any developer account with a payments profile can sell items and show ads.

**1. Your address, because you sell.** For a personal developer account, Google Play shows your
legal name, your country and your developer email. Once the account sells (it has a payments
profile and products, from [step 34](#part-8-the-shops-products) on), Google Play shows your
**full address** too. The trader answer below doesn't change this. The address is your legal
address, from the payments profile.

**2. Trader or non-trader, under EU law.** The EU's Digital Services Act makes app stores tell
players whether an app comes from a *trader* (someone acting for a business or profession) or a
private person. You don't choose it freely and it is not a licence: it describes what you do.
Google lists signs of a trader, among them earning from **in-app purchases or ads** "on a regular
or commercial basis", but it says it can't decide for you. Ads count the same as sales here.

| | Non-trader | Trader |
| --- | --- | --- |
| Can sell items and show ads | yes | yes |
| Players in the EU and UK are told | their consumer protection rights don't apply to deals with you | you are a trader, with your self-certification |
| Shown to players | name, country, email (plus the address of rule 1) | from 1 March 2027 also your phone and address, to players everywhere |
| Needs | nothing more | a link to terms of service for each app: [Terms](#terms) |
| Risk | if Google thinks you are a trader, it asks you to confirm; a false non-trader answer can get the apps removed everywhere | |

Every developer answers by 1 February 2027, and the answer can change at any time: Play Console >
**Manage account** > **Account details** > **About you**; a trader also confirms it for each app
under App content ([Terms](#terms)). A game that sells and shows ads every day looks like a trader's.
If you are unsure, ask a local accountant or lawyer. Never enter an address that isn't yours.

**Keeping a home address private** means registering a business with its own address, opening an
organization developer account (it needs a D-U-N-S number, up to 30 days) and transferring Pinfold
to it. Decide this before step 34: once the Shop sells, the address is shown.

### The rules behind it (November 2026)

Google changes these from time to time. Each links to its source; if a console says something
different, the console is right, and this page needs fixing.

- **Fees:** 10% service fee on the first $1M a year, plus 5% billing fee, in the US, the UK and the
  EEA since 30 June 2026, other countries later
  ([Google's blog](https://android-developers.googleblog.com/2026/06/play-expanded-billing.html),
  [fees by country](https://support.google.com/googleplay/android-developer/answer/16954621),
  [service fees](https://support.google.com/googleplay/android-developer/answer/112622)).
- **US tax form** from outside the US: W-8BEN in the payments profile
  ([Play](https://support.google.com/googleplay/android-developer/answer/7163598),
  [AdMob payments](https://support.google.com/admob/answer/2772208)).
- **AdMob payments:** $100 threshold, PIN at $10 by post, 4 months to enter it
  ([thresholds](https://support.google.com/admob/answer/3001017),
  [PIN](https://support.google.com/admob/answer/2772302)).
- **AdMob for a new app:** limited ads until it is linked to its store listing and passes the
  readiness review; `app-ads.txt` at the root of the listing's website
  ([readiness](https://support.google.com/admob/answer/10564477),
  [app-ads.txt](https://support.google.com/admob/answer/9363762)).
- **Your public address** when a personal account sells
  ([account information](https://support.google.com/googleplay/android-developer/answer/13628312)),
  and the **EU trader status**, a separate question
  ([trader status](https://support.google.com/googleplay/android-developer/answer/17594752)).
- **Closed test:** 12 testers for 14 days for new personal accounts
  ([testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465)).
- **Consent form:** Google's form writes IAB TCF v2.3 answers, required since March 2026; the game's
  UMP 4.0 does this by itself ([AdMob](https://support.google.com/admob/answer/9760862)).
- **Build rules the game already meets:** target Android 16 (API 36) or newer since 31 August 2026
  (the game targets 37) ([target API](https://developer.android.com/google/play/requirements/target-sdk));
  Play Billing Library 8 or newer (the game uses 9.1, good until August 2028)
  ([Billing deadlines](https://developer.android.com/google/play/billing/deprecation-faq)).
- **Developer verification:** Play apps registered by 30 September 2026
  ([Google's blog](https://android-developers.googleblog.com/2026/06/android-developer-verification.html)).
- **US app store age laws** (Texas in force; Alabama, California, Utah and Louisiana in 2027): in
  those states the game reads Google Play's age range each time it opens and keeps it in memory
  only. Under 13: no ad offers and no Analytics. 13 to 17, or an age Google Play doesn't know yet:
  non-personalised ads only. Purchases go through Billing, where Google Play asks a parent
  ([decision 0044](decisions/0044-us-state-laws-age-range-and-ad-opt-out.md),
  [Google's page](https://support.google.com/googleplay/android-developer/answer/16569691)).

## What is set up

All of it belongs to the game's Google account (B-05), the same one in Play Console
and Google Cloud. **A task that changes anything here** (an account's rights, a project, an API, a
tester list, a secret) **updates this section in the same pull request**, so the next task starts
from what really exists.

### Play Console

[play.google.com/console](https://play.google.com/console), personal developer account (R-01).

| What | How it is set |
| --- | --- |
| Developer name | **School 25**, the series' studio (decision 0052). Google Play shows it under each app's title. |
| App | **Pinfold**, package `io.github.pavelya.pinfold`, Game, Free. The package name can never change; Free can never become paid. |
| App signing | Play App Signing: Google holds the app signing key. |
| Upload key certificate | SHA-256 `D1:DF:DE:33:F4:45:1F:F8:0F:F6:B3:82:B5:75:89:11:71:1B:38:D4:36:3E:40:A7:61:6A:B3:91:39:B8:C0:41`. Every release must be signed with this key; the workflow prints the certificate in its "Signing certificate" step. |
| Internal testing track | Every tag lands here, released at once to the testers. |
| Internal testers | Email list `Pinfold internal`: the owner's Google account. Testers join through the link on the Testers tab. |
| Users and permissions | The owner (account owner). The service account below, with one app permission on Pinfold: **Release apps to testing tracks**. Nothing else. |
| Payments profile | The owner's, personal ([step 34](#part-8-the-shops-products)). Its US tax form and bank account: [Part 10](#part-10-payouts-and-taxes). |
| Public details | Manage account > Account details > About you: the payments profile's name and address, shown on Google Play ([Your public details](#your-public-details-and-trader-status)). EU trader status: **trader**, self-certified, with a contact phone and the terms link `https://pavelya.github.io/dots/terms/` ([Terms](#terms)). From 1 March 2027 Google Play shows the phone, the address and the terms link to players everywhere. |
| Developer verification | Pinfold registered, as Play Console's Home page shows. |
| One-time products | Six, one per cosmetic of `docs/design/money.md`: `star_chart`, `neon_arcade`, `hearts_and_clubs`, `flame_and_frost`, `lasso`, `rubber_stamp`. Each has one purchase option, `buy`, at the base price ($2.99 for a theme, $0.99 for the others) with the prices of money.md's two lower-price groups set by hand, and is not sold in Russia or Belarus. Any age rating Play Console asks for: all ages (decision 0044). The game finds them by these IDs (`Cosmetic.productId`). |
| License testing | The owner's Google account, so its purchases use Google's test cards and cost nothing. |
| App content: Privacy policy | `https://pavelya.github.io/dots/privacy/`. |
| App content: Data safety | The answers of [Privacy](#privacy): six data types, all required, encrypted in transit; no accounts; no deletion requests. |
| App content: the other declarations | Contains ads. Content rating from the IARC questionnaire, one certificate for every region. Target audience 13–15, 16–17, 18 and over; not designed for children. The rest as [App content: the short answers](#app-content-the-short-answers). Trader status confirmed for Pinfold, with the terms link. |
| Main store listing | English only. Name, short and full description, icon, feature graphic, eight phone screenshots with alt texts, all from `docs/store/README.md`, and the video's YouTube URL. |
| Store settings | App type Game, category Board, tags from `docs/store/README.md`; the owner's contact email; website `https://pavelya.github.io/dots/`, the home page `site/index.html` ([GitHub](#github)). AdMob looks for `app-ads.txt` at the root of this address ([step 54](#part-11-after-the-launch-admob-sees-the-store)). |

Anything else in Play Console (closed testing, production)
is set up by the task that needs it, which then adds a row here.

### Google Cloud

[console.cloud.google.com](https://console.cloud.google.com/), the same Google account.

| What | How it is set |
| --- | --- |
| Project | `pinfold-release`, no organization. Its exact ID is in the project picker (Google adds digits when a name is taken). |
| Enabled APIs | Google Play Android Developer API. |
| Service account | `play-release` (email on its Details tab). No Google Cloud roles: its only rights are the Play Console permission above. One JSON key, stored in the Actions secret `PLAY_SERVICE_ACCOUNT_JSON`. |

This project exists for release uploads; Firebase has its own (below). A task that needs the
service account to do more adds only the Play Console permission it needs, and notes it in the
table above.

### Firebase

[console.firebase.google.com](https://console.firebase.google.com/), the same Google account.
Decision 0032.

| What | How it is set |
| --- | --- |
| Project | `pinfold`, ID `pinfold-1bc9f`, Spark plan (free). Gemini in Firebase off. Firebase made a Google Cloud project of the same name for it, with an API key named "Android key (auto created by Firebase)". |
| Android app | `io.github.pavelya.pinfold`, nickname Pinfold. Its settings file is `app/google-services.json` in the repository: public settings, not secrets. |
| Crashlytics | On. Store builds report crashes; the release workflow sends the mapping file for tagged builds. |
| Google Play link | Project settings > Integration > Google Play: linked to Pinfold. Switches: Crashlytics on (crashes can be filtered by Play track, internal or closed); App Distribution and Google Analytics off. |
| Google Analytics | Project settings > Integrations > Google Analytics: linked to the Google Analytics property below. Store builds send the events of [Analytics](#analytics). |

If games with friends are built (O-01, parked), they use this project too, and add rows here.

### Google Analytics

[analytics.google.com](https://analytics.google.com/), the same Google account. Decision 0033.

| What | How it is set |
| --- | --- |
| Account and property | Account `Pinfold`, with one property that Firebase made for the project `pinfold` when Analytics was turned on (its name is shown at the top left). One Android data stream, `io.github.pavelya.pinfold`. |
| Data retention | 2 months, the shortest. |
| Google signals | Off. |
| Granular location and device data | Off. |
| Data sharing settings | All off: no sharing with Google products, technical support, or business insights. |
| Product links | Firebase only. No Google Ads, AdMob or Play link. |
| Custom definitions | Event-scoped custom dimensions `level_name`, `level_number`, `world`, `success`, `stars`, `booster` and `puzzle_number`, so reports and explorations can use them. |

### AdMob

[admob.google.com](https://admob.google.com/), the same Google account. Decision 0041,
[Part 9](#part-9-ads).

| What | How it is set |
| --- | --- |
| App | **Pinfold**, Android, added as not on an app store yet (no store details), user metrics off. App ID `ca-app-pub-3639439691153326~3889232280`, in `app/build.gradle.kts` for every build. Once Pinfold is public on Google Play, its app settings > **Add app store details** links the listing; until AdMob has reviewed it, few real ads are served. |
| Ad unit | `Booster`, Rewarded, reward 1 `booster`, no server-side verification. ID `ca-app-pub-3639439691153326/6766356268`, used by store builds; debug builds use Google's test unit. |
| Blocking controls | Maximum ad content rating PG. |
| Privacy & messaging | Two published messages for Pinfold, in English, with the privacy policy URL `https://pavelya.github.io/dots/privacy/` ([Privacy](#privacy)): European regulations (GDPR), and US state regulations, so US players can opt out of personalised ads (decision 0044). |
| Links | None: no Firebase or Google Analytics link (decision 0033). |
| Payments | Not set up yet: [step 51](#part-10-payouts-and-taxes). |
| app-ads.txt | At `https://pavelya.github.io/app-ads.txt`, from the repository `Pavelya/pavelya.github.io` ([GitHub](#github)). AdMob verifies it once the store listing is linked. |
| Store link | Not yet: after the launch, [Part 11](#part-11-after-the-launch-admob-sees-the-store). |

### GitHub

| What | Where |
| --- | --- |
| Workflow | `store release`, `.github/workflows/release.yml`, started by a `v*` tag on `main`. The upload itself: `.github/scripts/play-upload.sh`. |
| CI check | The `test` workflow's `release-build` job builds the shrunk release on every pull request. |
| Pages | Settings > Pages, source **GitHub Actions**. The workflow `pages`, `.github/workflows/pages.yml`, publishes the folder `site/` to `https://pavelya.github.io/dots/` when it changes on `main`, or when run by hand from Actions. The site holds the home page (`site/index.html`, with the icon `site/icon.svg`), the privacy policy and the terms of service. The home page is the listing's website: the game's name and what it is, a link to the Play listing, links to the two other pages and the contact email, in the same look. |
| Site root | The public repository `Pavelya/pavelya.github.io`, Settings > Pages from the branch `main`, root. It serves the top of the address, `https://pavelya.github.io/`, and holds only `app-ads.txt` (step 54) and a README. Changes go through a pull request there. The `/dots/` site above is separate and unaffected. |
| Secrets | `UPLOAD_KEYSTORE_BASE64`, `UPLOAD_KEYSTORE_PASSWORD`, `PLAY_SERVICE_ACCOUNT_JSON`, and the POC test key's two. See [Keys and secrets](#keys-and-secrets). |

## If something goes wrong

| The run says | What to do |
| --- | --- |
| Many app tests fail with `MavenArtifactFetcher` and `FileNotFoundException` | Maven Central, where the tests download Android from, had an outage. Open the run and click **Re-run jobs** > **Re-run failed jobs**. Same tag, same version. |
| `uploadCrashlyticsMappingFileRelease` failed | Firebase didn't answer; nothing reached Google Play yet. **Re-run failed jobs**, same tag. |
| `UPLOAD_KEYSTORE_BASE64 is missing` | Step 3. |
| `Keystore was tampered with, or password was incorrect` | The two secrets don't match. Redo step 3 with the key file from a backup. |
| `Commit ... is not on main` | Delete the tag (`git push origin :v0.1.2`, `git tag -d v0.1.2`) and tag a commit of `main`. |
| `The version must look like 1.2.3` | Tags are `v` plus three numbers, for example `v0.1.2`. Delete the tag as above. |
| `version code ... has already been used` | That version was uploaded before. Tag the next patch number. |
| `The caller does not have permission` | Step 14: the service account needs Pinfold and "Release apps to testing tracks". A new invite can take up to a day to start working. |
| A warning that the release is a draft | Roll it out in Play Console: Internal testing, open the draft. |

## Keys and secrets

| What | Where | If it is lost or leaks |
| --- | --- | --- |
| App signing key | Google (Play App Signing) | Google keeps it; it never leaves Google. |
| Upload key `pinfold-upload.jks` | Actions secret `UPLOAD_KEYSTORE_BASE64`; two copies from step 4 | Make a new key (steps 1 to 3), then Play Console > App integrity > **Request upload key reset**. Google takes a few days. |
| Upload key password | Actions secret `UPLOAD_KEYSTORE_PASSWORD`; the password manager | As above. |
| Service account key | Actions secret `PLAY_SERVICE_ACCOUNT_JSON` | Delete the key in Google Cloud and make a new one (step 13.4, then step 15). |
| POC test key | Actions secrets `POC_KEYSTORE_BASE64`, `POC_KEYSTORE_PASSWORD` | Signs only test builds from GitHub, never the store app. |

## Setting it up from nothing

The whole setup, in order, from no key and no app to a release that reaches the phone by
itself. [What is set up](#what-is-set-up) shows the result. To redo one part (a new upload key, a
new service account key), follow just those steps. Each step ends with how to tell it worked.

**You need:** the Mac with the repository and the GitHub CLI signed in (`gh auth status` says
"Logged in"), the Play Console developer account, a password manager, two USB sticks (or one stick
and one other safe place) and the Android phone.

### Part 1: the upload key

The upload key proves to Google Play that a build comes from you. Google keeps the real app
signing key; the upload key only signs what you send.

**1. Make a password.** This puts a random password on the clipboard without showing it:

```sh
openssl rand -base64 24 | tr -d '\n' | pbcopy
```

Paste it (Cmd+V) into a new entry in your password manager, named "Pinfold upload key", and
save it. The clipboard still holds it for the next step.

*Worked when:* the entry is saved.

**2. Make the key.**

```sh
keytool -genkeypair -v -keystore pinfold-upload.jks -storetype PKCS12 -alias upload -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Pinfold upload"
```

It asks `Enter keystore password:`. Paste the password (Cmd+V) and press Enter. **Nothing appears
while you paste**; terminals hide passwords. It asks `Re-enter new password:`: paste and press
Enter again.

The password goes only into these hidden prompts and the password manager, never into a chat, a
document or a visible command line. If it ever shows anywhere else, delete `pinfold-upload.jks`
and start again from step 1.

*Worked when:* it ends with `[Storing pinfold-upload.jks]`, and `ls pinfold-upload.jks` prints the
name. (`.gitignore` keeps the file out of commits.)

**3. Put the key in GitHub.** The workflow reads it from two Actions secrets.

```sh
base64 -i pinfold-upload.jks | gh secret set UPLOAD_KEYSTORE_BASE64
```

That one asks nothing. The next one asks `Paste your secret:`. Paste the same password (copy it
from the password manager if the clipboard has changed) and press Enter.

```sh
gh secret set UPLOAD_KEYSTORE_PASSWORD
```

*Worked when:* `gh secret list` shows `UPLOAD_KEYSTORE_BASE64` and `UPLOAD_KEYSTORE_PASSWORD`.

**4. Back the key up, then delete it from the Mac.** GitHub never shows a secret again, so GitHub
is not a backup. Copy `pinfold-upload.jks` to two places you control: two USB sticks kept apart,
or one stick and the password manager entry, if your password manager can hold files (Bitwarden's
free plan can't). Note in the password manager entry where the copies are. Then:

```sh
rm pinfold-upload.jks
```

*Worked when:* both copies open (the file is about 4 KB), and the file is gone from the
repository folder.

**5. Check the key with a dry run.** This builds and signs the game on GitHub but sends nothing to
Google Play.

```sh
gh workflow run release.yml -f version=0.0.1
```

It prints a link to the run (`https://github.com/Pavelya/dots/actions/runs/...`). Open it: hold
Cmd and click it. The page follows the run by itself; it takes about six minutes.

*Worked when:* the run shows a green tick. Click the job **release**, then the step **Signing
certificate**: it shows `Owner: CN=Pinfold upload` and a `SHA256:` line. Copy that line's
fingerprint into the password manager entry; step 11 compares it.

### Part 2: the app in Play Console

Play Console is at [play.google.com/console](https://play.google.com/console), signed in with the
game's Google account. Its menus move around from time to time; the search box at the top finds
any page by name.

**6. Create the app.** Home > **Create app**:

- App name: `Pinfold`
- Package name: `io.github.pavelya.pinfold`, exactly, all lower case, then **Check availability**.
  It is the app's permanent ID (decision 0016) and must match the app's `applicationId`; it can
  never change, and Play refuses a bundle with any other one.
- Default language: English (United States) – en-US. (Play may suggest another English; any
  works, and it can change later.)
- App or game: **Game**
- Free or paid: **Free** (this can never change to paid; Pinfold is free, decision 0004)
- Tick both declarations, then **Create app**.

*Worked when:* Pinfold's dashboard opens.

**7. Add yourself as an internal tester.** Left menu: Test and release > Testing > **Internal
testing** > tab **Testers** > **Create email list**. Name it `Pinfold internal`, add the Google
account you use on the phone (and any other internal testers), Save. Tick the list, then **Save**.

*Worked when:* the list is ticked on the Testers tab.

### Part 3: the first release, uploaded by hand

Google Play's upload API knows an app only after its first build, so the first one goes in by
hand. The workflow builds it.

**8. Tag version 0.1.0.**

```sh
git fetch origin
```

```sh
git tag v0.1.0 origin/main
```

```sh
git push origin v0.1.0
```

A tag prints no link, so open the workflow's page instead:
[github.com/Pavelya/dots/actions/workflows/release.yml](https://github.com/Pavelya/dots/actions/workflows/release.yml).
The newest run is at the top, with the tag `v0.1.0` beside it. Click it; the page follows the run by itself.

*Worked when:* the run is green and ends with a yellow warning, "No PLAY_SERVICE_ACCOUNT_JSON
secret: nothing was uploaded". That is expected: part 5 sets it up.

**9. Download the build.**

```sh
gh run download -n pinfold-0.1.0-bundle -D ~/Downloads/pinfold-0.1.0
```

*Worked when:* `~/Downloads/pinfold-0.1.0/` holds `pinfold-0.1.0.aab`.

**10. Upload it.** Play Console > Test and release > Testing > Internal testing > **Create new
release**.

- If Play asks how to sign the app, keep **Google-generated key** (Play App Signing).
- Drag `pinfold-0.1.0.aab` into the App bundles box. Wait until it shows version 1000 (0.1.0).
- Wait until the bundle shows version code 1000 (0.1.0); until then the release name stays empty.
  Release name: `0.1.0` (the workflow names later releases the same way). Release notes:
  `First internal build.`
- **Next**. The check page shows one warning, "This App Bundle contains native code, and you've
  not uploaded debug symbols". It is expected on every release: the native code is two Google
  libraries (Compose and DataStore), shipped without symbols. Pinfold's own crash reports are
  readable through R8's mapping file.
- **Save and publish** (the button may say **Start rollout to Internal testing**).

*Worked when:* the Internal testing page shows release 0.1.0 as available to internal testers.
If Play instead lists tasks that must be finished first, note which, and stop here: those
questions belong to the release cards R-03 and R-04.

**11. Check the key Google Play saw.** Left menu: Test and release > **App integrity** > App
signing. The **Upload key certificate** SHA-256 must be the same as the fingerprint you saved in step 5.

*Worked when:* the two match.

### Part 4: install it on the phone

**12. Install from Google Play.**

1. Internal testing > tab **Testers** > **Copy link**. Send the link to the phone (email to
   yourself, for example).
2. If the phone has a Pinfold test build from GitHub, uninstall it first. It is signed with the
   test key, and Android installs an app over another only when both have the same signature.
   Its saved games are lost.
3. On the phone, signed in with the tester account, open the link, tap **Accept invite**, then
   **Download it on Google Play** and install.

The first release of a new app can take an hour or more to reach testers; until then the phone
says "Item not found". If it still does after that, check that the Play Store on the phone uses the
same Google account that accepted the invite and is on the testers list (profile picture, top
right).

*Worked when:* Pinfold opens on the phone and a game plays to the end.

### Part 5: automatic uploads

A service account is a robot Google account. The workflow signs in with it to upload builds,
so from now on a tag is enough.

**13. Create the service account.** Go to
[console.cloud.google.com](https://console.cloud.google.com/), signed in with the game's Google
account.

1. Project picker at the top > **New project**. Name: `pinfold-release`. **Create**, then select it.
2. Search box: "Google Play Android Developer API" > open it > **Enable**.
3. Left menu: IAM & Admin > **Service accounts** > **Create service account**. Name:
   `play-release`. **Create and continue**, skip the roles, **Done**.
4. Click the new account > tab **Keys** > **Add key** > **Create new key** > **JSON** >
   **Create**. A file named like `pinfold-release-1a2b3c4d5e6f.json` downloads.
5. Copy the account's email from the Details tab:
   `play-release@pinfold-release.iam.gserviceaccount.com`.

*Worked when:* the JSON file is in `~/Downloads`.

**14. Let it release Pinfold.** Play Console, the top level (not inside the app): **Users and
permissions** > **Invite new users**.

- Email: the service account's email from step 13.
- Tab **App permissions** > **Add app** > Pinfold > **Apply**. Tick **Release apps to testing
  tracks** and nothing else. **Apply**.
- **Invite user**.

*Worked when:* the service account is listed under Users and permissions.

**15. Put its key in GitHub, then delete the file.** A new key can be made at any time, so this
file needs no backup. Check the file's name first:

```sh
ls ~/Downloads/pinfold-release-*.json
```

Then, with that name:

```sh
gh secret set PLAY_SERVICE_ACCOUNT_JSON < ~/Downloads/pinfold-release-1a2b3c4d5e6f.json
```

```sh
rm ~/Downloads/pinfold-release-1a2b3c4d5e6f.json
```

*Worked when:* `gh secret list` shows `PLAY_SERVICE_ACCOUNT_JSON`.

**16. Release 0.1.1 the normal way.** Follow [Make a release](#make-a-release) with `v0.1.1`.

*Worked when:* the run is green with no warning, and Play Console's Internal testing page shows
0.1.1 without any step there. If the run's warning says the release is a **draft**, open Internal
testing, open the draft and roll it out; Google Play does this until the app is published, and the
workflow handles it each time.

### Part 6: crash reports

Firebase is Google's set of services for apps. Pinfold uses one of them, **Crashlytics**: when
the game crashes on a player's phone, it sends a report to Firebase, and you see it in the
Firebase console within minutes (decision 0032). This part creates the Firebase project and
registers the game in it. It takes about 15 minutes and costs nothing.

**You need:** the Mac's browser and the game's Google account (the one that owns Play Console).

**You don't need:** a credit card, a paid plan, a password or a GitHub secret. If Firebase offers
to upgrade to the **Blaze** plan, say no: the free **Spark** plan covers Crashlytics.

Firebase's pages change their look from time to time. If a button has a slightly different name,
pick the one that means the same thing. If a page asks something these steps don't mention, stop
and note what it says.

**17. Sign in to Firebase.**

1. Open [console.firebase.google.com](https://console.firebase.google.com/).
2. Look at the round picture in the top right corner. It must be the game's Google account. If it
   isn't, click it and choose (or add) the game's account.
3. If Firebase shows a welcome page or asks you to accept its terms, accept them.

*Worked when:* you see a page with "Welcome to Firebase" or a list of projects (empty is fine).

**18. Create the project.**

1. Click **Create a new Firebase project** (it may say **Create a project**, **Add project** or
   **Get started with a Firebase project**).
2. **Project name:** type `pinfold`. Below the name, Firebase shows a project ID such as
   `pinfold-1a2b3`; leave it as it is.
3. Tick the box that accepts the Firebase terms. If there is a second box about using Firebase for
   your trade or business, tick it too: Pinfold is a business. Click **Continue**.
4. A page about **AI assistance** (Gemini in Firebase) may appear. Switch it **off** and click
   **Continue**.
5. A page about **Google Analytics** appears. Switch **Enable Google Analytics for this project**
   **off**. The button below it changes to **Create project**. Click it.
6. Wait about half a minute. When it says the project is ready, click **Continue**.

*Worked when:* the page shows `pinfold` in the top left corner, with **Spark plan** (or
"no-cost") next to it.

**19. Register the game and download its settings file.**

1. On the project's start page, find the row of round icons under "Get started by adding Firebase
   to your app". Click the **Android** icon (the green robot). If you don't see the icons: gear
   icon next to **Project Overview** (top of the left menu) > **Project settings** > tab
   **General** > section **Your apps** > **Add app** > Android.
2. **Android package name:** type `io.github.pavelya.pinfold`, exactly: all lower case, with the
   dots. This must match the game, or nothing works.
3. **App nickname:** `Pinfold`.
4. **Debug signing certificate SHA-1:** leave it empty.
5. Click **Register app**.
6. Click **Download google-services.json**. The browser saves the file in Downloads. Don't open
   or change it.
7. The page goes on with "Add Firebase SDK" and other steps. Those are code changes, already in
   the repository: click **Next**, **Next**, then **Continue to console**.

*Worked when:* this command, in the terminal, prints the file's name:

```sh
ls ~/Downloads/google-services*.json
```

If it prints a name like `google-services (1).json`, that is fine; tell Claude the exact name.

The file holds the project's public settings, not secrets, and goes into the public repository
as `app/google-services.json`. The game can't be built without it.

**20. Link Firebase to Google Play.** This lets Crashlytics tell crashes from internal testers
apart from crashes in the closed test.

1. Click the gear icon next to **Project Overview** > **Project settings**.
2. Click the tab **Integration** (or **Integrations**).
3. On the **Google Play** card, click **Link**. A page "Google Play" opens, with the steps "Link
   Firebase to Google Play" and "Configure integration".
4. Under **Configure integration**, set the switches:
   - **Crashlytics: Share app and crash data**: **on**. This is the one we need.
   - **App Distribution**: off. It is another way to hand out test builds; Pinfold uses Google
     Play's testing tracks.
   - **Google Analytics: share in-app purchase and subscription revenue data**: off. The project
     has no Analytics.
5. Scroll down. If Firebase lists the apps of your Play Console account, choose **Pinfold**
   (`io.github.pavelya.pinfold`). Click the button at the bottom (**Link** or **Finish**). If
   Firebase asks to allow access to Play Console, allow it.

*Worked when:* the Google Play card says **Linked** (or shows **Manage** instead of **Link**).

If the card says you lack permission, check the picture in the top right again: only the account
that owns Play Console can link.

**21. Open Crashlytics once.**

1. In the left menu, open **DevOps and engagement** and click **Crashlytics**. Or type
   `Crashlytics` in **Search for products** at the top of the menu.
2. If a list of apps appears at the top, choose **Pinfold** (Android).
3. If there is a button **Enable Crashlytics**, click it. If the page instead shows a big dark
   card with an **Add SDK** button, don't click it: adding the SDK is the code change, already in
   the repository. There is nothing to click.

*Worked when:* Crashlytics shows that card (or a page that waits for data). It stays like that until a store
build with Crashlytics reaches a phone.

**22. Tell Claude.** Say "Firebase done", with the file name from step 19, and anything that
looked different from these steps. Claude puts the file in the repository, and CI builds the game
with Crashlytics.

**23. Later, after the next release: a test crash.** Once a release with Crashlytics is on your
phone from Google Play, crash it on purpose, as [A test crash](#crash-reports) explains. You need
the phone, a USB cable and `adb` on the Mac (one Homebrew command, in that section).

*Worked when:* Crashlytics lists the crash for that version.

### Part 7: analytics

This part turns on Google Analytics in the Firebase project, so store builds can report the
game's events (decision 0033), and switches off everything about ads and people. It takes about
20 minutes and costs nothing. Like Part 6, it needs only the Mac's browser and the game's Google
account; no credit card, no password, no GitHub secret.

Google Analytics is a separate site from Firebase, at analytics.google.com, with the same Google
account. Firebase creates an Analytics **account** (the top level) and in it a **property** (the
game's reports).

**24. Turn on Google Analytics in Firebase.**

1. Open [console.firebase.google.com](https://console.firebase.google.com/) and the project
   `pinfold`. Check the round picture in the top right: the game's Google account.
2. Click the gear icon next to **Project Overview** > **Project settings** > tab **Integrations**.
3. On the **Google Analytics** card, click **Enable** (it may say **Link**).
4. Firebase asks for an Analytics account. Choose **Create a new account** and name it `Pinfold`.
   (If it offers an account that already exists, don't pick it: Pinfold gets its own.)
5. **Analytics location:** the country you live in. **Data sharing settings and Google Analytics
   terms:** if there are boxes about sharing data with Google, **untick** them; tick only the box
   that accepts the terms. Click **Enable Google Analytics** (or **Save**).
6. Wait until the card says it is linked.

*Worked when:* the Google Analytics card on the Integrations tab shows **Manage** (or a property
named `Pinfold` or `pinfold`) instead of **Enable**.

Firebase may offer a new `google-services.json`. The game doesn't need it; you can skip it.

**25. Leave the Google Play link's Analytics switch off.** Same tab, the **Google Play** card >
**Manage**. The switch **Google Analytics: share in-app purchase and subscription revenue data**
stays **off**. Crashlytics stays on.

*Worked when:* the switches are as [What is set up](#firebase) says.

**26. Open Google Analytics.** Go to [analytics.google.com](https://analytics.google.com/) with
the same account. If it asks to accept terms, accept them (untick any data sharing boxes). At the
top left it shows the account and property, `Pinfold`. If it shows another, click the name and
choose `Pinfold`.

Every setting below is under **Admin**: the gear icon at the bottom left. The Admin page has two
columns or sections: **Account settings** and **Property settings**.

*Worked when:* the top left shows `Pinfold`.

**27. Keep data for 2 months.** Admin > Property settings > **Data collection and modification**
> **Data retention**. **Event data retention:** **2 months**. **Reset user data on new activity:**
off. **Save**.

*Worked when:* it shows 2 months after the page reloads.

**28. Google signals and granular data off.** Admin > Property settings > **Data collection and
modification** > **Data collection**.

- **Google signals data collection:** off (if it shows **Get started** or **Turn on**, it is off
  already; don't click it).
- **Granular location and device data collection:** off. If it asks which regions, choose **all
  regions**.
- **Ads personalization:** if it shows "Allow ads personalization" with a list of countries, turn
  it off for all.

*Worked when:* the page shows Google signals and granular location and device data as off.

**29. Data sharing off.** Admin > Account settings > **Account details** (it may say **Account
settings**). Scroll to **Data sharing settings**. Untick every box (Google products and services,
Modeling contributions and business insights, Technical support, Recommendations for your
business, Google sales experts). **Save**.

*Worked when:* every box is unticked after the page reloads.

**30. Check the links.** Admin > Property settings > **Product links**. Only **Firebase** should
show a link. If **Google Ads**, **AdMob** or **Google Play** shows one, open it and remove it.

*Worked when:* only Firebase is linked.

**31. Name the event parameters.** Google Analytics shows a parameter in reports and explorations
only once it is named here. Admin > Property settings > **Data display** > **Custom
definitions** > tab **Custom dimensions** > **Create custom dimension**. Make seven, one at a time,
each with **Scope: Event**:

| Dimension name | Event parameter |
| --- | --- |
| Level | `level_name` |
| Level number | `level_number` |
| World | `world` |
| Success | `success` |
| Stars | `stars` |
| Booster | `booster` |
| Daily puzzle number | `puzzle_number` |

For each: type the dimension name, choose **Event** as scope, type the parameter exactly as in the
right column (Google may also offer it in a list once events have arrived), **Save**.

*Worked when:* the Custom dimensions tab lists all seven.

**32. Tell Claude.** Say "Analytics done", with anything that looked different from these steps
or any setting you couldn't find.

**33. Later, after the next release: check the events.** Once a release with analytics is on your
phone from Google Play, follow [Checking events on a phone](#analytics): turn on debug mode, play a
level, and watch the events arrive in DebugView.

*Worked when:* DebugView shows `level_start` and `level_end` with the parameters of the table in
[Analytics](#analytics), and nothing else of yours.


### Part 8: the Shop's products

The Shop (C-02) sells six cosmetics through Google Play Billing. Google Play needs to know each
one: its ID, its name, its price in every country. This part makes them, and then checks a test
purchase, a refund and a restore on the phone. It takes about an hour, most of it typing prices.
It needs the Mac's browser, the game's Google account and the phone.

**Before you start.** A release with the Shop must already be on the internal testing track: tag
a release after the Shop's pull request is merged ([Make a release](#make-a-release)). Play
Console lets you make products only once it has seen a build that can sell.

**34. Make a payments profile.** It tells Google who gets the money.

1. Open [play.google.com/console](https://play.google.com/console). In the left menu of the list
   of apps (not inside Pinfold), click **Settings** > **Payments profile**.
2. If it shows a profile already, skip to step 35. Otherwise click **Create payments profile** and
   fill in your legal name and address. Players will see this address on Google Play (see
   [Your public details](#your-public-details-and-trader-status)). The bank account and the US tax form come in
   [Part 10](#part-10-payouts-and-taxes).

*Worked when:* Pinfold > **Monetize with Play** > **Products** > **One-time products** shows a
**Create one-time product** button instead of a request for a payments profile.

**35. Make your account a license tester.** Purchases by a license tester use Google's test cards
and cost nothing.

1. Same left menu of the list of apps: **Settings** > **License testing**.
2. Tick the email list **Pinfold internal** (or add the game's Google account by hand).
3. **License response:** `RESPOND_NORMALLY`. **Save changes**.

*Worked when:* the list is ticked after the page reloads.

**36. Make the six products.** Pinfold > **Monetize with Play** > **Products** > **One-time
products** > **Create one-time product**. Make one for each row, one after the other. The product
ID can never change or be used again, so copy it exactly.

| Product ID | Name | Description | Base price |
| --- | --- | --- | --- |
| `star_chart` | Star chart | A theme: gold stars and ice-blue comets on a chart of the sky. | 2.99 USD |
| `neon_arcade` | Neon arcade | A theme: magenta and cyan pieces, with rings of neon light. | 2.99 USD |
| `hearts_and_clubs` | Hearts and clubs | Pieces: hearts for one side, clubs for the other. | 0.99 USD |
| `flame_and_frost` | Flame and frost | Pieces: flames for one side, snowflakes for the other. | 0.99 USD |
| `lasso` | Lasso | Rings: a rope thrown round the area and pulled tight. | 0.99 USD |
| `rubber_stamp` | Rubber stamp | Rings: a double line, and the area stamped down at once. | 0.99 USD |

For each product:

1. **Product ID**, **Name** and **Description** from the table. Leave any tax or category
   settings as Play Console suggests (a digital game item).
2. Under **Purchase options**, add one: ID `buy`, type **Buy** (a one-time purchase, not a rent).
   If it offers **Backwards compatible**, tick it.
3. **Set prices** (it may say **Price** or **Set price**): the default price in US dollars from the
   table. Play Console fills in every country from it.
4. Change the countries of money.md's two lower-price groups by hand: open
   `docs/design/money.md`, section "Prices by country", and type each country's price from the
   "set" columns (the theme columns for the two themes, the others for the four others). That is
   18 countries per product. If Play Console shows a currency other than the table's for a
   country, or a price of its own far from the table's "Google Play's price", type the group's
   share of what Play Console shows (70% for central Europe, 40% for the lower prices) and write
   down the country; Claude fixes the table.
5. **Availability** (or **Countries / regions**): Russia and Belarus not available (decision
   0043 explains Belarus). They may be unavailable already; leave them so.
6. **Save**, then **Activate**.

*Worked when:* the One-time products page lists six products, each **Active**.

**37. Buy, use and restore on the phone.** Install the newest internal release from Google Play
(the testers' link on the Testers tab) and open the game with the game's Google account.

1. Open the Shop. *Worked when:* Star chart shows a price in your currency and "Or earn".
2. Open Star chart, **Buy for …**. Google Play's purchase screen says it is a test; choose **Test
   card, always approves**. *Worked when:* the preview says **Owned** and offers **Use it**. Tap it:
   the board is drawn in Star chart.
3. Open Neon arcade, **Buy for …**, choose **Test card, always declines**. *Worked when:* the
   preview says the purchase didn't go through and offers **Retry**.
4. Buy Lasso with **Slow test card, approves after a few minutes**. *Worked when:* the preview
   says **Payment pending**, and a few minutes later (reopen the Shop) Lasso is **Owned**.
5. Uninstall the game and install it again from Google Play. Open the Shop. *Worked when:* Star
   chart and Lasso are still **Owned** (the saved progress came back with Android's backup; the
   purchases came back from Google Play).

**38. Refund one.** Play Console > **Order management**. Find the test order for Lasso, open it,
**Refund**, and tick **Remove entitlement** (it may say "revoke access"). Then close the game on
the phone and open it again, and open the Shop.

*Worked when:* Lasso shows its price again, and if Lasso was in use, the rings are Standard again.
(With 70 stars or more from the campaign, Lasso stays: it is earned as well.)

**39. Tell Claude.** Say "Shop products done", with anything that looked different from these
steps, any country whose price you had to work out yourself (step 36.4), and what each check in
steps 37 and 38 showed.

### Part 9: ads

The rewarded ads (C-03) need an AdMob account with the game's app, one ad unit, and Google's
consent form for the EU and the UK. This part makes them. It takes about 30 minutes and costs
nothing. It needs the Mac's browser and the game's Google account; no credit card, no password,
no GitHub secret. AdMob's pages change their look from time to time: if a button has a slightly
different name, pick the one that means the same thing. If a page asks something these steps
don't mention, stop and tell Claude what it asks.

**40. Make the AdMob account.**

1. Open [admob.google.com](https://admob.google.com/) and sign in with the game's Google account.
   Check the round picture in the top right.
2. Click **Get started** (or **Sign up**). **Country:** where you live. **Time zone:** yours.
   **Billing currency:** your currency. Accept the terms. If it asks about emails with tips,
   answer as you like.
3. AdMob may ask for payment details now; you can skip them here. [Step 51](#part-10-payouts-and-taxes)
   fills them in, before the launch: AdMob serves few ads until they are done.

*Worked when:* AdMob shows its home page with **Apps** in the left menu.

**41. Add the game.**

1. **Apps** > **Add app** (it may say **Add your first app**).
2. **Platform:** Android. **Is the app listed on a supported app store?** **No**: Pinfold is on
   internal testing only. AdMob links the store listing later, once the game is public (its app
   page then offers **Add app store details**).
3. **App name:** `Pinfold`. **User metrics:** off (Pinfold has its own analytics, decision 0033).
   **Add app**.
4. The next page shows the **App ID**, which looks like `ca-app-pub-1234567890123456~1234567890`.
   Copy it into a note.

*Worked when:* **Apps** lists Pinfold, and you have its App ID.

**42. Make the ad unit.**

1. Pinfold > **Ad units** > **Add ad unit** > **Rewarded** > **Select**.
2. **Ad unit name:** `Booster`. **Reward settings:** amount `1`, item `booster`. Leave
   server-side verification off, and leave every advanced setting as AdMob suggests.
3. **Create ad unit**. The page shows the **Ad unit ID**, which looks like
   `ca-app-pub-1234567890123456/1234567890` (a slash, not a tilde). Copy it into the note.
4. **Done**. Don't follow AdMob's steps to add code: Claude does that.

*Worked when:* Pinfold's **Ad units** lists `Booster`, Rewarded.

**43. Only ads for everyone up to PG.** **Blocking controls** in the left menu > **All apps** (or
**Content**) > **Maximum ad content rating:** **PG**. **Save**. The game asks for the same with
every ad.

*Worked when:* the page shows PG after it reloads.

**44. The consent form for the EU, the EEA and the UK.**

1. **Privacy & messaging** in the left menu > **European regulations** (it may say **GDPR**) >
   **Create message**.
2. **Apps:** Pinfold. **Languages:** English. **Consent options:** **Consent** and **Manage
   options** (the default). Turn on **Close (do not consent)** if it is offered, so a player can
   say no as easily as yes.
3. **Privacy policy URL:** `https://pavelya.github.io/dots/privacy/`, the page of
   [Privacy](#privacy).
4. **Ad partners:** leave Google's commonly used ad technology providers as suggested.
5. **Publish**.
6. On the European regulations page, open **Settings** (a gear or a tab). If there is a switch
   about **consent mode** or **Google Analytics for Firebase**, turn it **on**: it lets the
   player's answer reach Analytics. Save.

*Worked when:* the European regulations page lists a published message for Pinfold.

**45. Don't link AdMob to Firebase.** If AdMob offers to link the app to Firebase or Google
Analytics, skip it (decision 0033: no AdMob link).

**46. Tell Claude.** Say "AdMob done", with the App ID and the Ad unit ID from your note (they
are not secrets: every copy of the game holds them), and anything that looked different from these
steps. Claude puts them in `app/build.gradle.kts` and adds AdMob to [What is set up](#what-is-set-up).

**47. Later, on the phone: the checks.** Once Claude's change is merged, follow [Ads](#ads): the
checks on a debug build, and after the next release the check that nothing leaves the phone
before the answer.

### Part 10: payouts and taxes

Google Play and AdMob each need to know where to send money and get a US tax form from you. This
part does both, in about 45 minutes. It needs the Mac's browser, the game's Google account, your
bank account's details (IBAN and SWIFT/BIC outside the US), and your passport or ID card for
AdMob's identity check. Do it before the launch, ideally right after Part 8.

Both consoles ask questions in their own words. Answer them for yourself, an individual. If a
question is about a company, you have none. If a question doesn't fit, stop and tell Claude what
it asks. Nothing here is a secret Claude needs: never paste a bank number or a tax ID in a chat.

**48. The US tax form for Google Play.**

1. Play Console, the list of apps (not inside Pinfold): **Settings** > **Payments profile**. It
   opens your payments profile (it may open pay.google.com in a new tab).
2. Find **United States tax info** (it may be under **Settings**, or a card named **Tax info**).
   Click **Manage tax info** (or **Add tax info**).
3. Answer: **Individual**. **Are you a US person?** **No** (unless you are a US citizen, green card
   holder or US resident). The form it chooses is the **W-8BEN**.
4. Fill in your name, country of citizenship, your home address. **Foreign tax ID:** the tax
   number your country gives you. If it asks about a **tax treaty**, answer for your country; the
   form explains each choice.
5. Check the summary, sign with your name, **Submit**.

*Worked when:* the tax info shows **Approved** (it may say **Accepted** or **Verified**), maybe
after a day.

**49. The bank account for Google Play.** Same payments profile > **Payment methods** (or **How
you get paid**) > **Add payment method** > **Bank account**. Type the account holder's name
exactly as the bank has it, the IBAN and the SWIFT/BIC. **Save**. Google may send a small test
deposit and ask for its amount a few days later; then enter it there.

*Worked when:* the bank account is listed as the payment method, verified.

**50. The 15% service fee tier.** In the countries where Google's new fees haven't started yet
(see [How the money reaches you](#how-the-money-reaches-you)), the fee is 15% only for developers
enrolled in this tier. Play Console's search box: type `service fee`. If a page offers to enrol in
the 15% service fee tier (it may ask you to create an **account group**: Pinfold's account alone),
do it. If the page says you are enrolled already, or no such page exists any more, there is
nothing to do.

*Worked when:* Play Console shows you enrolled, or has no enrolment to offer.

**51. AdMob's payments.** [admob.google.com](https://admob.google.com/) > **Payments** in the left
menu (or the gear > **Payments**).

1. **Payments info**: account type **Individual**, the payee's name exactly as on the bank
   account, and your address. The PIN of step 52 comes to this address.
2. **Verify identity**, when AdMob asks: it shows its steps, usually a photo of your passport or ID
   card. It can take a few days.
3. **Add payment method** > **Bank transfer** (wire transfer): the same bank details as step 49.
4. **Tax info** (under **Payments** > **Settings** > **Manage settings**, or a red notice at the
   top): the same answers as step 48. AdMob makes its own W-8BEN.

*Worked when:* **Payments** shows no red notice, except later the PIN. In **Apps**, Pinfold no
longer says that payment details are missing.

**52. Later: the PIN.** When AdMob's earnings reach $10, it mails a PIN to the address of step 51.
It takes up to 3 weeks. AdMob > **Payments** > **Verify** > type the PIN.

*Worked when:* the notice about address verification is gone. Enter it within 4 months, or AdMob
stops showing ads.

**53. Tell Claude.** Say "Payouts done", with anything that looked different from these steps.
Claude adds the payments rows to [What is set up](#what-is-set-up).

### Part 11: after the launch, AdMob sees the store

AdMob shows a new app only a few real ads until it knows the app's public store listing and has
reviewed it. This part does that once Pinfold is public on Google Play (R-07). It takes 15 minutes,
then a few days of waiting. The file of step 54 is in place before the launch; steps 55 and 56 need
the public listing.

**54. app-ads.txt.** It is a one-line text file that tells advertisers which AdMob account may
sell ads in Pinfold. AdMob reads it at the root of the website named in Pinfold's store listing
(Store settings > Website, R-05). For `https://pavelya.github.io/dots/` that is
`https://pavelya.github.io/app-ads.txt`, not under `/dots/`. GitHub serves that address only from a
repository named `pavelya.github.io`: that is `Pavelya/pavelya.github.io` ([GitHub](#github)), and
its `app-ads.txt` holds the line:

```text
google.com, pub-3639439691153326, DIRECT, f08c47fec0942fa0
```

AdMob > **Apps** > **View all apps** > tab **app-ads.txt** shows the same line for the account.

*Worked when:* opening `https://pavelya.github.io/app-ads.txt` in the browser shows the line.

**55. Link the store listing.** Wait until Pinfold can be found on Google Play (a day or two after
the launch, up to a week for AdMob to see it). AdMob > **Apps** > Pinfold > **App settings** >
**Add app store details** (it may say **Add store**). Search for Pinfold, choose the one with the
package `io.github.pavelya.pinfold`, **Add**. **User metrics** stays off.

*Worked when:* Pinfold's App settings show the Google Play listing.

**56. App verification and review.** Same page: if it shows **app-ads.txt** as not verified, click
**Check for updates** (or **Verify app**). The readiness review then starts by itself and takes 2
to 3 days.

*Worked when:* Pinfold's status in **Apps** is **Ready**, and app-ads.txt shows as verified. Tell
Claude, who updates [What is set up](#what-is-set-up).

The setup is finished; from now on, [Make a release](#make-a-release).
