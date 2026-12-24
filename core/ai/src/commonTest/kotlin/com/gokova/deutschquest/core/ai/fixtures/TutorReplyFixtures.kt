package com.gokova.deutschquest.core.ai.fixtures

/**
 * Real Gemini (`gemini-3.5-flash-lite`) structured-output replies captured verbatim from the AD-25
 * `-PliveGemini` probe (`LiveGeminiProbeTest`).
 */
object TutorReplyFixtures {
    val OPENING_REPLY_8_ITEMS =
        """
        {
          "text": "Welcome to the exercise! Please conjugate or decline the words from the word bank to fill in the blanks 1 to 8.",
          "pinned": "Jeden Morgen (1) ich früh auf. In der Küche (2) ich Kaffee. Dann nehme ich eine kalte (3). Um acht Uhr fahre ich zur (4). Meistens nehme ich den (5). Am Nachmittag (6) ich nach Hause. Abends lese ich ein gutes (7). Um elf Uhr (8) ich endlich. Word bank: Arbeit, aufstehen, aufwachen, Bus, Buch, Dusche, gehen, rennen, schlafen, Tee, trinken, Zeitung",
          "topic": "Mein Morgen",
          "targetWords": [
            "aufstehen",
            "trinken",
            "Dusche",
            "Arbeit",
            "Bus",
            "gehen",
            "Buch",
            "schlafen"
          ],
          "items": [
            {"id": "1", "level": "A1"},
            {"id": "2", "level": "A1"},
            {"id": "3", "level": "A1"},
            {"id": "4", "level": "A1"},
            {"id": "5", "level": "A1"},
            {"id": "6", "level": "A1"},
            {"id": "7", "level": "A1"},
            {"id": "8", "level": "A1"}
          ],
          "grades": [],
          "words": []
        }
        """.trimIndent()

    val GRADING_REPLY_TWO_ITEMS =
        """
        {
          "text": "That is not quite right for 1 and 2. Item 1 needs the verb stehe and item 2 needs esse. Please continue with the remaining blanks.",
          "pinned": "",
          "topic": "",
          "targetWords": [],
          "items": [],
          "grades": [
            {
              "itemId": "1",
              "correct": false,
              "score": null,
              "correctAnswer": "stehe",
              "userAnswer": "die",
              "reason": "The sentence requires the verb stehe for aufstehen.",
              "mistakeCategory": "VERB_CONJUGATION"
            },
            {
              "itemId": "2",
              "correct": false,
              "score": null,
              "correctAnswer": "esse",
              "userAnswer": "falsch",
              "reason": "The sentence requires the verb esse for eating.",
              "mistakeCategory": "VERB_CONJUGATION"
            }
          ],
          "words": []
        }
        """.trimIndent()
}
