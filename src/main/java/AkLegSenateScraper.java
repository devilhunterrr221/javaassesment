/**
 * AkLegSenateScraper.java
 *
 * Scrapes https://akleg.gov/senate.php for member info and writes results to senate_members.json
 *
 * Dependencies (Maven): selenium-java, webdrivermanager, gson
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

public class AkLegSenateScraper {

    public static class Member {
        public String Name;
        public String Title;
        public String Position;
        public String Party;
        public String Address;
        public String Phone;
        public String Email;
        public String URL;
    }

    public static void main(String[] args) throws Exception {
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        String base = "https://akleg.gov/senate.php";
        driver.get(base);
        Thread.sleep(1500);

        List<String> memberUrls = new ArrayList<>();
        driver.findElements(By.linkText("View More")).forEach(e -> {
            String href = e.getAttribute("href");
            if (href != null && !memberUrls.contains(href)) memberUrls.add(href);
        });

        List<Member> results = new ArrayList<>();
        for (String mUrl : memberUrls) {
            try {
                driver.navigate().to(mUrl);
                Thread.sleep(800);
                String pageText = driver.findElement(By.tagName("body")).getText();
                Member mem = new Member();
                mem.URL = mUrl;
                try { mem.Name = driver.findElement(By.tagName("h1")).getText(); } catch (Exception ignored) {}
                mem.Party = regex(pageText, "(?i)Party\s*[:]?\s*([A-Za-z\- ]+)");
                mem.Phone = regex(pageText, "(?i)Phone\s*[:]?\s*([0-9()\- \+extext]+)");
                mem.Email = regex(pageText, "(?i)([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,})");
                mem.Address = regex(pageText, "(?i)(Capitol Building[^\n]+|Address:?[^\n]+)");
                mem.Title = pageText.toLowerCase().contains("senator") ? "Senator" : "";
                mem.Position = regex(pageText, "(?i)District\s*[:]?\s*([A-Z0-9]+)");
                results.add(mem);
            } catch (Exception ex) {
                System.err.println("Error processing: " + mUrl);
            }
        }

        driver.quit();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Files.createDirectories(Paths.get("output"));
        try (FileWriter fw = new FileWriter("output/senate_members.json")) {
            fw.write(gson.toJson(results));
        }
        System.out.println("Scraping complete. Output in output/senate_members.json");
    }

    private static String regex(String text, String pattern) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(text);
        return m.find() ? m.group(1).trim() : null;
    }
}
