# 0059: Privacy policy and terms: a page for each game

**Date:** 2026-12-11 · **Status:** accepted

## Context

Pinfold has three web pages, in `site/`, published by the `pages` workflow at
`pavelya.github.io/dots/`:

- the privacy policy, [`/dots/privacy/`](https://pavelya.github.io/dots/privacy/) (R-03). Play
  Console, AdMob's consent messages and the game's Settings > Privacy link to it;
- the terms of service, [`/dots/terms/`](https://pavelya.github.io/dots/terms/) (R-09). Play's
  trader declaration links to it;
- the home page, [`/dots/`](https://pavelya.github.io/dots/), the website in Pinfold's listing.

Each game ships as its own app (decision 0051), so each has its own listing, Data safety form,
AdMob app and trader confirmation. This record decides whether one privacy policy and one terms
page serve every game, or each game has its own. The repository keeps its name, so every address
stays under `pavelya.github.io/dots/`.

### What the games collect

Both games are for teens and adults: Pinfold by decisions 0005 and 0041, Sixth Stone by its own
decision 0002, which follows Pinfold's 0005, 0041 and 0044. Neither has accounts or online play.

| | Pinfold | Sixth Stone (planned) |
| --- | --- | --- |
| Libraries that send data | Firebase Crashlytics, Google Analytics for Firebase, Google AdMob with Google's consent form. Billing, In-App Review and Play Age Signals send nothing to declare | The same libraries, from `core:app` (move 14), in its own Firebase project and AdMob app |
| Game events | Levels, boosters, daily puzzles, purchases (decision 0033) | The same kinds of event, in its own words: its levels, its charms, its puzzles |
| Shop | Themes, piece styles, ring effects | Its own cosmetics (decision 0053): piece styles and line effects |
| Kept on the phone | Campaign, stars, boosters, daily puzzles, Stats, settings, saved games | Its own campaign, charms, puzzles, Stats and settings |
| Audience | 13 and over; under 13 gets no ads and no Analytics (decision 0044) | The same |

The libraries, the audience and the rules are the same. What each page has to say differs: the
game's name, its events, its Shop, its boosters or charms, its Settings paths and its own Data
safety answers.

### What Google says

Read on 2026-12-11.

**Google Play, User Data policy**
([answer 10144311](https://support.google.com/googleplay/android-developer/answer/10144311)):

> "All apps must post a privacy policy link in the designated field within Play Console, and a
> privacy policy link or text within the app itself."

> "The privacy policy must, together with any in-app disclosures, comprehensively disclose how your
> app accesses, collects, uses, and shares user data, not limited by the data disclosed in the Data
> safety section."

It must include "Developer information and a privacy point of contact or a mechanism to submit
inquiries", the types of data and "any parties with which any personal or sensitive user data is
shared", "Secure data handling procedures", "The developer's data retention and deletion policy",
and "Clear labeling as a privacy policy (for example, listed as "privacy policy" in title)".

> "The entity (for example, developer, company) named in the app's Google Play store listing must
> appear in the privacy policy or the app must be named in the privacy policy."

Its key considerations add: "Include your app name and company details in the policy." On the
Data safety section: "The information in this section must consistently match your app's privacy
policy disclosures."

**Play Console Help, Prepare your app for review**
([answer 9859455](https://support.google.com/googleplay/android-developer/answer/9859455)):

> "You must link to a privacy policy on your store listing and within your app, even if your app
> doesn't access personal or sensitive user data or target children."

To prevent review delays, the policy:

> "applies specifically to your app, covers user privacy, and comprehensively discloses how your app
> collects, uses, and shares user data, including the types of parties with whom it is shared."

> "It is hosted on an active, publicly accessible URL (starting with `http://` or `https://`) with a
> valid SSL certificate."

> "It is accessible worldwide without geographical restrictions, geofencing, or login requirements."

> "It is displayed on a standard, non-editable webpage (not a PDF or downloadable file)."

**Neither page says whether one address may serve several apps.** Nothing allows it and nothing
forbids it. A shared page meets "the app must be named" if it names every game. "Applies
specifically to your app" and "Include your app name" read most simply as one page for one app.

**AdMob, privacy policy address**
([answer 10113106](https://support.google.com/admob/answer/10113106)): the address is set for each
app, in the list of apps.

> "When you add or update the privacy policy URL of an app, the URL will be updated in any existing
> messages. It will also be added to new messages that you create."

Its steps end with "Enter your app's privacy policy URL." The European regulations message
([answer 10113207](https://support.google.com/admob/answer/10113207)) and the US state regulations
message ([answer 10860309](https://support.google.com/admob/answer/10860309)) each have the step
"Select the apps in which this message will be displayed", then "Select the desired apps." So one
message can serve several apps, and each app brings its own privacy address.

**Google Play, EU trader status**
([answer 17594752](https://support.google.com/googleplay/android-developer/answer/17594752)): the
trader status is set once for the account, then confirmed app by app.

> "If you are a trader, confirm the trader status for each app in your portfolio."

> "You will also be asked to provide the link to the terms of service for each of your apps."

From 1 March 2027 players see "**Terms of Service**: A link to your app's Terms of Service, if you
provided one." The page says nothing about what the terms must contain, or whether one page may
serve several apps. "This declaration must be completed by February 1, 2027".

**If a game is ever for children.** Google Play's Families policy
([answer 9893335](https://support.google.com/googleplay/android-developer/answer/9893335)) and its
data rules ([answer 11043825](https://support.google.com/googleplay/android-developer/answer/11043825))
then apply to that app: "Apps must have a privacy policy that accurately reflects data collection
and handling practices"; "Apps that target both children and older audiences must not transmit
AAID, SIM Serial, Build Serial, BSSID", and more identifiers, from children or users of unknown age;
"If your app is for a mixed audience, you must include a neutral age screen"; ads only from
certified ad SDKs, never personalised; and SDKs "approved for use in child-directed services".
That game's privacy policy would change a lot. The others' would not.

### The two choices

| | One page for every game | A page for each game |
| --- | --- | --- |
| What Google asks | Allowed if every game is named; nothing says it isn't | The plainest reading of "applies specifically to your app" |
| What a player reads | "In Pinfold … In Sixth Stone …" wherever the games differ | Only their own game |
| A change in one game (a new event, a new Shop kind) | Re-dates the page for every game, and must be checked against every game's Data safety form | Changes one page and one form |
| A game for children (Families) | One page holds two sets of rules | Only that game's page changes |
| Trader terms | One link given for every app | A link for each app, as Play asks |
| AdMob | Every app gets the same address | Each app gets its own address; it is set per app anyway |
| Work | One page to keep | A page to write per game, from the last one |
| Pinfold's addresses | Unchanged | Unchanged |

## Decision

**1. Each game has its own privacy policy and its own terms of service.** Each page names only its
game, in its title and its first line, and School 25 as its maker (decision 0052). It says what
that game keeps, sends and sells, in that game's words. Its Data safety answers say the same
thing.

**2. The addresses.** Pinfold keeps the ones it has, since shipped builds, Play Console, AdMob and
the trader declaration use them. Every later game's pages go under its slug (decision 0056):

| Game | Privacy policy | Terms of service | Home page (the listing's website) |
| --- | --- | --- | --- |
| Pinfold | `pavelya.github.io/dots/privacy/` | `pavelya.github.io/dots/terms/` | `pavelya.github.io/dots/` |
| Sixth Stone | `pavelya.github.io/dots/sixthstone/privacy/` | `pavelya.github.io/dots/sixthstone/terms/` | `pavelya.github.io/dots/sixthstone/` |
| A later game | `pavelya.github.io/dots/<slug>/privacy/` | `pavelya.github.io/dots/<slug>/terms/` | `pavelya.github.io/dots/<slug>/` |

The files are `site/<slug>/privacy/index.html`, `site/<slug>/terms/index.html` and
`site/<slug>/index.html`. The same `pages` workflow publishes them with the rest of `site/`.

**3. The pages are the game's.** The `site/` folder and its workflow are the core's. Each game's
pages belong to that game, the way decision 0058 gives `site/icon.svg` to Pinfold. A game's pages
use its own paper and inks, with the same layout and sections as Pinfold's. Like Pinfold's, they
load nothing from elsewhere.

**4. Each game's checks.** Each game has its own `PrivacyPolicyTest` and `TermsPageTest`. They read
its own pages, its own app's libraries, its own link in the app (`privacy_policy_url`) and its own
Data safety answers (the "Privacy" section of its release notes).

**5. AdMob: one set of consent messages.** A new game's AdMob app gets its own privacy address in
AdMob's list of apps, and is ticked in the European regulations message and the US state
regulations message Pinfold already uses. The wording of the messages is the same for every game.

**6. Play Console, for each app:** App content > Privacy policy gets the game's own privacy
address, and the trader confirmation gets its own terms address.

**7. Pinfold's pages don't change.** Their addresses and text stay as they are. The home page at
`/dots/` stays Pinfold's.

## Consequences

- R-21 writes Sixth Stone's pages and checks, following the steps in its card. Every later game's
  launch card does the same for its slug.
- A change to what one game collects or sells changes only that game's page and form. A change to
  a shared library (a new Firebase version that sends something new, say) changes every game's
  page and form in the same pull request. Each game's check fails until it does.
- A game that turns to children (Families) needs a new decision, as Sixth Stone's decision 0002
  says. Only its own page and form change with it.
- `app-ads.txt` stays at `pavelya.github.io/app-ads.txt`, the root of the domain every game's
  website is on. It serves every game while they share one AdMob account (R-17).
- Each page names a contact address, Google's "privacy point of contact". Whether Sixth Stone
  shares Pinfold's email or has its own is R-17's to decide.
- If the site ever moves (a domain of our own, decision 0019), every game's addresses change on
  the same day in Play Console, AdMob and the trader confirmations.
