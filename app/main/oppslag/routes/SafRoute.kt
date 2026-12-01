package oppslag.routes

import io.ktor.http.*
import io.ktor.server.plugins.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import oppslag.auth.authToken
import oppslag.auth.personident
import oppslag.integrasjoner.saf.SafClient
import java.util.*

fun Route.safRoute(saf: SafClient) {
    get("/v2/dokumenter") {
        val callId = UUID.randomUUID().toString()
        call.respond(saf.hentJournalposter(call.personident(), call.authToken(), callId))
    }

    route("/dokumenter") {
        get {
            val personIdent = call.personident()
            val callId = UUID.randomUUID().toString() //requireNotNull(call.request.header("Nav-CallId")) { "x-callid ikke satt" }
            call.respond(saf.hentDokumenter(personIdent, call.authToken(), callId))
        }

        get("/{journalpostid}") {
            val callId = UUID.randomUUID().toString() //requireNotNull(call.request.header("Nav-CallId")) { "x-callid ikke satt" }
            val journalpostid = requireNotNull(call.parameters["journalpostid"]) { "journalpostid er ikke satt" }

            call.respond(saf.hentJournalpostSomDokumenter(journalpostid, call.authToken(), callId))
        }

        get("/{journalpostid}/{dokumentid}") {
            val callId = UUID.randomUUID().toString() //requireNotNull(call.request.header("Nav-CallId")) { "x-callid ikke satt" }
            val journalpostid = requireNotNull(call.parameters["journalpostid"]) { "journalpostid er ikke satt" }
            val dokumentid = requireNotNull(call.parameters["dokumentid"]) { "dokumentid er ikke satt" }
            saf.hentDokument(call.authToken(), journalpostid, dokumentid, callId) { strømmen ->
                call.response.header(
                    HttpHeaders.ContentDisposition,
                    ContentDisposition.Attachment
                        .withParameter(
                            ContentDisposition.Parameters.FileName,
                            "${dokumentid}.pdf"
                        )
                        .toString()
                )
                call.respondOutputStream {
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val antallLesteBytes = strømmen.read(buffer)
                        if (antallLesteBytes == -1) break
                        write(buffer, 0, antallLesteBytes)
                        flush()
                    }
                }
            }
        }

        get("/{journalpostid}/json") {
            val token = call.authToken()
            val callId = UUID.randomUUID().toString() //requireNotNull(call.request.header("Nav-CallId")) { "x-callid ikke satt" }
            val journalpostid = requireNotNull(call.parameters["journalpostid"]) { "journalpostid er ikke satt" }

            call.response.header(
                HttpHeaders.ContentDisposition,
                ContentDisposition.Attachment
                    .withParameter(
                        ContentDisposition.Parameters.FileName,
                        "soknad.json"
                    )
                    .toString()
            )
            try {
                call.respond(
                    HttpStatusCode.OK,
                    saf.hentJson(
                        callId = callId,
                        journalpostId = journalpostid,
                        oidcToken = token
                    )
                )
            } catch (e: NotFoundException) {
                call.respond(HttpStatusCode.NotFound)
            }
        }
    }
}