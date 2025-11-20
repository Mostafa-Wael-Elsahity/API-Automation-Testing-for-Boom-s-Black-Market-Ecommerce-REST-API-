package org.example.data_providers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class AILoginDataProvider {

    @DataProvider(name = "aiLoginData")
    public static Object[][] getAILoginData() throws IOException {
        // 1. Get your API key from an environment variable for security
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("OPENAI_API_KEY environment variable not set.");
        }

        OpenAiService service = new OpenAiService(apiKey, Duration.ofSeconds(30));
        ObjectMapper mapper = new ObjectMapper();

        // 2. Create a prompt for the AI model
        String prompt = "Generate a JSON array of 3 unique objects for testing a login form. " +
                        "Each object must have two fields: 'username' and 'password'. " +
                        "Include a mix of valid-looking data, and edge cases like long strings or special characters. " +
                        "Only output the raw JSON array, with no other text or explanations.";

        // 3. Send the request to OpenAI
        ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                .model("gpt-3.5-turbo") // Or another model like gpt-4
                .messages(List.of(new ChatMessage("user", prompt)))
                .n(1)
                .build();

        String jsonResponse = service.createChatCompletion(completionRequest).getChoices().get(0).getMessage().getContent();

        // 4. Parse the JSON response and format it for TestNG
        List<Map<String, String>> data = mapper.readValue(jsonResponse, new TypeReference<>() {});

        Object[][] testData = new Object[data.size()][2];
        for (int i = 0; i < data.size(); i++) {
            testData[i][0] = data.get(i).get("username");
            testData[i][1] = data.get(i).get("password");
        }

        return testData;
    }
}
