import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

public class NewsCuratorAgent {
    public String curate(JSONArray articles) throws Exception {

        // build a prompt string from the articles
        // build the JSON request body (model, max_tokens, messages)
        // send it as a POST request with the right headers
        // parse the response and pull out Claude's text
        StringBuilder articleText = new StringBuilder();
        for(int i = 0; i < articles.length(); i++) {
            JSONObject article = articles.getJSONObject(i);
            String title = article.getString("title");
            String url = article.getString("url");

            articleText.append("Title: ").append(title).append("\n");
            articleText.append("URL: ").append(url).append("\n\n");
        }
        // convert back to a normal String when done
        String finalText = articleText.toString();
        String instruction = "Here are " + articles.length() + " science news articles. Pick the 3-5 most interesting and \n" +
                "significant ones for a general audience (not a science expert). \n" +
                "Prioritize genuine discoveries, breakthroughs, or major findings over \n" +
                "minor updates or opinion pieces. For each one, write a single \n" +
                "engaging sentence summarizing it, and include the article's URL.\n" +
                "\n" +
                "Articles:\n" + finalText +
                "Respond in this format:\n" +
                "- [Summary sentence] (Link: [url])";


        JSONObject requestBody = new JSONObject();
        requestBody.put("model", "claude-sonnet-5");
        requestBody.put("max_tokens", 1000);

        JSONArray messages = new JSONArray();
        JSONObject messageRequest = new JSONObject();

        messageRequest.put("role", "user");
        messageRequest.put("content", instruction);
        messages.put(messageRequest);
        requestBody.put("messages", messages);


        HttpClient client = HttpClient.newHttpClient();

        String jsonBody = requestBody.toString();

        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        // 3. Build the POST request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        //System.out.println("CLAUDE RAW RESPONSE: " + response.body());
        JSONObject json = new JSONObject(response.body());
        JSONArray contents = json.getJSONArray("content");


        for (int i = 0; i < contents.length(); i++) {
            JSONObject item = contents.getJSONObject(i);
            if (item.getString("type").equals("text")) {
                return item.getString("text");
            }
        }
        return "No text response found.";
    }
}