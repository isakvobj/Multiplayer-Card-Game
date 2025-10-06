# Use of AI tools

## What we use AI for

### Explanations

AI can be useful for getting explanations for concepts we don't understand, if there is a lack of good explanations on the internet.
This is especially relevant for this project, as we have limited experience with java, java-fx and the other tools and frameworks in use.
The language models we use in this context are mainly standard chatbots, for instance ChatGPT, Gemini and Claude.

### Debugging

AI can also be useful for debugging, for example when getting an error message that we don't understand.
If the issue is resolved after speaking with a chatbot, we make sure to understand why the error was given and why the solution works.
Then the debugging will be easier the next time the error is encountered and we make sure the solution actually works.

### Smarter Autocomplete

Some code editors use a local LLM to give a smarter autocomplete, that can complete up to a whole line of code.
The auto complete does for the most part not affect the code quality, as the same code would have likely been written without the auto complete. We make a point of making sure that we understand any such auto generated code, so that we do not encounter unforeseen errors when the code interacts with the rest of the code base.

## What we do not use AI for

### Code generation

We do not use AI tools directly for code generation (except for the autocomplete).
The reason for this is that the AI can introduce bugs into the code, that we don't know of.
In addition, it is very important to understand how the code works, when for example debugging.
When you recieve code from a chatbot, it is too easy to paste the code into the project without understanding it. It is beneficial and important that we have a good understanding of our project and its code.
