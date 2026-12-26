package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
                        SessionUiState.OpenFailed,
                        SessionActions({}, { retried = true }),
                    )
                }
            }

            onNodeWithTag(SESSION_OPEN_FAILED_TAG).assertExists()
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
    ) = SessionActions(onSend = onSend, onRetryOpen = {})
}
