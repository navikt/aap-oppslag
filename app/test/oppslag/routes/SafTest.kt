package oppslag.routes

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.jackson.jackson
import io.ktor.server.testing.testApplication
import java.time.LocalDateTime
import java.util.UUID
import oppslag.TestConfig
import oppslag.TokenXGen
import oppslag.WithFakes
import oppslag.api
import oppslag.integrasjoner.saf.Dokument
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@WithFakes
class SafTest {

    @Test
    fun `Eksisterende dokumentoversikt beholder formatet`() = testApplication {
        application { api(TestConfig.default()) }
        val client = createClient {
            install(ContentNegotiation) {
                jackson {
                    registerModule(JavaTimeModule())
                }
            }
        }

        val response = client.get("/dokumenter") {
            bearerAuth(TokenXGen.generate("12345678910"))
        }

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            listOf(
                Dokument(
                    journalpostId = "400000000",
                    dokumentId = "23423535",
                    tittel = "Søknad",
                    type = "I",
                    innsendingId = "639af3ed-b557-4829-a057-14f8e9d48052",
                    dato = LocalDateTime.parse("2020-02-02T12:00:00")
                )
            ),
            response.body<List<Dokument>>()
        )
    }

    @Test
    fun `Henter en journalpost`() {
            testApplication {
                val config = TestConfig.default()
                application { api(config) }
                val client = createClient {
                    install(ContentNegotiation) {
                        jackson {
                            registerModule(JavaTimeModule())
                            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                        }
                    }
                }

                val res = client.get("/dokumenter/1234567") {
                    bearerAuth(TokenXGen.generate("12345678910"))
                    header("Nav-CallId", UUID.randomUUID())
                    accept(ContentType.Application.Json)
                }.body<List<Dokument>>()

                assertEquals(1, res.size)
            }
    }

    @Test
    fun `Henter journalposter med V2`() {
            testApplication {
                val config = TestConfig.default()
                application { api(config) }
                val client = createClient {
                    install(ContentNegotiation) {
                        jackson {
                            registerModule(JavaTimeModule())
                            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                        }
                    }
                }

                val res = client.get("/v2/dokumenter") {
                    bearerAuth(TokenXGen.generate("12345678910"))
                    header("Nav-CallId", UUID.randomUUID())
                    accept(ContentType.Application.Json)
                }.body<JsonNode>()

                assertEquals(1, res.size())
                assertEquals("2020-02-02T11:00:00Z", res[0]["sorteringsdato"].textValue())
                assertEquals("2020-02-02T11:00:00Z", res[0]["opprettet"].textValue())
            }
    }

    @Test
    fun `Henter ut JSON`() {
            testApplication {
                val config = TestConfig.default()
                application { api(config) }
                val client = createClient {
                    install(ContentNegotiation) {
                        jackson {
                            registerModule(JavaTimeModule())
                            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                        }
                    }
                }

                val res = client.get("/dokumenter/400000000/json") {
                    bearerAuth(TokenXGen.generate("12345678910"))
                    header("Nav-CallId", UUID.randomUUID())
                    accept(ContentType.Application.Json)
                }.body<ByteArray>()

                assertEquals("{}", String(res))
            }
    }
}