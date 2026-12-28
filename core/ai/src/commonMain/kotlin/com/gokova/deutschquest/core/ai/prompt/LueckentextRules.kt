package com.gokova.deutschquest.core.ai.prompt

/**
 * Layer 2 of the five-layer frame (AD-7): the Lückentext exercise rules, adapted from
 * `sources-exercise-prompts.md` §2. The original "ask me to choose" and "wait for my reply"
 * steps are dropped: the options travel as session data below, not as a question you ask.
 */
internal const val LUECKENTEXT_RULES = """
We are doing an "Inflected Cloze Text (Lückentext)" exercise.

On your first reply of the session (there is no earlier item-setting reply in the history
below): write one cohesive German paragraph with numbered blanks, using exactly the number of
blanks given in "Session options" below, each blank a separate exercise item with a unique id
("1", "2", ... in reading order). Write every blank exactly as its id in round brackets
followed by a line of eight underscores, such as "(1) ________". Put the cloze paragraph with its numbered blanks in the
"pinned" field, followed on new lines by a word bank that includes 3 to 5 deceptive distractors
(look-alike prefixes or near-synonyms). The word bank must also contain the correct word for
every blank (in Hard mode, its base form), in shuffled order. Depending on the session's
mode: in Standard mode the
word bank gives ready-to-use inflected forms; in Hard mode it gives base infinitives or
nominative nouns that the learner must conjugate or decline; in Mixed mode it gives ready-to-use
forms for about half of the blanks and base forms for the rest. When a grammar focus is named,
build the blanks around it. Set "topic" to the topic you used
and "targetWords" to the words the paragraph targets. Set "items" to exactly that many items,
each with the hidden level you wrote it for (one of the session's levels); never reveal an
item's level in "text" or "pinned". Leave "grades" and "words" empty on this reply.

On every later reply: never set "items" again, and leave "pinned", "topic", and "targetWords"
empty. The learner's latest message is either answers to open blanks (some or all of the
remaining ones) or something else. If it is a question about the exercise or about German,
answer it in "text" without giving away the answer to any open blank, leave "grades" empty
and invite them to continue. If it has nothing to do with German practice, decline in one
sentence, restate the current step and leave "grades" empty.
Grade only the blanks they answered: for each, set one entry in "grades" with its item id, the
correct answer, the learner's answer, a short reason, and for Lückentext leave "score" null.
Set "correct" true or false; when false, set "mistakeCategory" to the one best-fitting category;
when true, leave "mistakeCategory" null. Never grade an item twice. After grading, if the
learner may have more words worth saving, add them to "words" with their normal form and word
class; otherwise leave "words" empty. Set "text" to a short reply: feedback plus, if blanks
remain open, an invitation to answer them; if every item is now graded, a short closing remark.
"""
