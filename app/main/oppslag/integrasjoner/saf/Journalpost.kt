@file:UseSerializers(OffsetDateTimeSerializer::class)

package oppslag.integrasjoner.saf

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import oppslag.serializers.OffsetDateTimeSerializer
import java.time.OffsetDateTime

@Serializable
data class Journalpost(
    val journalpostId: String,
    val tittel: String,
    val temakode: String,
    val temanavn: String,
    val avsender: String?,
    val mottaker: String?,
    val journalposttype: String,
    val opprettet: OffsetDateTime,
    val sorteringsdato: OffsetDateTime,
    val dokument: DokumentHeader,
    val vedlegg: List<DokumentHeader>
)

@Serializable
data class DokumentHeader(
    val dokumentInfoId: String,
    val tittel: String,
    val filtype: String,
    val filstorrelse: Int,
    val brukerHarTilgang: Boolean,
    val sladdetVisning: Boolean,
    val tilgangssperre: Tilgangssperre?
) {
    companion object {
        internal fun blank() = DokumentHeader(
            dokumentInfoId = "",
            tittel = "",
            filtype = "",
            filstorrelse = 0,
            brukerHarTilgang = true,
            sladdetVisning = false,
            tilgangssperre = null
        )
    }
}

@Serializable
enum class Tilgangssperre {
    Tredjepart, SkannetDokument, Annet;

    companion object {
        internal fun parse(kode: String) = when (kode.lowercase()) {
            "annen_part" -> Tredjepart
            "skannet_dokument" -> SkannetDokument
            else -> Annet
        }
    }
}
