# 0044: US state laws: read Play's age range, offer the ad opt-out

**Date:** 2026-11-29 · **Status:** accepted

## Context

Decision 0041 settled consent and age for ads, but only for Europe and the UK. Two kinds of US
state law reach Pinfold too, because it sells items and shows ads to teens and adults.

**App store age laws.** Under these laws, the app store checks each player's age, asks a parent
before a minor downloads or buys, and tells the app the player's age range. The app must then use
that age range.

| State | Developers' duties start | Notes |
| --- | --- | --- |
| Texas | in force | A court blocked the law in December 2025. On 28 May 2026 the Fifth Circuit let it take effect while the appeal goes on. |
| Alabama | 1 January 2027 | Follows Louisiana's law. |
| California | 2027 | The phone's system gives the age range, not the store. No parental consent. The app must ask for the age range when it opens, and treat it as fact. |
| Utah | 6 May 2027 | Moved from 2026 by a 2026 amendment. Adding new in-app purchases or ads counts as a "significant change". |
| Louisiana | 1 July 2027 | Moved from 2026 by a 2026 amendment. The app may rely on the store's age range and consent. |

The duties are much the same in each state:

- Read the age range the store gives, and give minors a suitable game.
- Rely on the store's parental consent for downloads and purchases.
- Tell the store before a "significant change", so it can ask parents again.
- Use the age data only to obey the law. Texas adds: delete it after use.

Google Play does the store's part. For a supervised child (a Google account a parent manages), it
asks the parent before each download and each purchase made with Google Play Billing, and every
Pinfold purchase goes through Billing. The app reads the age range through the Play Age Signals
API (`com.google.android.play:age-signals`, in beta). The API returns an age range of 0–12, 13–15,
16–17 or 18+ only for players in a state that requires it. For everyone else it returns nothing.
Google's terms allow the age range to be used only to make the game suit the player's age, never
for ads, marketing or analytics. Google does not make apps call the API, but the laws expect it.

One more law matters here. COPPA, the US children's privacy law, applies once an app knows a
player is under 13. An age range of 0–12 from Google Play counts as knowing.

**Privacy laws with an opt-out for ads.** California and several other states let a player opt
out of the "sale" or "sharing" of their data for ads. AdMob offers a "US state regulations"
message, shown by the same Google consent SDK (UMP) the game already uses for Europe. Once the
message is published, the SDK reports that privacy options are required for players in those
states. Settings > Privacy > Ad choices then appears for them with no change to the code. A player
who opts out gets only non-personalised ads. Under California's law, a business may not sell or
share the data of a player under 16 unless the player opts in.

## Decision

**Before v0.9.0**, the first build of the closed test, so the test runs it. The launch (v1.0.0)
must have it in any case.

- **The game reads Google Play's age range** each time it opens. It keeps the answer in memory,
  never in a file, and never sends it to Analytics, Crashlytics or ads. What it changes:
  - **0–12:** no ad offers, the same as when an ad can't load, and Analytics collects nothing.
    Crash reports stay on; they are used only to fix the game.
  - **13–15 and 16–17:** only non-personalised ads (AdMob's restricted data processing).
  - **In a state that requires an age check, but Google Play doesn't know the age yet:** the same
    as 13–17.
  - **No answer** (not in such a state, or no Google Play): as today.
- **Google Play keeps the parental consent.** The game adds no consent screen of its own. Every
  purchase goes through Billing, where Google Play asks the parent.
- **The six products get age ratings in Play Console** if Play Console asks for them. Every item is
  a cosmetic or a booster, suitable for any age.
- **AdMob publishes the US state regulations message.** This is the owner's step in AdMob, with no
  code change. Settings > Privacy > Ad choices then opens it for US players in those states.

## Consequences

- A new card, A-32, builds the age-range part. It updates the privacy policy and money.md
  ("Consent and age") when the code lands. The Data safety form does not change: Google says the
  Age Signals library collects no data.
- `docs/release.md` lists the two console steps: the US message in AdMob and the product age
  ratings in Play Console.
- The target audience stays teens and adults (R-04, decision 0041). A player under 13 can still
  play. They get no ads, and Analytics collects nothing about them.
- **Significant changes.** Pinfold launches with its purchases and ads in place. A later task that
  adds a new kind of purchase or a new place for ads first declares it on Play Console's Age
  signals page. The game then keeps the new feature from a supervised player until Google Play
  reports that the parent has approved it. Such a task's card must say so.
- The laws are young, and courts are still deciding the Texas case. R-07 (the launch) checks
  the table above again. A state that adds duties, or a California rule that differs from
  Google Play's age range, needs a new decision.
