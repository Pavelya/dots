package io.github.pavelya.dots.age

/**
 * What Google Play's age range changes for ads and Analytics (decision 0044; docs/design/money.md,
 * "Consent and age"). Crash reports never change. The game keeps the rule in memory only: never in
 * a file, and never sends it, or the age range, to Analytics, Crashlytics or ads.
 */
enum class AgeRule(
    /** True when the ads may start and ad offers may show. */
    val ads: Boolean,
    /** True when ads may be personalised, as Google's consent form allows; false for non-personalised ads only. */
    val personalisedAds: Boolean,
    /** True when Google Analytics may collect. */
    val analytics: Boolean,
) {
    /** The game is still asking Google Play. The ads and Analytics wait for the answer. */
    ASKING(ads = false, personalisedAds = false, analytics = false),

    /**
     * Google Play gave no age range: the player is not in a US state that needs one, the phone has
     * no Google Play, or the question failed. Or the player is 18 or over. Ads and Analytics work
     * as they do for every player.
     */
    NO_LIMIT(ads = true, personalisedAds = true, analytics = true),

    /**
     * 13 to 17, or a player in a state that needs an age check whose age Google Play doesn't know
     * yet or hasn't verified: only non-personalised ads (AdMob's restricted data processing).
     */
    TEEN(ads = true, personalisedAds = false, analytics = true),

    /** 0 to 12: no ad offers (the ads never start), and Analytics collects nothing. */
    CHILD(ads = false, personalisedAds = false, analytics = false),
    ;

    companion object {
        /** The youngest age that is not a child's. */
        const val TEEN_FROM = 13

        /** The youngest adult age. */
        const val ADULT_FROM = 18

        /**
         * The rule for the age range Google Play gave a player in a state that needs one, from its
         * youngest age, [lower]: null when Google Play doesn't know the age. Google Play's ranges
         * are 0–12, 13–15, 16–17 and 18+; going by the youngest age keeps a range that reaches
         * below 13 or 18 on the safe side.
         */
        fun of(lower: Int?): AgeRule = when {
            lower == null -> TEEN
            lower < TEEN_FROM -> CHILD
            lower < ADULT_FROM -> TEEN
            else -> NO_LIMIT
        }
    }
}
