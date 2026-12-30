package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Smoke test of the session screen; every platform runs it (Android host, iOS simulator). */
@OptIn(ExperimentalTestApi::class)
abstract class SessionContentContract {
    private val content =
        SessionUiState.Content(
            pinnedText = "Text (1)___",
            messages = listOf(ChatMessageUi(fromUser = false, text = "Los")),
            isSending = false,
            isFinished = false,
            summary = null,
        )

    @Test
    fun opening_showsTheTypingBubble() =
        runComposeUiTest {
            setContent { DeutschQuestTheme { SessionContent(SessionUiState.Opening, actions()) } }

            onNodeWithTag(SESSION_OPENING_TAG).assertExists()
        }

    @Test
    fun openFailed_showsRetryAndInvokesAction() =
        runComposeUiTest {
            var retried = false
            setContent {
                DeutschQuestTheme {
                    SessionContent(
                        SessionUiState.OpenFailed(),
                        SessionActions({}, { retried = true }),
                    )
                }
            }

            onNodeWithTag(SESSION_FAILURE_TAG).assertExists()
            onNodeWithTag(SESSION_RETRY_TAG).performClick()
            assertTrue(retried)
        }

    @Test
    fun pinnedText_hidesWhenEmpty() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme { SessionContent(content.copy(pinnedText = ""), actions()) }
            }

            onNodeWithTag(SESSION_PINNED_TEXT_TAG).assertDoesNotExist()
        }

    @Test
    fun pinnedText_togglesWhenLong() =
        runComposeUiTest {
            val longText = List(100) { "Line $it mit vielen Wörtern." }.joinToString("\n")
            setContent {
                DeutschQuestTheme { SessionContent(content.copy(pinnedText = longText), actions()) }
            }

            onNodeWithTag(SESSION_PINNED_TEXT_TAG).assertExists()
            onNodeWithText("Full text ▾").assertExists()
            onNodeWithTag(SESSION_PINNED_TOGGLE_TAG).performClick()
            onNodeWithText("Full text ▴").assertExists()
            onNodeWithTag(SESSION_SEND_TAG).assertIsDisplayed()
        }

    @Test
    fun typingThenSend_sendsAllLines_andClearsAndDisablesBlank() =
        runComposeUiTest {
            var sent = ""
            setContent { DeutschQuestTheme { SessionContent(content, actions { sent = it }) } }

            onNodeWithTag(SESSION_SEND_TAG).assertIsNotEnabled()
            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).performTextInput("   ")
            onNodeWithTag(SESSION_SEND_TAG).assertIsNotEnabled()
            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).performTextInput("\n1\n2\n3")
            onNodeWithTag(SESSION_SEND_TAG).performClick()

            assertEquals("   \n1\n2\n3", sent)
            onNodeWithTag(
                SESSION_ANSWER_FIELD_TAG,
            ).assertTextEquals("Your answers, one per line…", "")
        }

    @Test
    fun whileSending_sendIsDisabled_andTheTutorIsTyping() =
        runComposeUiTest {
            val sending = content.copy(isSending = true)
            setContent { DeutschQuestTheme { SessionContent(sending, actions()) } }

            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).performTextInput("x")
            onNodeWithTag(SESSION_SEND_TAG).assertIsNotEnabled()
            onNodeWithTag(SESSION_TYPING_TAG).assertExists()
        }

    @Test
    fun aGradedTurn_showsWrongAndCorrectRowsWithAllDetails() =
        runComposeUiTest {
            val wrong =
                GradeRowUi("1", false, "den", "der", "Akkusativ", MistakeCategory.CASE_ENDINGS)
            val right = GradeRowUi("2", true, "mit", "mit", "Richtig", null)
            val graded =
                content.copy(
                    messages = listOf(ChatMessageUi(false, "Fast", grades = listOf(wrong, right))),
                )
            setContent { DeutschQuestTheme { SessionContent(graded, actions()) } }

            onNodeWithTag(SESSION_GRADING_CARD_TAG).assertExists()
            onNodeWithContentDescription(
                "Item 1, wrong. Correct: den. You wrote der. Akkusativ Category: Case endings.",
            ).assertExists()
            onNodeWithContentDescription("Item 2, correct. Answer: mit. Richtig").assertExists()
            listOf("✗", "1 · den", "(you wrote der)", "Akkusativ", "Case endings").forEach {
                onNodeWithText(it, useUnmergedTree = true).assertExists()
            }
            listOf("✓", "2 · mit", "Richtig").forEach {
                onNodeWithText(it, useUnmergedTree = true).assertExists()
            }
            listOf("A1", "A2", "B1", "B2").forEach { level ->
                onNodeWithText(level, substring = true, useUnmergedTree = true).assertDoesNotExist()
            }
        }

    @Test
    fun userMessageBubble_preservesThreeLines() =
        runComposeUiTest {
            val threeLines = "1: den\n2: die\n3: das"
            val multiLine =
                content.copy(messages = listOf(ChatMessageUi(fromUser = true, text = threeLines)))
            setContent { DeutschQuestTheme { SessionContent(multiLine, actions()) } }

            onNodeWithText(threeLines).assertExists()
        }

    @Test
    fun mistakeCategories_allHaveLabels() {
        assertEquals(16, MistakeCategory.entries.size)
        MistakeCategory.entries.forEach { category -> category.label() }
    }

    @Test
    fun aFinishedSession_showsTheSummaryValues_andNoComposer() =
        runComposeUiTest {
            val summary =
                SessionSummaryUi(
                    correctCount = 2,
                    totalCount = 4,
                    perLevel = listOf(LevelScoreUi(Level.B1, 2, 2), LevelScoreUi(Level.A2, 0, 2)),
                    mistakeCounts = listOf(MistakeCountUi(MistakeCategory.CASE_ENDINGS, 2)),
                )
            val finished = content.copy(isFinished = true, summary = summary)
            setContent { DeutschQuestTheme { SessionContent(finished, actions()) } }

            onNodeWithTag(SESSION_SUMMARY_CARD_TAG).assertExists()
            onNodeWithText("2 / 4").assertExists()
            onNodeWithText("B1 2/2 · A2 0/2").assertExists()
            onNodeWithText("Case endings: 2").assertExists()
            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).assertDoesNotExist()
        }

    @Test
    fun aLongChat_scrollsToTheSummary() =
        runComposeUiTest {
            val long =
                content.copy(
                    messages = List(30) { ChatMessageUi(fromUser = false, text = "Zeile $it") },
                    isFinished = true,
                    summary = SessionSummaryUi(1, 1, emptyList(), emptyList()),
                )
            setContent { DeutschQuestTheme { SessionContent(long, actions()) } }

            onNodeWithTag(SESSION_SUMMARY_CARD_TAG).assertIsDisplayed()
        }

    @Test
    fun aLongChatMidSession_scrollsToTheLatestMessage() =
        runComposeUiTest {
            val long =
                content.copy(
                    messages = List(30) { ChatMessageUi(fromUser = false, text = "Zeile $it") },
                )
            setContent { DeutschQuestTheme { SessionContent(long, actions()) } }

            onNodeWithText("Zeile 29").assertIsDisplayed()
        }

    @Test
    fun theSummaryChips_leadToTheirActions() =
        runComposeUiTest {
            val tapped = mutableListOf<String>()
            val finished =
                content.copy(
                    isFinished = true,
                    summary = SessionSummaryUi(1, 1, emptyList(), emptyList()),
                )
            val keepPractising =
                KeepPractisingActions(
                    onRepeat = { tapped.add("repeat") },
                    onHarder = { tapped.add("harder") },
                    onNewTopic = { tapped.add("topic") },
                    onOtherExercise = { tapped.add("other") },
                )
            setContent {
                DeutschQuestTheme {
                    SessionContent(finished, SessionActions({}, {}, keepPractising))
                }
            }

            listOf("Repeat", "Harder", "New topic", "Other exercise").forEach {
                onNodeWithText(it).performClick()
            }

            assertEquals(listOf("repeat", "harder", "topic", "other"), tapped)
        }

    @Test
    fun theSetupSheet_showsEveryRow_andStarts() =
        runComposeUiTest {
            var started = false
            val state =
                SetupUiState.Content(
                    options = DEFAULT_SESSION_OPTIONS,
                    focusChips = listOf("CASE_ENDINGS"),
                    topicChips = listOf("Reisen"),
                )
            setContent {
                DeutschQuestTheme {
                    SetupSheetContent(state, SetupActions(onStart = { started = true }))
                }
            }

            listOf("Standard", "Hard", "Mixed", "Case endings", "Reisen").forEach {
                onNodeWithText(it).assertExists()
            }
            listOf("A1", "8", "Standard").forEach { onNodeWithText(it).assertIsSelected() }
            listOf("B2", "10", "Hard", "Mixed", "Case endings", "Reisen").forEach {
                onNodeWithText(it).assertIsNotSelected()
            }
            assertEquals(2, onAllNodesWithText("Tutor picks").fetchSemanticsNodes().size)
            repeat(2) { index -> onAllNodesWithText("Tutor picks")[index].assertIsSelected() }
            repeat(2) { index -> onAllNodesWithText("Custom")[index].assertIsNotSelected() }
            onNodeWithTag(SETUP_START_TAG).performScrollTo().performClick()

            assertTrue(started)
        }

    @Test
    fun theSetupSheet_deduplicatesCollidingPresetAndCachedFocus_andHighlightsSelected() =
        runComposeUiTest {
            val state =
                SetupUiState.Content(
                    options =
                        DEFAULT_SESSION_OPTIONS.copy(
                            levels = listOf(Level.A2, Level.B1),
                            itemCount = 10,
                            mode = PracticeMode.MIXED,
                            focus = "CASE_ENDINGS",
                            topic = "Reisen",
                        ),
                    focusChips = listOf("Case endings", "Passiv", "CASE_ENDINGS"),
                    topicChips = listOf("Reisen"),
                )
            setContent { DeutschQuestTheme { SetupSheetContent(state, SetupActions()) } }

            onNodeWithText("Case endings").assertIsSelected()
            onNodeWithText("Passiv").assertIsNotSelected()
            onNodeWithText("Reisen").assertIsSelected()
            listOf("A2", "B1", "10", "Mixed").forEach { onNodeWithText(it).assertIsSelected() }
            onNodeWithText("A1").assertIsNotSelected()
        }

    @Test
    fun sessionHeader_showsExerciseTitleAndSetupSummary() =
        runComposeUiTest {
            val options =
                SessionOptions(
                    levels = listOf(Level.A2, Level.B1),
                    itemCount = 10,
                    mode = PracticeMode.MIXED,
                )
            setContent { DeutschQuestTheme { SessionHeader(options = options, onBack = {}) } }

            onNodeWithText("Lückentext").assertExists()
            onNodeWithText("A2+B1 · 10 blanks · Mixed").assertExists()
        }

    @Test
    fun newTopic_scrollsAShortSheetToTheTopicRow() =
        runComposeUiTest {
            val state =
                SetupUiState.Content(
                    options = DEFAULT_SESSION_OPTIONS,
                    focusChips = listOf("CASE_ENDINGS"),
                    topicChips = listOf("Reisen"),
                )
            setContent {
                DeutschQuestTheme {
                    Box(Modifier.height(240.dp)) {
                        SetupSheetContent(state, SetupActions(), showTopicRow = true)
                    }
                }
            }

            onNodeWithText("Reisen").assertIsDisplayed()
            onNodeWithText("Lückentext").assertIsNotDisplayed()
        }

    private fun actions(
        onSend: (String) -> Unit = {
        },
    ) = SessionActions(onSend = onSend, onRetry = {})

    @Test
    fun aRejectedKey_offersCheckKeyAndRetry_andARetiredModelNeither() =
        runComposeUiTest {
            var checked = 0
            var retried = 0
            var state by mutableStateOf<SessionUiState>(
                SessionUiState.OpenFailed(SessionFailure.KEY_REJECTED),
            )
            setContent {
                DeutschQuestTheme {
                    SessionContent(
                        state,
                        SessionActions(
                            onSend = {},
                            onRetry = { retried++ },
                            onCheckKey = { checked++ },
                        ),
                    )
                }
            }

            onNodeWithTag(SESSION_CHECK_KEY_TAG).performClick()
            onNodeWithTag(SESSION_RETRY_TAG).performClick()
            assertEquals(1 to 1, checked to retried)

            state = SessionUiState.OpenFailed(SessionFailure.MODEL_RETIRED)
            waitForIdle()

            onNodeWithTag(SESSION_CHECK_KEY_TAG).assertDoesNotExist()
            onNodeWithTag(SESSION_RETRY_TAG).assertDoesNotExist()
        }

    @Test
    fun aFailedSend_disablesSend_exceptForARejectedReply() =
        runComposeUiTest {
            var state by mutableStateOf(content.copy(failure = SessionFailure.UNREACHABLE))
            setContent { DeutschQuestTheme { SessionContent(state, actions()) } }
            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).performTextInput("x")
            onNodeWithTag(SESSION_SEND_TAG).assertIsNotEnabled()

            state = content.copy(failure = SessionFailure.REJECTED)
            waitForIdle()

            onNodeWithTag(SESSION_SEND_TAG).assertIsEnabled()
        }

    @Test
    fun anUnstoredAnswer_comesBackIntoTheField() =
        runComposeUiTest {
            var state by mutableStateOf(content)
            setContent { DeutschQuestTheme { SessionContent(state, actions()) } }

            state = content.copy(unsentAnswer = "lost answer")
            waitForIdle()

            onNodeWithTag(SESSION_ANSWER_FIELD_TAG)
                .assertTextContains("lost answer")

            state = content.copy(unsentAnswer = null)
            waitForIdle()

            onNodeWithTag(SESSION_ANSWER_FIELD_TAG)
                .assertTextContains("lost answer")
        }

    @Test
    fun theSameAnswerFailingAgain_comesBackIntoTheField() =
        runComposeUiTest {
            val failed = content.copy(unsentAnswer = "lost answer")
            setContent { DeutschQuestTheme { SessionContent(failed, actions()) } }

            // The state ends where it was, as when the failure follows the send at once.
            onNodeWithTag(SESSION_SEND_TAG).performClick()
            waitForIdle()

            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).assertTextContains("lost answer")
        }

    @Test
    fun aRestoredAnswerThatIsSent_leavesTheFieldEmpty() =
        runComposeUiTest {
            var state by mutableStateOf(content.copy(unsentAnswer = "lost answer"))
            val send: (String) -> Unit = { state = content.copy(unsentAnswer = null) }
            setContent { DeutschQuestTheme { SessionContent(state, actions(onSend = send)) } }

            onNodeWithTag(SESSION_SEND_TAG).performClick()
            waitForIdle()

            // A disabled Send button means the field holds no text.
            onNodeWithTag(SESSION_SEND_TAG).assertIsNotEnabled()
        }

    @Test
    fun anEditedUnstoredAnswer_survivesRecreation() =
        runComposeUiTest {
            // StateRestorationTester throws NotImplementedError on iOS (no encode step), so the
            // saved values go from one registry to the next by hand.
            var registry by mutableStateOf(SaveableStateRegistry(null) { true })
            var shown by mutableStateOf(true)
            var state by mutableStateOf(content)
            setContent {
                CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                    // Hide and show, not key(): a new key would change the saved keys.
                    if (shown) DeutschQuestTheme { SessionContent(state, actions()) }
                }
            }
            state = content.copy(unsentAnswer = "lost answer")
            waitForIdle()
            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).performTextReplacement("edited answer")

            val saved = registry.performSave()
            shown = false
            waitForIdle()
            registry = SaveableStateRegistry(saved) { true }
            shown = true
            waitForIdle()

            onNodeWithTag(SESSION_ANSWER_FIELD_TAG).assertTextContains("edited answer")
        }

    @Test
    fun eachFailure_showsItsOwnText() =
        runComposeUiTest {
            var state by mutableStateOf(content)
            setContent { DeutschQuestTheme { SessionContent(state, actions()) } }

            mapOf(
                SessionFailure.UNREACHABLE to "No connection. Answer saved.",
                SessionFailure.REJECTED to "No usable reply. Answer saved.",
                SessionFailure.BUSY to "Gemini is busy. Answer saved.",
                SessionFailure.BLOCKED to "Reply blocked. Answer saved.",
                SessionFailure.RATE_LIMITED to "Free limit reached.",
                SessionFailure.KEY_REJECTED to "Gemini key rejected.",
                SessionFailure.MODEL_RETIRED to "Model retired.",
                SessionFailure.NO_REPLY to "No reply yet. Answer saved.",
            ).forEach { (failure, text) ->
                state = content.copy(failure = failure)
                waitForIdle()
                onNodeWithText(text, substring = true).assertExists()
            }
        }

    @Test
    fun aShortNotice_keepsRetryOnTheSameRow() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    Box(Modifier.requiredWidth(400.dp)) {
                        SessionContent(content.copy(failure = SessionFailure.NO_REPLY), actions())
                    }
                }
            }

            val text = onNodeWithText("No reply yet.", substring = true).getUnclippedBoundsInRoot()
            val retry = onNodeWithTag(SESSION_RETRY_TAG).getUnclippedBoundsInRoot()
            assertTrue(retry.left >= text.right)
            assertTrue(retry.top < text.bottom && retry.bottom > text.top)
        }

    @Test
    fun aWholeScreenError_putsRetryOnItsOwnLine() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SessionContent(SessionUiState.OpenFailed(SessionFailure.UNREACHABLE), actions())
                }
            }

            val text = onNodeWithText("No connection.").getUnclippedBoundsInRoot()
            val retry = onNodeWithTag(SESSION_RETRY_TAG).getUnclippedBoundsInRoot()
            assertTrue(retry.top >= text.bottom)
        }

    @Test
    fun aNarrowNotice_dropsRetryBelowTheText() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    Box(Modifier.width(220.dp)) {
                        SessionContent(content.copy(failure = SessionFailure.NO_REPLY), actions())
                    }
                }
            }

            val text = onNodeWithText("No reply yet.", substring = true).getUnclippedBoundsInRoot()
            val retry = onNodeWithTag(SESSION_RETRY_TAG).getUnclippedBoundsInRoot()
            assertTrue(retry.top >= text.bottom)
        }

    @Test
    fun aFailureArrivingInALongChat_scrollsToRetry() =
        runComposeUiTest {
            val long =
                content.copy(
                    messages = List(30) { ChatMessageUi(fromUser = false, text = "Zeile $it") },
                    isSending = true,
                )
            var state by mutableStateOf(long)
            setContent { DeutschQuestTheme { SessionContent(state, actions()) } }
            waitForIdle()

            state = long.copy(isSending = false, failure = SessionFailure.UNREACHABLE)
            waitForIdle()

            onNodeWithTag(SESSION_RETRY_TAG).assertIsDisplayed()
        }
}
