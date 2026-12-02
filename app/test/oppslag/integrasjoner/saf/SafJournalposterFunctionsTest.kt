package oppslag.integrasjoner.saf

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZonedDateTime

class SafJournalposterFunctionsTest {
    @Test
    fun `Bruker sorteringsdato i norsk tidssone for vinter og sommer`() {
        listOf(
            "2026-01-15T12:00:00" to "2026-01-15T11:00:00Z",
            "2026-07-15T12:00:00" to "2026-07-15T10:00:00Z"
        ).forEach { (dato, forventet) ->
            val resultat = journalpost().copy(datoSortering = LocalDateTime.parse(dato)).toJournalpost()

            assertEquals(ZonedDateTime.parse(forventet), resultat.sorteringsdato)
            assertEquals(resultat.sorteringsdato, resultat.opprettet)
        }
    }

    @Test
    fun `Mapper journalposttype og NAV som avsender eller mottaker`() {
        listOf("I" to "Inn", "U" to "Ut", "N" to "Notat").forEach { (type, forventet) ->
            val resultat = journalpost().copy(journalposttype = type).toJournalpost()

            assertEquals(forventet, resultat.journalposttype)
            assertEquals(if (type == "U") "NAV" else null, resultat.avsender)
            assertEquals(if (type == "I") "NAV" else null, resultat.mottaker)
        }
    }

    @Test
    fun `Beholder avsender og mottaker uten aa sette inn NAV naar en part er kjent`() {
        val medAvsender = journalpost().copy(avsender = SafAvsenderMottaker("Testbruker")).toJournalpost()
        assertEquals("Testbruker", medAvsender.avsender)
        assertNull(medAvsender.mottaker)

        val medMottaker = journalpost().copy(
            journalposttype = "U",
            mottaker = SafAvsenderMottaker("Testbruker")
        ).toJournalpost()
        assertEquals("Testbruker", medMottaker.mottaker)
        assertNull(medMottaker.avsender)
    }

    @Test
    fun `Velger sladdet variant foran arkiv og beholder vedlegg uten tilgang`() {
        val resultat = journalpost().copy(
            dokumenter = listOf(
                dokument().copy(dokumentvarianter = listOf(variant(), variant(SafVariantformat.SLADDET))),
                dokument().copy(
                    dokumentInfoId = "vedlegg",
                    dokumentvarianter = listOf(variant().copy(brukerHarTilgang = false, code = listOf("ANNEN_PART")))
                )
            )
        ).toJournalpost()

        assertTrue(resultat.dokument.sladdetVisning)
        assertEquals(1, resultat.vedlegg.size)
        assertEquals("vedlegg", resultat.vedlegg.single().dokumentInfoId)
        assertFalse(resultat.vedlegg.single().brukerHarTilgang)
        assertEquals(Tilgangssperre.Tredjepart, resultat.vedlegg.single().tilgangssperre)
    }

    @Test
    fun `Sjekker prioritetsmapping i tilgangssperre`() {
        listOf(
            listOf("ANNET", "SKANNET_DOKUMENT", "ANNEN_PART", null) to Tilgangssperre.Tredjepart,
            listOf("ANNET", "skannet_dokument") to Tilgangssperre.SkannetDokument,
            listOf("UKJENT") to Tilgangssperre.Annet,
            emptyList<String>() to null
        ).forEach { (koder, forventet) ->
            val resultat = journalpost().copy(
                dokumenter = listOf(
                    dokument().copy(dokumentvarianter = listOf(variant().copy(brukerHarTilgang = false, code = koder)))
                )
            ).toJournalpost()

            assertEquals(forventet, resultat.dokument.tilgangssperre)
        }
    }

    @Test
    fun `Dokumenter med tilgang har ingen tilgangssperre`() {
        val resultat = journalpost().copy(
            dokumenter = listOf(
                dokument().copy(dokumentvarianter = listOf(variant().copy(code = listOf("ANNEN_PART"))))
            )
        ).toJournalpost()

        assertNull(resultat.dokument.tilgangssperre)
    }

    @Test
    fun `Ignorerer null, originalvarianter og valgte varianter som ikke er PDF`() {
        val resultat = journalpost().copy(
            dokumenter = listOf(
                null,
                dokument().copy(dokumentvarianter = listOf(null, variant(SafVariantformat.ORIGINAL))),
                dokument().copy(dokumentvarianter = listOf(null, variant().copy(filtype = "JPEG"))),
                dokument().copy(
                    dokumentvarianter = listOf(null, variant(SafVariantformat.SLADDET).copy(filtype = "JPEG"), variant())
                ),
                dokument().copy(dokumentInfoId = "pdf", dokumentvarianter = listOf(null, variant()))
            )
        ).toJournalpost()

        assertEquals("pdf", resultat.dokument.dokumentInfoId)
        assertTrue(resultat.vedlegg.isEmpty())
    }

    @Test
    fun `Journalposter uten dokumenter beholder blank dokumentheader`() {
        listOf(null, emptyList(), listOf(null), listOf(dokument().copy(dokumentvarianter = emptyList())))
            .forEach { dokumenter ->
                val resultat = journalpost().copy(dokumenter = dokumenter).toJournalpost()

                assertEquals(DokumentHeader.blank(), resultat.dokument)
                assertTrue(resultat.vedlegg.isEmpty())
            }
    }

    @Test
    fun `Spoerringen avgrenser til AAP og ber om alle journalpostfeltene`() {
        val request = SafRequest.hentJournalposter("testident")

        assertEquals("testident", request.variables.ident)
        assertNull(request.variables.journalpostId)
        assertTrue(request.query.contains("tema: [AAP]"))
        listOf(
            "tittel", "journalpostId", "journalposttype", "tema", "avsender", "mottaker", "navn",
            "datoSortering", "dokumenter", "dokumentInfoId", "dokumentvarianter", "variantformat",
            "brukerHarTilgang", "code", "filtype", "filstorrelse"
        ).forEach { felt -> assertTrue(request.query.contains(felt), "Mangler $felt") }
    }

    private fun journalpost() = SafJournalpostV2(
        journalpostId = "400000000",
        tittel = "Test",
        journalposttype = "I",
        tema = "AAP",
        avsender = null,
        mottaker = null,
        datoSortering = LocalDateTime.parse("2026-01-15T12:00:00"),
        dokumenter = listOf(dokument())
    )

    private fun dokument() = SafDokumentInfoV2(
        dokumentInfoId = "23423535",
        tittel = "Test",
        dokumentvarianter = listOf(variant())
    )

    private fun variant(format: SafVariantformat = SafVariantformat.ARKIV) = SafDokumentvariantV2(
        variantformat = format,
        brukerHarTilgang = true,
        code = emptyList(),
        filtype = "PDF",
        filstorrelse = 1234
    )
}
