package com.sksharma.automation.applications.decathlon.pages;

import com.sksharma.automation.applications.decathlon.elements.DecathlonSearchElements;
import com.sksharma.automation.config.ConfigReader;
import com.sksharma.automation.pages.BasePage;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class DecathlonSearchPage extends BasePage {
    private final WebDriverWait wait;

    public DecathlonSearchPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getIntProperty("wait.timeout.seconds")));
    }

    public void search(String query) {
        WebElement input = wait.until(driver -> {
            WebElement candidate = driver.findElement(DecathlonSearchElements.SEARCH_INPUT);
            if (!candidate.isDisplayed() || !candidate.isEnabled()) return null;
            boolean unobstructed = Boolean.TRUE.equals(
                    ((JavascriptExecutor) driver).executeScript("""
                            const target = arguments[0];
                            const rect = target.getBoundingClientRect();
                            const top = document.elementFromPoint(
                              rect.left + rect.width / 2,
                              rect.top + rect.height / 2);
                            return top === target || target.contains(top);
                            """, candidate));
            return unobstructed ? candidate : null;
        });
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(query);
        wait.until(d -> {
            WebElement currentInput = d.findElement(DecathlonSearchElements.SEARCH_INPUT);
            return query.equals(currentInput.getAttribute("value"));
        });
        wait.until(ExpectedConditions.elementToBeClickable(
                DecathlonSearchElements.SEARCH_INPUT)).sendKeys(Keys.ENTER);
        wait.until(d -> d.getCurrentUrl().contains("/search")
                && (!productResults().isEmpty()
                || d.findElement(org.openqa.selenium.By.tagName("body")).getText()
                .contains("Sorry, No Results Found")));
    }

    /** Reads fresh listing data in one script so SPA rerenders cannot stale element handles. */
    public List<ProductResult> productResults() {
        Object result = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("""
                return [...document.querySelectorAll("a[href*='/p/']")]
                  .filter(a=>a.offsetWidth||a.offsetHeight||a.getClientRects().length)
                  .map(a=>({href:a.href,text:(a.innerText||'').trim(),
                    imageAlt:(a.querySelector('img')?.alt||'').trim()}))
                  .filter(x=>x.text && x.href.includes('/p/'));
                """);
        if (!(result instanceof List<?> rows)) return List.of();
        return rows.stream().filter(Map.class::isInstance).map(Map.class::cast)
                .map(row -> new ProductResult(String.valueOf(row.get("href")),
                        String.valueOf(row.get("text")), String.valueOf(row.get("imageAlt"))))
                .toList();
    }

    public void openBrandFilter() {
        openFilter("Brand");
    }

    public void openFilter(String filterName) {
        WebElement button = wait.until(d -> d.findElements(DecathlonSearchElements.FILTER_BUTTONS).stream()
                .filter(b -> b.isDisplayed() && b.isEnabled()
                        && b.getText().trim().equalsIgnoreCase(filterName))
                .findFirst().orElse(null));
        button.click();
    }

    public String selectBrand(String brand) {
        return selectFacet(brand);
    }

    public String selectFacet(String option) {
        String pattern = "(?is).*\\b" + Pattern.quote(option.trim()) + "\\b.*";
        WebElement choice = wait.until(d -> d.findElements(DecathlonSearchElements.BRAND_CHOICES).stream()
                .filter(WebElement::isDisplayed).filter(WebElement::isEnabled)
                .filter(input -> brandLabel(input).matches(pattern))
                .findFirst().orElse(null));
        String label = brandLabel(choice);
        choice.click();
        return label;
    }

    public void clearFilters() {
        WebElement clearButton = wait.until(d -> d.findElements(DecathlonSearchElements.CLEAR_ALL_BUTTON).stream()
                .filter(b -> b.isDisplayed() && b.isEnabled()
                        && b.getText().trim().equalsIgnoreCase("Clear all"))
                .findFirst().orElse(null));
        clearButton.click();
        wait.until(d -> !productResults().isEmpty());
    }

    public void sortByPrice(boolean ascending) {
        String option = ascending ? "Price (low → high)" : "Price (high → low)";
        String firstBefore = productResults().stream().findFirst().map(ProductResult::href).orElse("");
        WebElement sortButton = wait.until(d -> d.findElements(DecathlonSearchElements.SORT_DROPDOWN_BUTTON).stream()
                .filter(b -> b.isDisplayed() && b.isEnabled()
                        && b.getText().trim().matches("Most relevant|Price \\(.*\\)"))
                .findFirst().orElse(null));
        sortButton.click();
        WebElement sortOption = wait.until(d -> d.findElements(DecathlonSearchElements.SORT_OPTIONS).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> element.getText().replaceAll("\\s+", " ").trim().equals(option))
                .findFirst().orElse(null));
        sortOption.click();
        wait.until(d -> !productResults().isEmpty()
                && (!firstBefore.equals(productResults().get(0).href())
                || driver.findElements(DecathlonSearchElements.SORT_DROPDOWN_BUTTON).stream()
                .anyMatch(button -> button.isDisplayed() && button.getText().trim().equals(option))));
    }

    private String brandLabel(WebElement input) {
        Object value = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "const e=arguments[0], l=(e.labels&&e.labels[0])||e.closest('label'); "
                        + "return (l?.innerText||e.parentElement?.innerText||e.value||'').trim();", input);
        return String.valueOf(value);
    }

    public void waitForProductListingChange(String previousFirstHref) {
        wait.until(d -> productResults().isEmpty()
                || !previousFirstHref.equals(productResults().get(0).href()));
        wait.until(d -> !productResults().isEmpty());
    }

    public void waitForProducts(Predicate<ProductResult> condition) {
        wait.until(d -> !productResults().isEmpty()
                && productResults().stream().allMatch(condition));
    }

    public DecathlonProductPage openProduct(String href) {
        WebElement link = wait.until(d -> d.findElements(DecathlonSearchElements.PRODUCT_LINKS)
                .stream().filter(WebElement::isDisplayed)
                .filter(element -> href.equals(element.getAttribute("href")))
                .findFirst().orElse(null));
        link.click();
        wait.until(d -> d.getCurrentUrl().contains("/p/"));
        return new DecathlonProductPage(driver);
    }

    public boolean hasNoResultsMessage() {
        return driver.findElement(org.openqa.selenium.By.tagName("body")).getText()
                .contains("Sorry, No Results Found");
    }

    public boolean areVisibleCheckboxesUnselected() {
        return driver.findElements(DecathlonSearchElements.BRAND_CHOICES)
                .stream().filter(WebElement::isDisplayed).noneMatch(WebElement::isSelected);
    }

    public void navigateBackToListing() {
        methods.navigateBack();
        wait.until(d -> d.getCurrentUrl().contains("/search"));
        wait.until(d -> !productResults().isEmpty());
    }

    public void refreshListing() {
        methods.refresh();
        wait.until(d -> !productResults().isEmpty());
    }

    public DecathlonProductPage navigateForwardToProduct() {
        driver.navigate().forward();
        wait.until(d -> d.getCurrentUrl().contains("/p/"));
        return new DecathlonProductPage(driver);
    }

    public boolean containsText(String text) {
        return driver.findElement(org.openqa.selenium.By.tagName("body")).getText()
                .contains(text);
    }

    public record ProductResult(String href, String text, String imageAlt) { }
}
