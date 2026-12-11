package dots.cli

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The series and Pinfold take decision numbers from one line (decision 0054): a number names one
 * record, whichever of the two folders holds it. This checks every record on that line.
 */
class DecisionRecordsTest {
    @Test
    fun `no two decision records share a number, and each title matches its file name`() {
        val root = AssetRegister.repositoryRoot()
        val records = DecisionRecords.FOLDERS.flatMap { folder ->
            File(root, folder).listFiles { f -> f.isFile && f.name.endsWith(".md") }.orEmpty()
                .map { "$folder/${it.name}" to it.useLines { lines -> lines.firstOrNull().orEmpty() } }
        }
        assertTrue(records.size > 60, "found only ${records.size} records in ${DecisionRecords.FOLDERS}")
        val problems = DecisionRecords.problems(records)
        assertTrue(problems.isEmpty(), "Decision record problems:\n" + problems.joinToString("\n"))
    }

    @Test
    fun `two records with one number fail, even in different folders`() {
        val problems = DecisionRecords.problems(
            listOf(
                "docs/decisions/0019-no-domain.md" to "# 0019: No domain of our own",
                "docs/series/decisions/0019-poc-go.md" to "# 0019: POC go",
                "docs/decisions/0020-sounds.md" to "# 0020: Sounds",
            ),
        )
        assertEquals(
            listOf("decision 0019 is used by 2 records: docs/decisions/0019-no-domain.md, docs/series/decisions/0019-poc-go.md"),
            problems,
        )
    }

    @Test
    fun `a title that names another number, or a file not named NNNN-title, fails`() {
        val problems = DecisionRecords.problems(
            listOf(
                "docs/decisions/0061-poc-go.md" to "# 0019: POC go",
                "docs/decisions/README.md" to "# Decisions",
            ),
        )
        assertEquals(
            listOf(
                "docs/decisions/0061-poc-go.md: its title should start with \"# 0061: \"",
                "docs/decisions/README.md: not named NNNN-short-title.md",
            ),
            problems,
        )
    }
}

object DecisionRecords {
    /** The folders of the shared line: Pinfold's records and the series'. Another game's records are on its own line. */
    val FOLDERS = listOf("docs/decisions", "docs/series/decisions")

    private val NAME = Regex("""(\d{4})-[a-z0-9-]+\.md""")

    /** [records] holds each record's path and first line. Returns one line per problem. */
    fun problems(records: List<Pair<String, String>>): List<String> {
        val problems = mutableListOf<String>()
        val byNumber = sortedMapOf<String, MutableList<String>>()
        for ((path, title) in records.sortedBy { it.first }) {
            val number = NAME.matchEntire(path.substringAfterLast('/'))?.groupValues?.get(1)
            if (number == null) {
                problems += "$path: not named NNNN-short-title.md"
                continue
            }
            if (!title.startsWith("# $number: ")) problems += "$path: its title should start with \"# $number: \""
            byNumber.getOrPut(number) { mutableListOf() } += path
        }
        for ((number, paths) in byNumber) {
            if (paths.size > 1) problems += "decision $number is used by ${paths.size} records: ${paths.joinToString(", ")}"
        }
        return problems
    }
}
