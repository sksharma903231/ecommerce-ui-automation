package com.sksharma.automation.applications.decathlon.elements;

import org.openqa.selenium.By;

/** Locators verified against the Decathlon India search DOM. */
public final class DecathlonSearchElements {
    private DecathlonSearchElements() { }

    public static final By SEARCH_INPUT = By.cssSelector("input[type='search']");
    public static final By PRODUCT_LINKS = By.cssSelector("a[href*='/p/']");
    public static final By FILTER_BUTTONS = By.cssSelector(
            "[data-test-id*='filter-sidebar'] button, [data-test-id*='sort-bar'] button, [data-test-id*='top-filters'] button, aside button");
    public static final By CLEAR_ALL_BUTTON = By.cssSelector(
            "[data-test-id='filter-sidebar-desktop:clear-all-filters-button'], [data-test-id*='clear-all']");
    public static final By BRAND_CHOICES = By.cssSelector(
            "[data-test-id*='filter-sidebar'] input[type='checkbox'], [data-test-id*='filter-sidebar'] input[type='radio'], aside input[type='checkbox'], aside input[type='radio']");
    public static final By SORT_DROPDOWN_BUTTON = By.cssSelector(
            "[data-test-id='sort-bar-desktop:dropdown-button'], [data-test-id*='sort-bar'] button");
    public static final By SORT_OPTIONS = By.cssSelector(
            "[data-test-id*='sort'] [role='option'], [data-test-id*='sort'] [role='menuitem'], [data-test-id*='sort'] button");
    public static final By MEN_CATEGORY_NAV = By.cssSelector("[data-test-id='navigation-category-Men']");
    public static final By MEN_FOOTWEAR_GROUP =
            By.cssSelector("[data-test-id='navigation-category-group-Men_Footwear']");
    public static final By MEN_RUNNING_SHOES_LINK =
            By.xpath("//*[@data-test-id='navigation-category-group-Men_Footwear']"
                    + "//a[normalize-space(.)='Running Shoes']");
    public static final By PRODUCT_HEADING = By.cssSelector("h1");
    public static final By PRODUCT_CONTAINER = By.cssSelector("article.pdp-container");
}
