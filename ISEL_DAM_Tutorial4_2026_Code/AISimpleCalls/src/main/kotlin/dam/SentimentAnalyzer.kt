package dam

import org.json.JSONObject

/**
 * Data class representing a sentiment analysis result
 * @param rating The sentiment rating on a 7-point scale (1-7)
 * @param justification The reasoning behind the sentiment rating
 */
data class SentimentResult(
    val rating: Int,
    val justification: String
)

/**
 * Enum class representing the different sentiment levels
 */
enum class SentimentLevel(val rating: Int, val description: String) {
    VERY_NEGATIVE(1, "Very Negative"),
    NEGATIVE(2, "Negative"),
    SLIGHTLY_NEGATIVE(3, "Slightly Negative"),
    NEUTRAL(4, "Neutral"),
    SLIGHTLY_POSITIVE(5, "Slightly Positive"),
    POSITIVE(6, "Positive"),
    VERY_POSITIVE(7, "Very Positive")
}

/**
 * SentimentAnalyzer interface defines the contract for sentiment analysis implementations.
 * Any class implementing this interface must provide methods for analyzing the sentiment
 * of user input.
 */
interface SentimentAnalyzer {
    /**
     * Analyzes the sentiment of the given input text on a 7-point scale.
     *
     * @param input The text to analyze for sentiment
     * @return A SentimentResult containing the rating (1-7) and justification
     * @throws Exception If sentiment analysis fails
     */
    suspend fun analyzeSentiment(input: String): SentimentResult
}

/**
 * Implementation of SentimentAnalyzer that uses an AIAssistant to perform sentiment analysis.
 * This class leverages the configured LLM (OpenAI or Gemini) to analyze text sentiment
 * on a 7-point scale with detailed justifications.
 *
 * @param aiAssistant The AIAssistant instance to use for analysis
 */
class SentimentAnalyzerImpl(private val aiAssistant: AIAssistant) : SentimentAnalyzer {

    /**
     * Analyzes the sentiment of the given input text.
     * Constructs a specific prompt for sentiment analysis and processes the result.
     *
     * @param input The text to analyze for sentiment
     * @return A SentimentResult with rating (1-7) and justification
     */
    override suspend fun analyzeSentiment(input: String): SentimentResult {
        // Build the sentiment analysis prompt
        val sentimentPrompt = buildSentimentPrompt(input)

        // Call the AI Assistant to get the sentiment analysis
        val response = aiAssistant.apiCallWithBackoff(sentimentPrompt)

        // Parse the response as JSON
        return parseSentimentResponse(response)
    }

    /**
     * Builds a structured prompt for sentiment analysis.
     * The prompt instructs the AI to analyze the sentiment on a 7-point scale
     * and return the result in JSON format.
     *
     * @param input The user's text to analyze
     * @return A formatted prompt for sentiment analysis
     */
    private fun buildSentimentPrompt(input: String): String {
        return """
            You are an expert sentiment analyzer. Your task is to analyze the sentiment of the following text 
            on a 7-point scale:
            
            1 = Very Negative
            2 = Negative
            3 = Slightly Negative
            4 = Neutral
            5 = Slightly Positive
            6 = Positive
            7 = Very Positive
            
            Text to analyze: "$input"
            
            Respond with a JSON object containing exactly these fields:
            {
                "rating": <integer between 1 and 7>,
                "justification": "<brief explanation of why you chose this rating>"
            }
            
            Return ONLY the JSON object, no additional text.
        """.trimIndent()
    }

    /**
     * Parses the AI response and extracts the sentiment rating and justification.
     * Attempts to extract JSON from the response and validates the structure.
     *
     * @param response The response from the AI Assistant
     * @return A SentimentResult with parsed rating and justification
     * @throws Exception If the response cannot be parsed as valid sentiment data
     */
    private fun parseSentimentResponse(response: String): SentimentResult {
        return try {
            // Try to find JSON in the response (in case there's extra text)
            val jsonString = extractJsonFromResponse(response)
            val jsonObject = JSONObject(jsonString)

            // Validate and extract the required fields
            if (!jsonObject.has("rating") || !jsonObject.has("justification")) {
                throw Exception("Response missing required fields: 'rating' or 'justification'")
            }

            val rating = jsonObject.getInt("rating")
            val justification = jsonObject.getString("justification")

            // Validate rating is in valid range
            if (rating < 1 || rating > 7) {
                throw Exception("Rating $rating is out of valid range (1-7)")
            }

            SentimentResult(rating, justification)

        } catch (e: Exception) {
            // If parsing fails, throw a more descriptive error
            throw Exception("Failed to parse sentiment response: ${e.message}\nResponse: $response", e)
        }
    }

    /**
     * Extracts JSON object from the response text.
     * This is useful when the AI includes extra text around the JSON.
     *
     * @param response The response text that may contain JSON
     * @return The extracted JSON string
     * @throws Exception If no valid JSON object is found
     */
    private fun extractJsonFromResponse(response: String): String {
        // Find the first '{' and the last '}'
        val startIndex = response.indexOf('{')
        val endIndex = response.lastIndexOf('}')

        if (startIndex == -1 || endIndex == -1 || startIndex > endIndex) {
            throw Exception("No valid JSON object found in response")
        }

        return response.substring(startIndex, endIndex + 1)
    }
}

