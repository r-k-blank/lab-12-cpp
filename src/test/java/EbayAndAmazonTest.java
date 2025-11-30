import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class EbayAndAmazonTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    public void setup() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        // Dezactivează logging-ul verbose
        System.setProperty("webdriver.chrome.silentOutput", "true");
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------------------------------------------------------------
    //                     EBAY - TESTE (3)
    // ---------------------------------------------------------------

    // TEST 1 – Search for computer
    @Test
    void ebayTest_searchForComputer() {
        System.out.println("\n--- Test eBay: Search for computer ---");

        driver.get("https://www.ebay.com/");

        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("gh-ac")));
        searchBox.sendKeys("computer");
        searchBox.sendKeys(Keys.RETURN);

        // Verificăm că am ajuns pe pagina de rezultate
        WebElement resultsCount = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.className("srp-controls__count-heading")));

        System.out.println("Căutare completată: " + resultsCount.getText());
        assertTrue(resultsCount.getText().toLowerCase().contains("results") ||
                resultsCount.getText().toLowerCase().contains("result"));
    }

    // TEST 2 – Check if eBay header is displayed
    @Test
    void ebayTest_checkHeaderDisplayed() {
        System.out.println("\n--- Test eBay: Check header ---");

        driver.get("https://www.ebay.com/");

        WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("gh")));

        System.out.println("Header eBay găsit: " + header.isDisplayed());
        assertTrue(header.isDisplayed(), "Header-ul eBay trebuie să fie vizibil");
    }

    // TEST 3 – Verify search results page title
    @Test
    void ebayTest_verifySearchResultsTitle() {
        System.out.println("\n--- Test eBay: Verify results page ---");

        driver.get("https://www.ebay.com/");

        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("gh-ac")));
        searchBox.sendKeys("computer");
        searchBox.sendKeys(Keys.RETURN);

        // Așteptăm ca rezultatele să apară
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("srp-results")));

        String pageTitle = driver.getTitle();
        System.out.println("Titlu pagină: " + pageTitle);

        // Titlul poate fi "Computer for sale | eBay" (cu majusculă)
        assertTrue(pageTitle.toLowerCase().contains("computer"),
                "Titlul paginii trebuie să conțină 'computer'");
    }

    // ---------------------------------------------------------------
    //                     AMAZON - TESTE (3)
    // ---------------------------------------------------------------

    // TEST 1 – Search for computer
    @Test
    void amazonTest_searchForComputer() {
        System.out.println("\n--- Test Amazon: Search for computer ---");

        driver.get("https://www.amazon.com/");

        // Amazon poate avea diferite ID-uri pentru search box, folosim XPath mai generic
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("twotabsearchtextbox")));
        searchBox.sendKeys("computer");

        // Găsim și click pe butonul de search
        WebElement searchButton = driver.findElement(By.id("nav-search-submit-button"));
        searchButton.click();

        // Verificăm că am ajuns pe pagina de rezultate - așteptăm orice rezultat
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'results for')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[contains(text(),'result')]"))
        ));

        String pageTitle = driver.getTitle();
        System.out.println("Căutare completată. Titlu: " + pageTitle);
        assertTrue(pageTitle.toLowerCase().contains("computer"));
    }

    // TEST 2 – Check if Amazon header is displayed
    @Test
    void amazonTest_checkHeaderDisplayed() {
        System.out.println("\n--- Test Amazon: Check header ---");

        driver.get("https://www.amazon.com/");

        WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("navbar")));

        System.out.println("Header Amazon găsit: " + header.isDisplayed());
        assertTrue(header.isDisplayed(), "Header-ul Amazon trebuie să fie vizibil");
    }

    // TEST 3 – Verify Amazon logo is clickable
    @Test
    void amazonTest_verifyLogoClickable() {
        System.out.println("\n--- Test Amazon: Logo clickable ---");

        driver.get("https://www.amazon.com/");

        WebElement logo = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("nav-logo-sprites")));

        System.out.println("Logo Amazon este clickable: " + logo.isEnabled());
        assertTrue(logo.isEnabled(), "Logo-ul Amazon trebuie să fie clickable");

        // Click pe logo pentru a reveni la home
        logo.click();

        // Verificăm că suntem pe homepage
        String currentUrl = driver.getCurrentUrl();
        System.out.println("URL după click pe logo: " + currentUrl);
        assertTrue(currentUrl.contains("amazon.com"));
    }

    // ---------------------------------------------------------------
    @AfterEach
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}