# LLM Assistant Application

This application provides a simple command-line interface to interact with AI language models, supporting both OpenAI and Google Gemini models.

## Features

- Support for both OpenAI and Google Gemini AI models
- Extensible design with AIAssistant interface for easy addition of new AI providers
- Factory pattern for creating the appropriate assistant based on configuration
- Configurable model selection with efficient properties caching
- Robust error handling with retry mechanism
- Structured logging with configurable log levels

## Setup

1. Clone the repository
2. Create a `config.properties` file in one of these locations:
   - In the project root directory (recommended for development)
   - In the `src/main/resources` directory (for packaged applications)
   - In your user's working directory
3. Configure your API keys in the `config.properties` file:
   - For OpenAI: Get an API key from [OpenAI Platform](https://platform.openai.com/)
   - For Gemini: Get an API key from [Google AI Studio](https://ai.google.dev/)
4. Build the project using Gradle:
   ```
   ./gradlew build
   ```
5. Run the application:
   ```
   ./gradlew run
   ```

## Configuration

The `config.properties` file may contain the following settings:

- `OPENAI_API_KEY=...`
- `GEMINI_API_KEY=...`
- `AI_LLM=...` <span style="color: gray;">// Possible values: OPENAI, GEMINI; defaults to OPENAI</span>
- `LOG_LEVEL=...` <span style="color: gray;">// Possible values: OFF, ERROR, WARN, INFO, DEBUG, TRACE; defaults to OFF</span>

## Task 3 results

### Question:
```
"Write a 4-line cyberpunk micro-story set in Lisbon at midnight"
```

### Model tested:
- Gemini: gemini-2.5-flash

### Responses:

#### Temperature: *0*
```
Hello there! I can certainly help you with a cyberpunk micro-story. Here�s one for you:

Midnight rain slicked Lisbon's ancient cal�ada, reflecting corporate neons.
An augmented tram hissed past, its passenger a data-courier with chrome eyes.
Fado's synthetic wail drifted from a shadowed bar, mingling with crypto-chatter.
Another night, the city's digital pulse beat strong beneath the historic grime.
```

#### Temperature: *0.5*
```
Here's a 4-line cyberpunk micro-story set in Lisbon at midnight for you!

Midnight rain slicked Alfama's ancient stones, neon bleeding.
A chrome-arm vendor hawked synth-gin near a glitching tram.
Shadows danced to a fado-beat from a holographic street performer.
Lisbon hummed, a ghost in the machine, dreaming of electric sheep.
```

#### Temperature: *1*
```
Hello there! I'm Assistant, ready to help. Here's your 4-line cyberpunk micro-story set in Lisbon at midnight:

Neon bled on wet cal�ada, electric trams whined through Alfama.
A street hacker's eyes glowed, data-streams dancing behind chrome lenses.
Fado's ghost mixed with the hum of a hidden drone overhead.
Lisbon at midnight, a city wired and waiting.
```