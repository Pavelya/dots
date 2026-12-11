package io.github.pavelya.dots.data

import java.io.File

/**
 * Checks on notice texts that CreditsTest and ReleaseNoticesTest share. The MIT, BSD and zlib
 * licences, and others like them, let the code be shipped only with its copyright line.
 */
internal object NoticeChecks {
    private val NEEDS_COPYRIGHT = listOf(
        "permission is hereby granted", // MIT
        "redistribution and use in source and binary forms", // BSD
        "this software is provided 'as-is'", // zlib
        "permission to use, copy, modify", // ICU, the UTF-8 library, SGI STL and others
    )
    private val COPYRIGHT_LINE = Regex("""(?i)copyright\b[^\n]{0,40}?\d{4}|\(c\)\s*\d{4}|©\s*\d{4}""")

    /** Whether [text] is a licence that may only be shipped with a copyright line. */
    fun needsCopyrightLine(text: String): Boolean = text.lowercase().let { lower -> NEEDS_COPYRIGHT.any { it in lower } }

    /** Whether [text] has a copyright line: "Copyright 2008 Google Inc.", "(C) 1995", "© 1991". */
    fun hasCopyrightLine(text: String): Boolean = COPYRIGHT_LINE.containsMatchIn(text)

    /** The text the Licences page shows for [notice] (an asset's from [assets]), or null when it points to a licence printed above. */
    fun shownText(notice: Notices.Notice, assets: File): String? = when (val shown = Notices.shown(notice)) {
        is Notices.Shown.Text -> shown.text
        is Notices.Shown.Asset -> assets.resolve(shown.file).readText()
        is Notices.Shown.Above -> null
    }
}
