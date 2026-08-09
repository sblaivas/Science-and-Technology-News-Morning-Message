import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;

public class ScienceNewsClient {
    public JSONArray fetchArticles() throws Exception {
        String apiKey = System.getenv("NEWS_API_KEY");
        String url = "https://newsapi.org/v2/everything?q=science&language=en&sortBy=publishedAt&apiKey=" + apiKey;
        //Create a client
        HttpClient client = HttpClient.newHttpClient();
        //Build the request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        // 3. Send the request and get the response
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JSONObject json = new JSONObject(response.body());
        return json.getJSONArray("articles");
    }
}
