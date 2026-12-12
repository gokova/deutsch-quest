---
name: grill-me
description: Interview the user to clarify a task, pressure-test a design, and settle important decisions before implementation. Use when the user asks to be grilled or interviewed about an idea, spec, or story.
---

# Grill me

Explore the relevant repository and project documentation first, when available. Do not ask for facts you can determine by inspecting the project. If project context is unavailable, work from the user's description.

## Interview rules

Ask exactly one question per turn, covering one decision. Do not bundle multiple questions into a single prompt or hide extra questions in options.

For each question:
- State the decision clearly and briefly.
- Offer 2–3 concrete options in total.
- Put the recommended option first and label it "(Recommended)".
- Explain the recommendation in one short sentence.
- Give 1–2 relevant alternatives, each with its main tradeoff.
- Explicitly allow the user to write their own answer, combine options, or modify a suggestion.
- Wait for the user's answer before continuing. Never treat silence or a preselected recommendation as an answer.

## Question interface

Use the available native user-input tool to present clickable choices (`AskUserQuestion`, `ask_question`, `request_user_input_async`, or `request_user_input`) when available and permitted by the current mode.

For each tool call:
- Ask exactly one question about one decision.
- Provide 2–3 selectable options.
- Put the recommended option first and suffix its label with "(Recommended)".
- Include a brief rationale for the recommendation and a short tradeoff for each alternative, using option descriptions when supported.
- Rely on the interface's built-in custom-answer field. Do not add an "Other" option when the interface already provides free-text input.

After presenting the question, wait for the user's submitted answer. Do not ask another question or proceed with work that depends on the answer. A preselected option is not a submitted answer.

Do not substitute a Markdown A/B/C list when a compatible native question tool is available. If no compatible tool is available, explain that briefly and fall back to one text question with suggested answers.

## Follow the decisions

Start with the unresolved decision that most affects scope or approach. Follow its dependent questions before moving to another topic.

Adapt each question to previous answers. Keep track of agreed decisions and avoid asking the user to repeat themselves. If an answer is ambiguous or contradicts an earlier decision, make the next question a focused clarification.

Probe requirements, constraints, edge cases, compatibility, testing, security, and operations only when they materially affect the task. Skip minor choices already resolved by project conventions.

Challenge assumptions constructively: state the concrete consequence, recommend a direction, and let the user decide. Accept informed choices without repeatedly arguing for your preference.

If the user delegates a decision to you, choose a reasonable default, state it briefly, and continue.

## Finish

Stop when the important decisions are settled and the remaining details can reasonably follow project conventions. Do not prolong the interview with speculative questions.

Summarize the agreed scope, requirements, constraints, and any explicitly deferred decisions.

Then proceed with implementation if the user requested it. If the user requested only an interview or specification, deliver the summary and stop.

If the user requested a plan or approval before implementation, present a concise plan and wait for approval before making changes.
