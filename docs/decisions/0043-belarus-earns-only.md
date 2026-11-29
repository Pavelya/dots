# 0043: Belarus earns only, like Russia

**Date:** 2026-11-29 · **Status:** accepted

## Context

Decision 0030 puts Russia and Belarus in one group, "No sales", because "Google Play does not
take payments from players" there. That holds for Russia: Google paused its billing there in
March 2022. Google's page on the two countries
([Changes to Google Play's billing system for users in Russia and Belarus](https://support.google.com/googleplay/android-developer/answer/11950272))
says less for Belarus, and it is not clear:

- Paid apps, and their updates, can't be downloaded in either country.
- Users in Belarus "will also see an error message when they attempt to buy an app or
  subscribe".
- Yet in-app purchases and subscriptions in free apps "are not blocked".

Google's sanctions page for Play developers does not name Belarus. Without a Google Play account
in Belarus, there is no way to check what a one-time in-app purchase does there: whether Google
Play lists the products, fails with an error, or takes the payment.

## Decision

Belarus stays earn-only, the same as Russia. The Shop shows a player whose Google Play country is
Belarus how to earn each item, with no Buy button. The products stay unavailable in Belarus in
Play Console.

The reasons:

- **No broken Buy button.** If Google Play shows Belarus players an error when they buy, a Buy
  button would fail every time. Players blame the game for that, in reviews.
- **One rule for the region.** Both countries get the same Shop, and nobody has to test or keep
  prices for a country where the game can't check purchases.
- **Little to gain.** The game is in English only (decision 0036), and every item can be earned
  by playing anyway.

## Consequences

- `PlayStore.NO_SALES` keeps "BY". money.md keeps Belarus in "No sales", and gives Google's own
  words for it rather than "takes no payments".
- Play Console: Russia and Belarus stay unavailable for all six products (`docs/release.md`,
  step 36).
- R-08, the review of the price groups with real sales, can open this again, for example if
  Google's page changes or players in Belarus ask to buy. Selling there then needs a new
  decision, a price in the Lower prices group, and a check of a real purchase first.
