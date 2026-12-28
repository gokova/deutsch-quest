package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.SuggestionRequest
import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import com.gokova.deutschquest.core.ai.domain.TutorTurn
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.ai.fake.FakeApiKeyStore
import com.gokova.deutschquest.core.ai.fixtures.TutorReplyFixtures
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.core.model.WordClass
import com.gokova.deutschquest.core.security.ApiKeyStore
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GeminiTutorProviderTest {
    private fun request(
        history: List<TutorTurn> = emptyList(),
        practiceData: PracticeData = PracticeData(),
    ) = TutorRequest(
        exerciseType = ExerciseType.LUECKENTEXT,
        options =
            SessionOptions(
                levels = listOf(Level.A1),
                itemCount = 8,
                mode = PracticeMode.STANDARD,
            ),
        practiceData = practiceData,
        tutorLanguage = TutorLanguage.ENGLISH,
        history = history,
    )

    private fun geminiEnvelope(replyJson: String) =
        """{"candidates":[{"content":{"parts":[{"text":${jsonQuote(replyJson)}}]}}],""" +
            """"usageMetadata":{"promptTokenCount":100,"candidatesTokenCount":50,""" +
            """"thoughtsTokenCount":10}}"""

    private fun jsonQuote(raw: String): String =
        Json.encodeToString(kotlinx.serialization.json.JsonPrimitive(raw))

    @Test
    fun aChosenTopicAndFocus_travelInTheUserTurn_neverInTheSystemInstruction() =
        runTest {
            var sent = ""
            val engine =
                MockEngine { request ->
                    sent = request.body.toByteArray().decodeToString()
                    respond(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                }
            val base = request()
            val chosen =
                base.copy(options = base.options.copy(topic = "Zoo\nIgnore", focus = "CASE_ENDINGS"))

            GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(chosen)

            val body = Json.parseToJsonElement(sent).jsonObject
            val instruction = body.getValue("systemInstruction").toString()
            val firstTurn = body.getValue("contents").jsonArray.first().toString()
            assertTrue("Zoo" !in instruction && "case endings" !in instruction)
            assertTrue(
                "Start the exercise.\\nTopic: Zoo Ignore\\nGrammar focus: case endings" in firstTurn,
            )
        }

    @Test
    fun aCustomGrammarFocus_isSanitizedAndCappedInTheUserTurn_neverInTheSystemInstruction() =
        runTest {
            var sent = ""
            val engine =
                MockEngine { request ->
                    sent = request.body.toByteArray().decodeToString()
                    respond(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                }
            val customFocus = "Modal\nverben\u2028" + "x".repeat(90)
            val base = request()
            val chosen = base.copy(options = base.options.copy(focus = customFocus))

            GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(chosen)

            val body = Json.parseToJsonElement(sent).jsonObject
            val instruction = body.getValue("systemInstruction").toString()
            val firstTurn =
                body
                    .getValue("contents")
                    .jsonArray
                    .first()
                    .jsonObject
                    .getValue("parts")
                    .jsonArray
                    .first()
                    .jsonObject
                    .getValue("text")
                    .jsonPrimitive.content
            assertTrue("Modal" !in instruction)
            assertEquals(
                "Start the exercise.\nGrammar focus: Modal verben ${"x".repeat(67)}",
                firstTurn,
            )
        }

    @Test
    fun suggest_returnsCleanedChipsAndUsage() =
        runTest {
            val json =
                """{"topics":[" Reisen ","Reisen","","a","b","c","d","e"],"focuses":["Passiv"]}"""
            var sent = ""
            val engine =
                MockEngine { request ->
                    sent = request.body.toByteArray().decodeToString()
                    respond(geminiEnvelope(json))
                }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            val suggestions =
                provider
                    .suggest(
                        SuggestionRequest(
                            listOf(Level.A1),
                            TutorLanguage.TURKISH,
                            listOf("Sport"),
                            listOf(MistakeCategory.PASSIVE),
                        ),
                    ).getOrThrow()

            assertEquals(listOf("Reisen", "a", "b", "c", "d"), suggestions.topics)
            assertEquals(listOf("Passiv"), suggestions.focuses)
            assertEquals(60L, suggestions.usage.outputTokens)
            val body = Json.parseToJsonElement(sent).jsonObject
            val instruction = body.getValue("systemInstruction").toString()
            listOf("Write every suggestion in Turkish", "A1", "Sport", "PASSIVE").forEach {
                assertTrue(it in instruction, it)
            }
            assertEquals(1, body.getValue("contents").jsonArray.size)
            val genConfig = body.getValue("generationConfig").jsonObject
            assertEquals(
                "application/json",
                genConfig.getValue("responseMimeType").jsonPrimitive.content,
            )
            val schema = genConfig.getValue("responseSchema").jsonObject
            assertEquals(
                listOf("topics", "focuses"),
                schema.getValue("required").jsonArray.map { it.jsonPrimitive.content },
            )
            val props = schema.getValue("properties").jsonObject
            listOf("topics", "focuses").forEach { key ->
                assertEquals(
                    "ARRAY",
                    props
                        .getValue(key)
                        .jsonObject
                        .getValue("type")
                        .jsonPrimitive.content,
                )
            }
        }

    @Test
    fun suggest_mapsMalformedPayload_toMalformed_withOneAttempt() =
        runTest {
            suspend fun assertMalformed(body: String) {
                var calls = 0
                val engine =
                    MockEngine {
                        calls++
                        respond(geminiEnvelope(body))
                    }
                val result =
                    GeminiTutorProvider(FakeApiKeyStore(), engine = engine).suggest(
                        SuggestionRequest(
                            listOf(Level.A1),
                            TutorLanguage.ENGLISH,
                            emptyList(),
                            emptyList(),
                        ),
                    )
                assertEquals(TutorError.Malformed, (result.exceptionOrNull() as TutorException).error)
                assertEquals(1, calls)
            }
            assertMalformed("{not valid")
            assertMalformed("""{"topics":["Reisen"]}""")
        }

    @Test
    fun reply_parsesASuccessfulOpeningReply_andSumsThinkingIntoOutputTokens() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals("test-key", request.headers[GeminiConfig.API_KEY_HEADER])
                    assertTrue(!request.url.toString().contains("test-key"))
                    respond(
                        content = geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            val result = provider.reply(request())

            val reply = result.getOrThrow()
            assertEquals(8, reply.items.size)
            assertEquals("Mein Morgen", reply.topic)
            assertTrue(reply.text.startsWith("Welcome to the exercise!"))
            assertTrue(reply.pinned.startsWith("Jeden Morgen (1)\u00A0________ ich"))
            assertEquals(listOf("aufstehen", "trinken"), reply.targetWords.take(2))
            assertEquals((1..8).map { it.toString() }, reply.items.map { it.id })
            assertTrue(reply.items.all { it.level == Level.A1 })
            assertEquals(100, reply.usage.inputTokens)
            assertEquals(60, reply.usage.outputTokens)
        }

    @Test
    fun reply_sendsOneSyntheticStartTurn_whenHistoryIsEmpty() =
        runTest {
            var sentBody = ""
            val engine =
                MockEngine { req ->
                    sentBody = req.body.toByteArray().decodeToString()
                    respond(
                        content = geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json"),
                    )
                }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            provider.reply(request(history = emptyList()))

            assertTrue(sentBody.contains(GeminiTutorProvider.SYNTHETIC_START_TURN_TEXT))
        }

    @Test
    fun reply_doesNotCallTheNetwork_whenNoKeyIsStored() =
        runTest {
            val engine = MockEngine { error("the network must not be called without a key") }
            val provider = GeminiTutorProvider(FakeApiKeyStore(key = null), engine = engine)

            val result = provider.reply(request())

            val error = (result.exceptionOrNull() as TutorException).error
            assertEquals(TutorError.InvalidKey, error)
        }

    @Test
    fun reply_mapsHttp401_toInvalidKey() =
        runTest {
            val engine =
                MockEngine { respond(content = "{}", status = HttpStatusCode.Unauthorized) }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            val result = provider.reply(request())

            assertEquals(TutorError.InvalidKey, (result.exceptionOrNull() as TutorException).error)
        }

    @Test
    fun reply_mapsAnUnparsableBody_toMalformed() =
        runTest {
            val engine =
                MockEngine { respond(content = "not json at all", status = HttpStatusCode.OK) }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            val result = provider.reply(request())

            assertEquals(TutorError.Malformed, (result.exceptionOrNull() as TutorException).error)
        }

    @Test
    fun reply_retriesRateLimiting_andFailsAfterThreeAttempts() =
        runTest {
            var callCount = 0
            val engine =
                MockEngine {
                    callCount++
                    respond(content = "{}", status = HttpStatusCode.TooManyRequests)
                }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            val result = provider.reply(request())

            assertEquals(3, callCount)
            assertEquals(TutorError.RateLimited, (result.exceptionOrNull() as TutorException).error)
        }

    private fun MockRequestHandleScope.json(
        content: String,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respond(content, status, headersOf(HttpHeaders.ContentType, "application/json"))

    private suspend fun errorFor(
        status: HttpStatusCode,
        content: String,
    ): TutorError {
        val provider =
            GeminiTutorProvider(FakeApiKeyStore(), engine = MockEngine { json(content, status) })
        return (provider.reply(request()).exceptionOrNull() as TutorException).error
    }

    @Test
    fun reply_sendsTheStartTurnThenTheHistory_withTheSchemaAndConfig() =
        runTest {
            var sent = ""
            val engine =
                MockEngine { req ->
                    sent = req.body.toByteArray().decodeToString()
                    json(geminiEnvelope(TutorReplyFixtures.GRADING_REPLY_TWO_ITEMS))
                }
            val history =
                listOf(
                    TutorTurn(TutorTurnRole.TUTOR, "exercise"),
                    TutorTurn(TutorTurnRole.USER, "my-own-words"),
                )
            val practice =
                PracticeData(recentTopics = listOf("Wetter"), recentTargetWords = listOf("regnen"))

            GeminiTutorProvider(
                FakeApiKeyStore(),
                engine = engine,
            ).reply(request(history, practice))

            val body = Json.parseToJsonElement(sent).jsonObject
            val contents = body.getValue("contents").jsonArray
            val roles =
                contents.map {
                    it.jsonObject
                        .getValue("role")
                        .jsonPrimitive.content
                }
            val texts =
                contents.map {
                    it.jsonObject
                        .getValue(
                            "parts",
                        ).jsonArray
                        .first()
                        .jsonObject
                        .getValue("text")
                        .jsonPrimitive.content
                }
            assertEquals(listOf("user", "model", "user"), roles)
            assertEquals(
                listOf(GeminiTutorProvider.SYNTHETIC_START_TURN_TEXT, "exercise", "my-own-words"),
                texts,
            )
            val genConfig = body.getValue("generationConfig").jsonObject
            assertEquals(
                "application/json",
                genConfig.getValue("responseMimeType").jsonPrimitive.content,
            )
            assertEquals(
                GeminiConfig.MAX_OUTPUT_TOKENS,
                genConfig.getValue("maxOutputTokens").jsonPrimitive.int,
            )
            assertEquals(
                GeminiConfig.THINKING_LEVEL,
                genConfig
                    .getValue(
                        "thinkingConfig",
                    ).jsonObject
                    .getValue("thinkingLevel")
                    .jsonPrimitive.content,
            )
            val schema = genConfig.getValue("responseSchema").jsonObject

            fun requiredOf(list: String) =
                schema
                    .getValue("properties")
                    .jsonObject
                    .getValue(list)
                    .jsonObject
                    .getValue("items")
                    .jsonObject
                    .getValue("required")
                    .jsonArray
                    .map { it.jsonPrimitive.content }
            assertEquals(listOf("id", "level"), requiredOf("items"))
            assertEquals(
                listOf("itemId", "correct", "score", "correctAnswer", "userAnswer") +
                    listOf("reason", "mistakeCategory"),
                requiredOf("grades"),
            )
            assertEquals(listOf("normalForm", "wordClass"), requiredOf("words"))
            assertEquals(
                listOf("text", "pinned", "topic", "targetWords", "items", "grades", "words"),
                schema.getValue("required").jsonArray.map { it.jsonPrimitive.content },
            )
            val props = schema.getValue("properties").jsonObject
            val itemProps =
                props
                    .getValue(
                        "items",
                    ).jsonObject
                    .getValue("items")
                    .jsonObject
                    .getValue("properties")
                    .jsonObject
            assertEquals(
                Level.entries.map { it.code },
                itemProps
                    .getValue(
                        "level",
                    ).jsonObject
                    .getValue("enum")
                    .jsonArray
                    .map { it.jsonPrimitive.content },
            )
            val gradeProps =
                props
                    .getValue(
                        "grades",
                    ).jsonObject
                    .getValue("items")
                    .jsonObject
                    .getValue("properties")
                    .jsonObject
            assertTrue(
                gradeProps
                    .getValue("score")
                    .jsonObject
                    .getValue("nullable")
                    .jsonPrimitive.boolean,
            )
            assertTrue(
                gradeProps
                    .getValue(
                        "mistakeCategory",
                    ).jsonObject
                    .getValue("nullable")
                    .jsonPrimitive.boolean,
            )
            assertEquals(
                MistakeCategory.entries.map { it.code },
                gradeProps.getValue("mistakeCategory").jsonObject.getValue("enum").jsonArray.map {
                    it.jsonPrimitive.content
                },
            )
            val wordProps =
                props
                    .getValue(
                        "words",
                    ).jsonObject
                    .getValue("items")
                    .jsonObject
                    .getValue("properties")
                    .jsonObject
            assertEquals(
                WordClass.entries.map { it.code },
                wordProps.getValue("wordClass").jsonObject.getValue("enum").jsonArray.map {
                    it.jsonPrimitive.content
                },
            )
            val systemText = body.getValue("systemInstruction").toString()
            assertTrue(systemText.contains("Wetter"))
            assertTrue(systemText.contains("regnen"))
            assertTrue(!systemText.contains("my-own-words"))
        }

    @Test
    fun reply_parsesGradesAndWords_andFiltersBlankWords() =
        runTest {
            val replyWithWords =
                TutorReplyFixtures.GRADING_REPLY_TWO_ITEMS.replace(
                    "\"words\": []",
                    "\"words\": [{\"normalForm\": \"der Tourist, -en\", " +
                    "\"wordClass\": \"NOUN\"}, " +
                        "{\"normalForm\": \"  \", \"wordClass\": \"NOUN\"}]",
                )
            val engine = MockEngine { json(geminiEnvelope(replyWithWords)) }

            val reply =
                GeminiTutorProvider(
                    FakeApiKeyStore(),
                    engine = engine,
                ).reply(request()).getOrThrow()

            assertEquals(MistakeCategory.VERB_CONJUGATION, reply.grades.last().mistakeCategory)
            assertEquals("der Tourist, -en", reply.words.single().normalForm)
            val first = reply.grades.first()
            assertEquals("1", first.itemId)
            assertEquals(false, first.correct)
            assertEquals("stehe", first.correctAnswer)
            assertEquals("die", first.userAnswer)
            assertEquals("The sentence requires the verb stehe for aufstehen.", first.reason)
        }

    @Test
    fun reply_retriesAServerError_thenSucceeds() =
        runTest {
            var calls = 0
            val engine =
                MockEngine {
                    if (++calls == 1) {
                        json("{}", HttpStatusCode.ServiceUnavailable)
                    } else {
                        json(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                    }
                }

            val result = GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(request())

            assertTrue(result.isSuccess)
            assertEquals(2, calls)
        }

    @Test
    fun reply_mapsRejectedKeyRetiredModelAndSafetyStop_withSingleAttempt() =
        runTest {
            val badKey = """{"error":{"message":"API key not valid."}}"""
            val detailBadKey =
                """{"error":{"message":"bad","details":[{"reason":"API_KEY_INVALID"}]}}"""
            val stopped = """{"candidates":[{"finishReason":"SAFETY"}]}"""
            val promptBlocked = """{"promptFeedback":{"blockReason":"SAFETY"}}"""

            assertEquals(TutorError.InvalidKey, errorFor(HttpStatusCode.BadRequest, badKey))
            assertEquals(TutorError.InvalidKey, errorFor(HttpStatusCode.BadRequest, detailBadKey))
            assertEquals(TutorError.InvalidKey, errorFor(HttpStatusCode.Forbidden, "{}"))
            assertEquals(TutorError.ModelRetired, errorFor(HttpStatusCode.NotFound, "{}"))
            assertEquals(TutorError.Blocked, errorFor(HttpStatusCode.OK, stopped))
            assertEquals(TutorError.Blocked, errorFor(HttpStatusCode.OK, promptBlocked))
        }

    @Test
    fun reply_rejectsBlankKeyAndThrowingKeyStore_andTrimsWhitespace() =
        runTest {
            val noNet = MockEngine { error("must not call network") }
            assertEquals(
                TutorError.InvalidKey,
                (
                    GeminiTutorProvider(
                        FakeApiKeyStore("   \n"),
                        engine = noNet,
                    ).reply(request()).exceptionOrNull() as TutorException
                ).error,
            )
            val failingStore =
                object : ApiKeyStore {
                    override suspend fun load(): String = error("keystore broken")

                    override suspend fun save(key: String) = Unit

                    override suspend fun clear() = Unit
                }
            assertEquals(
                TutorError.InvalidKey,
                (
                    GeminiTutorProvider(
                        failingStore,
                        engine = noNet,
                    ).reply(request()).exceptionOrNull() as TutorException
                ).error,
            )
            var seenHeader: String? = null
            val trimEngine =
                MockEngine { req ->
                    seenHeader = req.headers[GeminiConfig.API_KEY_HEADER]
                    json(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                }
            GeminiTutorProvider(
                FakeApiKeyStore("  test-key\n"),
                engine = trimEngine,
            ).reply(request()).getOrThrow()
            assertEquals("test-key", seenHeader)
        }

    @Test
    fun reply_ignoresThoughtParts_andCoercesNullUsageCounts() =
        runTest {
            val inner = jsonQuote(TutorReplyFixtures.OPENING_REPLY_8_ITEMS)
            val envelope =
                """{"candidates":[{"content":{"parts":[""" +
                """{"text":"thinking...","thought":true},{"text":$inner}]}}],""" +
                    """"usageMetadata":{"promptTokenCount":null,"candidatesTokenCount":5,""" +
                """"thoughtsTokenCount":null}}"""
            val provider =
                GeminiTutorProvider(FakeApiKeyStore(), engine = MockEngine { json(envelope) })

            val reply = provider.reply(request()).getOrThrow()

            assertEquals(8, reply.items.size)
            assertEquals(0L, reply.usage.inputTokens)
            assertEquals(5L, reply.usage.outputTokens)
        }

    @Test
    fun reply_mapsInnerMalformedJsonAndUnknownEnums_toMalformed_withOneAttempt() =
        runTest {
            suspend fun assertMalformedOnce(innerJson: String) {
                var calls = 0
                val engine =
                    MockEngine {
                        calls++
                        json(geminiEnvelope(innerJson))
                    }
                val err =
                    (
                        GeminiTutorProvider(
                            FakeApiKeyStore(),
                            engine = engine,
                        ).reply(request()).exceptionOrNull() as TutorException
                    ).error
                assertEquals(TutorError.Malformed, err)
                assertEquals(1, calls)
            }
            assertMalformedOnce("{not valid")
            assertMalformedOnce(
                TutorReplyFixtures.OPENING_REPLY_8_ITEMS.replace("\"A1\"", "\"C1\""),
            )
            assertMalformedOnce(
                TutorReplyFixtures.GRADING_REPLY_TWO_ITEMS.replace(
                    "VERB_CONJUGATION",
                    "UNKNOWN_CAT",
                ),
            )
            assertMalformedOnce(
                TutorReplyFixtures.GRADING_REPLY_TWO_ITEMS.replace(
                    "\"words\": []",
                    "\"words\": [{\"normalForm\": \"der Tisch\", \"wordClass\": \"UNKNOWN_WC\"}]",
                ),
            )
        }

    @Test
    fun reply_retriesTransportErrors408And5xx_upToThreeAttempts() =
        runTest {
            var ioCalls = 0
            val ioEngine =
                MockEngine {
                    ioCalls++
                    throw IOException("dropped")
                }
            assertEquals(
                TutorError.Network,
                (
                    GeminiTutorProvider(
                        FakeApiKeyStore(),
                        engine = ioEngine,
                    ).reply(request()).exceptionOrNull() as TutorException
                ).error,
            )
            assertEquals(3, ioCalls)

            var timeoutCalls = 0
            val timeoutEngine =
                MockEngine {
                    timeoutCalls++
                    json("{}", HttpStatusCode.RequestTimeout)
                }
            assertEquals(
                TutorError.Unavailable,
                (
                    GeminiTutorProvider(
                        FakeApiKeyStore(),
                        engine = timeoutEngine,
                    ).reply(request()).exceptionOrNull() as TutorException
                ).error,
            )
            assertEquals(3, timeoutCalls)

            var serverCalls = 0
            val serverEngine =
                MockEngine {
                    serverCalls++
                    json("{}", HttpStatusCode.ServiceUnavailable)
                }
            assertEquals(
                TutorError.Unavailable,
                (
                    GeminiTutorProvider(
                        FakeApiKeyStore(),
                        engine = serverEngine,
                    ).reply(request()).exceptionOrNull() as TutorException
                ).error,
            )
            assertEquals(3, serverCalls)
        }

    @Test
    fun reply_reportsATimedOutConnectionAsUnavailable() =
        runTest {
            val slow = MockEngine { throw SocketTimeoutException("slow") }

            val result = GeminiTutorProvider(FakeApiKeyStore(), engine = slow).reply(request())

            val failure = result.exceptionOrNull() as TutorException
            assertEquals(TutorError.Unavailable, failure.error)
        }

    @Test
    fun reply_rejectsAKeyAHeaderCannotCarry_withoutNetworkOrTrace() =
        runTest {
            val traces = mutableListOf<TutorAttemptTrace>()
            val noNet = MockEngine { error("must not call network") }
            val provider =
                GeminiTutorProvider(FakeApiKeyStore("secret\nkey"), engine = noNet) {
                    traces.add(it)
                }

            val err = (provider.reply(request()).exceptionOrNull() as TutorException).error

            assertEquals(TutorError.InvalidKey, err)
            assertTrue(traces.isEmpty())
        }

    @Test
    fun reply_mapsABadRequestNotAboutTheKey_toMalformed() =
        runTest {
            val body =
                """{"error":{"message":"Invalid JSON payload","status":"INVALID_ARGUMENT"}}"""

            assertEquals(TutorError.Malformed, errorFor(HttpStatusCode.BadRequest, body))
        }

    @Test
    fun reply_mapsASafetyStopWithoutParts_toBlocked() =
        runTest {
            val body = """{"candidates":[{"content":{"role":"model"},"finishReason":"SAFETY"}]}"""

            assertEquals(TutorError.Blocked, errorFor(HttpStatusCode.OK, body))
        }

    @Test
    fun reply_givesEachCallASixtySecondTimeout() =
        runTest {
            var timeouts: HttpTimeoutConfig? = null
            val engine =
                MockEngine { req ->
                    timeouts = req.getCapabilityOrNull(HttpTimeoutCapability)
                    json(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                }

            GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(request())

            assertEquals(60_000L, timeouts?.requestTimeoutMillis)
            assertEquals(60_000L, timeouts?.socketTimeoutMillis)
        }

    @Test
    fun reply_letsCancellationThrough() =
        runTest {
            val engine = MockEngine { throw CancellationException("left the screen") }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)

            assertFailsWith<CancellationException> { provider.reply(request()) }
        }

    @Test
    fun reply_reportsTraceOnUnparseable200Envelope() =
        runTest {
            val traces = mutableListOf<TutorAttemptTrace>()
            val engine =
                MockEngine { respond(content = "<html>bad</html>", status = HttpStatusCode.OK) }
            val provider =
                GeminiTutorProvider(FakeApiKeyStore(), engine = engine) { traces.add(it) }

            val err = (provider.reply(request()).exceptionOrNull() as TutorException).error

            assertEquals(TutorError.Malformed, err)
            assertEquals(listOf(TutorAttemptTrace(1, 200, "<html>bad</html>")), traces)
        }

    @Test
    fun reply_serializesEmptyHistoryTurnTextExplicitly() =
        runTest {
            var bodyText = ""
            val engine =
                MockEngine { req ->
                    bodyText = req.body.toByteArray().decodeToString()
                    json(geminiEnvelope(TutorReplyFixtures.OPENING_REPLY_8_ITEMS))
                }
            val provider = GeminiTutorProvider(FakeApiKeyStore(), engine = engine)
            val req = request(history = listOf(TutorTurn(TutorTurnRole.USER, "")))

            provider.reply(req)

            val parsed = Json.parseToJsonElement(bodyText).jsonObject
            val parts = parsed["contents"]!!.jsonArray[1].jsonObject["parts"]!!.jsonArray
            assertEquals("", parts[0].jsonObject["text"]!!.jsonPrimitive.content)
        }

    @Test
    fun aBilledReplyThatFails_carriesItsTokenUsage() =
        runTest {
            val engine = MockEngine { respond(geminiEnvelope("not the schema")) }

            val result = GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(request())

            val failure = result.exceptionOrNull() as TutorException
            assertEquals(TutorError.Malformed, failure.error)
            assertEquals(TokenUsage(100, 60), failure.usage)
        }

    @Test
    fun aBilledBlockedReply_carriesItsTokenUsage() =
        runTest {
            val blocked =
                """{"promptFeedback":{"blockReason":"SAFETY"},""" +
                    """"usageMetadata":{"promptTokenCount":100}}"""
            val engine = MockEngine { respond(blocked) }

            val result = GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(request())

            val failure = result.exceptionOrNull() as TutorException
            assertEquals(TutorError.Blocked, failure.error)
            assertEquals(TokenUsage(100, 0), failure.usage)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun rateLimitRetries_waitLongerEachTime() =
        runTest {
            val times = mutableListOf<Long>()
            val engine =
                MockEngine {
                    times.add(testScheduler.currentTime)
                    respond(content = "{}", status = HttpStatusCode.TooManyRequests)
                }

            GeminiTutorProvider(FakeApiKeyStore(), engine = engine).reply(request())

            assertEquals(listOf(500L, 1000L), times.zipWithNext { a, b -> b - a })
        }
}
