package oppslag.integrasjoner.saf

import oppslag.graphql.GraphQLError
import java.time.LocalDateTime

internal data class SafJournalposterRespons(
    val data: SafJournalposterData?,
    val errors: List<GraphQLError>?
)

internal data class SafJournalposterData(
    val dokumentoversiktSelvbetjening: SafJournalposterOversikt?
)

internal data class SafJournalposterOversikt(
    val journalposter: List<SafJournalpostV2>
)

internal data class SafJournalpostV2(
    val journalpostId: String,
    val tittel: String?,
    val journalposttype: String,
    val tema: String,
    val avsender: SafAvsenderMottaker?,
    val mottaker: SafAvsenderMottaker?,
    val datoSortering: LocalDateTime,
    val dokumenter: List<SafDokumentInfoV2?>?
)

internal data class SafAvsenderMottaker(val navn: String?)

internal data class SafDokumentInfoV2(
    val dokumentInfoId: String,
    val tittel: String?,
    val dokumentvarianter: List<SafDokumentvariantV2?>
)

internal data class SafDokumentvariantV2(
    val variantformat: SafVariantformat,
    val brukerHarTilgang: Boolean,
    val code: List<String?>,
    val filtype: String,
    val filstorrelse: Int
)
