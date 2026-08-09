import org.json.JSONArray;
public class Main {
    public static void main(String[] args) throws Exception {
        ScienceNewsClient newsClient = new ScienceNewsClient();
        NewsCuratorAgent curator = new NewsCuratorAgent();

        JSONArray articles = newsClient.fetchArticles();
        String curatedNews = curator.curate(articles);

        System.out.println(curatedNews);
    }
}