package oppslag.fakes

internal val SAF_JOURNALPOSTER = """
    {
      "data": {
        "dokumentoversiktSelvbetjening": {
          "journalposter": [
            {
              "journalpostId": "400000000",
              "tittel": "Søknad om arbeidsavklaringspenger",
              "journalposttype": "I",
              "tema": "AAP",
              "avsender": { "navn": "Testbruker" },
              "mottaker": { "navn": "NAV" },
              "datoSortering": "2020-02-02T12:00:00",
              "dokumenter": [
                {
                  "dokumentInfoId": "23423535",
                  "tittel": "Søknad",
                  "dokumentvarianter": [
                    {
                      "variantformat": "ARKIV",
                      "brukerHarTilgang": true,
                      "code": [],
                      "filtype": "PDF",
                      "filstorrelse": 1234
                    }
                  ]
                },
                {
                  "dokumentInfoId": "23423536",
                  "tittel": "Vedlegg",
                  "dokumentvarianter": [
                    {
                      "variantformat": "ARKIV",
                      "brukerHarTilgang": false,
                      "code": ["ANNEN_PART"],
                      "filtype": "PDF",
                      "filstorrelse": 2345
                    },
                    {
                      "variantformat": "SLADDET",
                      "brukerHarTilgang": true,
                      "code": [],
                      "filtype": "PDF",
                      "filstorrelse": 1000
                    }
                  ]
                }
              ]
            }
          ]
        }
      }
    }
""".trimIndent()
