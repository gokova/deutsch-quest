Create an app that uses exercise prompts as exercise options in the app menu
Selecting one of them, starts the exercise with the default prompt of it
And user should be setting the configurations with options that AI provides or custom choice
It would be great if these prompts are provided as UI elements rather than big text prompt to answer
Then after game starts, user can answer the responses as text from the prompt editor in the UI
At the end of the game, we can give user to choose some options for keeping them continue practicising like Gemini does (see image)
Since we are gonna handle the communication with the AI in the app ourselves, maybe we should disable the exercises that depends on Live / Voice Mode
App should be secured for prompt injection and keep the conversation on German practice, if possible closely related to game that user plays
So that user cannot drift off from the topic or game by jumping from topic to topic
AI part should be BYOK type and communicate with Google Gemini but logic should be easily replaceable with Chat GPT or Anthropic Claude version
So single responsibility or code / feature seperation for AI part is important
We might also save the words etc in local database and then use them for quick quiz widgets
This widget can be infinite loop mode with random selection or something and we might also add some other exercise types to widget but not sure what
(anything that is bound to external material, like youtube video, should not be asked in quick quizes)
We might also try to implement where you left off feature and store a few conversation history to quickly jump back to it
But in an ideal scenario users should start an exercise, finish it, if the want to repeat same exercise or 
start another one, current exercise should be disposed and new exercise should start