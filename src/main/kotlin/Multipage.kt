package org.example

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.io.File
import java.time.Duration

fun main() {
    val options = ChromeOptions()
    // options.addArguments("--headless") // uncomment for headless mode
    val driver: WebDriver = ChromeDriver(options)

    val maxPagesToLoad = 3  // ✅ configurable

    try {
        driver.get("https://issuetracker.google.com/issues?q=component:Framework%20status:open")

        val wait = WebDriverWait(driver, Duration.ofSeconds(30))

        for (pageIndex in 1..maxPagesToLoad) {
            // ✅ Always re-fetch pagination info
            val pagination = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.bv2-appbar-pagenums"))
            )
            println("Page $pageIndex: ${pagination.text}")
            printIssues(driver.pageSource.orEmpty())

            // ✅ Re-fetch next button every time
            val nextButtons = driver.findElements(By.cssSelector("button[aria-label='Go to next page']"))
            if (nextButtons.isEmpty() || !nextButtons[0].isEnabled) {
                println("No more pages available.")
                break
            }

            val oldText = pagination.text
            nextButtons[0].click()

            // ✅ Wait until text changes (re-fetch fresh each time)
            wait.until { drv ->
                val newText = drv.findElement(By.cssSelector("span.bv2-appbar-pagenums")).text
                newText != oldText && newText.isNotBlank()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        driver.quit()
    }
}




fun printIssues(currentPageHtml: String) {
    val doc: Document = Jsoup.parse(currentPageHtml, "UTF-8")

    val rows = doc.select("tbody tr")
    for (row in rows) {
        val issueId = row.attr("data-row-id")
        val priority = row.selectFirst("td.priority-cell div")?.text() ?: "N/A"
        val type = row.selectFirst("td[data-stable-cell=type]")?.text()?.trim() ?: "N/A"
        val title = row.selectFirst("a.row-issue-title")?.attr("title") ?: "N/A"
        val lastModified = row.selectFirst("td.datetime-cell time")?.text() ?: "N/A"

        println("ID: $issueId | Title: $title | Type: $type | Priority: $priority | Last Modified: $lastModified")
    }
}
