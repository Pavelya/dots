# 0060: Accounts and keys: what each game has of its own

**Date:** 2026-12-11 · **Status:** accepted

## Context

Each game ships as its own Play app (decision 0051) under the developer name School 25 (decision
0052). Pinfold's release setup is listed in `docs/release.md`, "What is set up": a Play Console
developer account, a Google Cloud project for uploads, a Firebase project, a Google Analytics
account, an AdMob account, a site and the GitHub Actions secrets. All of it belongs to the game's
Google account (B-05). This record decides, for each of them, whether a new game gets its own or
shares Pinfold's. Sixth Stone is the first new game; its slug is `sixthstone` (decision 0056).

### What Google says

Read on 2026-12-11.

**AdMob allows one account.** Account issues FAQ
([answer 9686306](https://support.google.com/admob/answer/9686306)): "Each user may only have one
AdMob account at any given time. Duplicate accounts aren't allowed." Common onboarding issues
([answer 9905175](https://support.google.com/admob/answer/9905175)): "Google only allows one account
per publisher." Apps are added to the account one by one
([answer 9989980](https://support.google.com/admob/answer/9989980)). On `app-ads.txt`
([answer 9363762](https://support.google.com/admob/answer/9363762)): the line holds "the publisher /
account ID", the file goes "to the root directory of your developer website", and "AdMob updates
the status for all apps that share the same app-ads.txt file."

**Firebase advises a project per app.** Understand Firebase projects
([firebase.google.com/docs/projects/learn-more](https://firebase.google.com/docs/projects/learn-more)):
"You should ensure that all Firebase Apps within a single Firebase project are platform variants of
the same application from an end-user perspective." And: "All Firebase Apps registered to the same
Firebase project are associated with the same Google Analytics property". General best practices
([dev-workflows/general-best-practices](https://firebase.google.com/docs/projects/dev-workflows/general-best-practices)):
"Connecting several different logically independent apps or websites to a single Firebase project
(often called "multi-tenancy") is not recommended."

**Google Analytics: one account, a property per game.** Account structure
([answer 9679158](https://support.google.com/analytics/answer/9679158)): "In general, you should set
up one account per company and one property per brand or business unit". Its example for games:
"One Firebase project for each game. Each project is linked to the related property." Data sharing
settings are changed under Admin > Account > Account details
([answer 1011397](https://support.google.com/analytics/answer/1011397)), so they hold for every
property in the account.

**Play App Signing: each app chooses its key.** Use Play App Signing
([answer 9842756](https://support.google.com/googleplay/android-developer/answer/9842756)): Google
generates the app signing key unless the developer chooses otherwise, and one choice is "Use the
same key as another app in this developer account". The page warns about that choice: "if you use
the same key across multiple apps to share data, those older Android versions will only recognize
the legacy key". On upload keys: "For maximum security, your upload key and app signing key should
be different", and a lost upload key is replaced per app with "Request upload key reset". Neither
this page nor [developer.android.com's signing guide](https://developer.android.com/studio/publish/app-signing)
says whether one upload key may serve several apps. Sharing a signing key, the guide says, lets
apps "share code and data in a secure manner"; our games share none.

**Play Console: one account, rights per app.** Users and permissions
([answer 9844686](https://support.google.com/googleplay/android-developer/answer/9844686)):
"Account permissions: Apply to all apps in your developer account." "App permissions: Apply only to
the selected app." License testers are set under Manage account > Play apps settings > License
testing ([answer 6062777](https://support.google.com/googleplay/android-developer/answer/6062777)),
for the whole account. The contact email is set per app, in each app's Store settings
([answer 9859152](https://support.google.com/googleplay/android-developer/answer/9859152)).

**Developer verification is automatic for a new Play app.**
([developer.android.com, Play Console guide](https://developer.android.com/developer-verification/guides/google-play-console)):
"For new apps, when you create an app in the Google Play Console, Google Play automatically
registers the package name and links it to your account."

**GitHub.** Any workflow in the repository can read any of its Actions secrets. So a second
service account, or a second copy of the test key, would not keep one game's workflow from
another game's secret.

## Decision

**1. A new game shares the accounts and has its own app in each.** One Google account, one Play
developer account, one Google Cloud project with one service account, one Google Analytics account,
one AdMob account, one site and one GitHub repository. In them, each game has its own Play app, its
own signing keys, its own Firebase project, its own Analytics property, its own AdMob app and ad
unit, and its own pages.

**2. The table.** "Shared" means Sixth Stone uses Pinfold's as it is, at most with one more app
ticked. "Own" means a new one, made by R-20.

| What | Own or shared | Why |
| --- | --- | --- |
| **Google account** that owns the consoles (B-05) | Shared | Play Console, AdMob, Firebase and Google Cloud all belong to it. AdMob allows one account, and Play has one developer account |
| **Support email** `pinfoldsupport@gmail.com` | Shared (the owner chose) | One inbox to read. It is set in each app's Store settings and named on each game's privacy page (decision 0059) |
| **Play developer account** | Shared | Paid once (decision 0054); its developer name, School 25, shows under every game (decision 0052) |
| Developer name, payments profile, tax form and bank, public details, EU trader status | Shared | They belong to the developer account, not to an app. Trader status is confirmed again for each app, with its own terms link (decision 0059) |
| License testers | Shared | Set for the whole account |
| **Play app** | Own: **Sixth Stone**, package `io.github.pavelya.sixthstone`, Game, Free | One app per game (decision 0051). The package follows Pinfold's, `io.github.pavelya.<slug>`, which needs no domain (decision 0019). It can never change |
| Developer verification | Own, automatic | Play registers a new app's package name when the app is created |
| **App signing key** | Own, generated by Google (Play App Signing's default) | "Use the same key as another app" is for apps that share data; ours share none, and one key would tie the games together for good |
| **Upload key** and its password | Own: `sixthstone-upload.jks` | A lost or leaked key is reset per app, so with its own key only that game waits for the reset. Its own backups, as for Pinfold's (`release.md`, Part 1) |
| Internal testers list | Own: `Sixth Stone internal` | Lists belong to the account, but each game's testers can differ. Its closed test needs its own 12 testers for 14 days (`shared-core.md`) |
| One-time products | Own | Each game sells its own cosmetics (decision 0053) |
| **Google Cloud project** `pinfold-release` and the Play Developer API | Shared | It only holds the service account. Its ID can't change, so its name stays |
| **Service account** `play-release` and its JSON key | Shared, with one more app permission: **Release apps to testing tracks** on Sixth Stone | App permissions are per app. A second account would add a key to rotate but would not keep the games apart, since every workflow in the repository can read every secret |
| **Firebase project** | Own: `sixthstone`, Spark plan | Firebase advises against unrelated apps in one project, and every app in a project lands in one Analytics property. Each game's crashes and events stay apart (decisions 0032, 0033) |
| Crashlytics and the Google Play link | Own, in its Firebase project | They are set per project, the same way as Pinfold's |
| `google-services.json` | Own, in the game's app module | Firebase makes one per app. Public settings, not secrets (decision 0032) |
| **Google Analytics account** | Shared, renamed from `Pinfold` to `School 25` | Google advises one account per company. Its data sharing settings, all off, then hold for every game |
| Google Analytics property | Own, made by Firebase when Analytics is turned on | One property per Firebase project. Set the same as Pinfold's: 2 months, signals off, granular data off, only the Firebase link (decision 0033), with custom definitions for its own events |
| **AdMob account**, its payments and its blocking controls | Shared | Google allows one account. Pinfold's maximum ad rating, PG, is set for all apps, so it covers every game (decision 0041) |
| AdMob app and rewarded ad unit | Own | Each app has its own app ID, unit and privacy address (decision 0059) |
| AdMob consent messages (European regulations, US state regulations) | Shared | Each game's app is ticked in the same two messages (decision 0059) |
| `app-ads.txt` at `pavelya.github.io/app-ads.txt` | Shared, unchanged | Its one line names the AdMob account, so it serves every app of that account whose listing names a website on the domain |
| Site and the `pages` workflow | Shared | One site, a privacy policy and terms page for each game (decision 0059) |
| **Actions secrets for the upload key** | Own: `SIXTHSTONE_UPLOAD_KEYSTORE_BASE64`, `SIXTHSTONE_UPLOAD_KEYSTORE_PASSWORD` | One upload key per game. Pinfold's become `PINFOLD_UPLOAD_KEYSTORE_BASE64` and `PINFOLD_UPLOAD_KEYSTORE_PASSWORD` (R-18) |
| `PLAY_SERVICE_ACCOUNT_JSON` | Shared, same name | One service account |
| `POC_KEYSTORE_BASE64`, `POC_KEYSTORE_PASSWORD` (the test key) | Shared, same names | They sign only CI test builds, never a store app. Two games with different package names can share it |
| Password manager | Shared, an entry per key | One vault for every account and key |

**3. The rule for a later game.** The same as Sixth Stone: its slug in every own name above (the
package `io.github.pavelya.<slug>`, the Firebase project `<slug>`, the upload key `<slug>-upload.jks`
and the secrets `<SLUG>_UPLOAD_KEYSTORE_BASE64` and `<SLUG>_UPLOAD_KEYSTORE_PASSWORD`, with the slug
in capitals). It shares the support email unless its own record says otherwise.

## Consequences

- R-20 sets up Sixth Stone's own items from the checklist in its card. The owner does the console
  steps; nothing shared needs a change except one more app permission for the service account and
  the Analytics account's new name.
- R-18 renames Pinfold's two upload-key secrets with the `PINFOLD_` prefix, and keeps
  `PLAY_SERVICE_ACCOUNT_JSON` and the test key as they are.
- A-59 uses the package `io.github.pavelya.sixthstone` and the `google-services.json` and AdMob IDs
  R-20 records.
- R-21 names `pinfoldsupport@gmail.com` on Sixth Stone's privacy page, and gives its AdMob app its
  own privacy address. `app-ads.txt` needs no new line.
- A leaked service account key reaches every game's testing tracks, never production: its only right
  is "Release apps to testing tracks". The fix is one new key, as today (`release.md`, step 13.4).
- A game ever handed to someone else leaves with its own app, keys, Firebase project and AdMob app.
  The shared accounts stay.
- A game ever made for children (Families) needs a new record: its ads and Analytics rules differ
  (decision 0059).
