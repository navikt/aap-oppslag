package oppslag.integrasjoner.saf

import java.time.ZoneId
import java.time.ZoneOffset
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("SafJournalposterFunctions")

internal fun SafJournalpostV2.toJournalpost(): Journalpost {
    val sorteringsdato = datoSortering.atZone(ZoneId.of("Europe/Oslo")).withZoneSameInstant(ZoneOffset.UTC)
    val dokumenter = dokumenter.orEmpty().filterNotNull().mapNotNull { it.toDokumentHeader() }
    val hoveddokument = dokumenter.firstOrNull() ?: run {
        logger.warn("Mottok journalpost uten dokumenter som kan vises")
        DokumentHeader.blank()
    }
    return Journalpost(
        journalpostId = journalpostId,
        tittel = tittel ?: "---",
        temakode = tema,
        temanavn = "Arbeidsavklaringspenger",
        avsender = if (avsender == null && mottaker == null && journalposttype == "U") "NAV" else avsender?.navn,
        mottaker = if (mottaker == null && avsender == null && journalposttype == "I") "NAV" else mottaker?.navn,
        journalposttype = when (journalposttype) {
            "I" -> "Inn"
            "U" -> "Ut"
            else -> "Notat"
        },
        opprettet = sorteringsdato,
        sorteringsdato = sorteringsdato,
        dokument = hoveddokument,
        vedlegg = dokumenter.drop(1)
    )
}

private fun SafDokumentInfoV2.toDokumentHeader(): DokumentHeader? {
    val varianter = dokumentvarianter.filterNotNull()
    val variant = varianter.firstOrNull { it.variantformat == SafVariantformat.SLADDET }
        ?: varianter.firstOrNull { it.variantformat == SafVariantformat.ARKIV }
    if (variant == null) {
        logger.warn("Mottok dokument uten arkivert eller sladdet variant")
        return null
    }
    if (variant.filtype != "PDF") {
        logger.warn("Mottok dokument med filtype som ikke støttes: {}", variant.filtype)
        return null
    }
    return DokumentHeader(
        dokumentInfoId = dokumentInfoId,
        tittel = tittel ?: "---",
        filtype = variant.filtype,
        filstorrelse = variant.filstorrelse,
        brukerHarTilgang = variant.brukerHarTilgang,
        sladdetVisning = variant.variantformat == SafVariantformat.SLADDET,
        tilgangssperre = if (variant.brukerHarTilgang) null else {
            variant.code.filterNotNull().minOfOrNull { Tilgangssperre.parse(it) }
        }
    )
}
