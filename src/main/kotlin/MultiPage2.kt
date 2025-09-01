package org.example

import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

// ✅ Data class for structured storage
data class Issue(
    val id: String,
    val title: String,
    val type: String,
    val priority: String,
    val lastModified: String,
    val link: String?
)

fun main() {
    val options = ChromeOptions()
     options.addArguments("--headless") // uncomment for headless mode
    val driver: WebDriver = ChromeDriver(options)
    val query = "https://issuetracker.google.com/issues?q=component:Framework%20status:open"

    val maxPagesToLoad = 2  // ✅ configurable

    try {
        driver.get(query)
        println("Started capturing the data........")

        val wait = WebDriverWait(driver, Duration.ofSeconds(30))
        val allIssues = mutableListOf<Issue>()

        // ✅ Extract total pages from pagination text "1 – 50 of 1000"
        val totalPages = run {
            val pagination = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.bv2-appbar-pagenums"))
            ).text
            extractTotalPages(pagination)
        }

        println("📊 Total available pages: $totalPages")
        println("⚡ Limiting to first $maxPagesToLoad pages\n")

        for (pageIndex in 1..maxPagesToLoad) {
            // ✅ Wait for updated pagination text
            val pagination = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.bv2-appbar-pagenums"))
            )
            println("📄 Collecting page $pageIndex of $totalPages → ${pagination.text}")

            // ✅ Extract issues for current page
            val pageIssues = extractIssues(driver)
            allIssues.addAll(pageIssues)

            // ✅ Re-fetch "Next" button each time
            val nextButtons = driver.findElements(By.cssSelector("button[aria-label='Go to next page']"))
            if (nextButtons.isEmpty() || !nextButtons[0].isEnabled) {
                println("🚫 No more pages available.")
                break
            }

            val oldText = pagination.text
            nextButtons[0].click()

            // ✅ Wait until text changes (new page loaded)
            wait.until { drv ->
                val newText = drv.findElement(By.cssSelector("span.bv2-appbar-pagenums")).text
                newText != oldText && newText.isNotBlank()
            }
        }

        // ✅ Final summary
        println("\n==== ✅ Collection Complete ====")
        if (totalPages == "many"){
            println(
                "Collected ${allIssues.size} issues from ${maxPagesToLoad} of Many pages\n"
            )
        }else {
            println(
                "Collected ${allIssues.size} issues from ${
                    minOf(
                        maxPagesToLoad,
                        totalPages.toInt()
                    )
                } of $totalPages pages\n"
            )
        }

        // Print issues
        allIssues.forEach {
            println("ID: ${it.id} | Title: ${it.title} | Type: ${it.type} | Priority: ${it.priority} | Last Modified: ${it.lastModified}")
        }

        //writing to excel sheet

        saveIssuesToExcel(issues = allIssues, query = query )

        println("Successfully saved issue into excel sheet......")

    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        driver.quit()
    }
}

// ✅ Extract issues from current page using Selenium
fun extractIssues(driver: WebDriver): List<Issue> {
    val rows: List<WebElement> = driver.findElements(By.cssSelector("tbody tr"))
    return rows.map { row ->
        val issueId = row.getAttribute("data-row-id") ?: "N/A"
        val priority = row.findElements(By.cssSelector("td.priority-cell div")).firstOrNull()?.text ?: "N/A"
        val type = row.findElements(By.cssSelector("td[data-stable-cell=type]")).firstOrNull()?.text?.trim() ?: "N/A"
        val titleElement = row.findElements(By.cssSelector("a.row-issue-title")).firstOrNull()

        val title = titleElement?.getAttribute("title") ?: "N/A"
        val link = titleElement?.getAttribute("href")
        val lastModified = row.findElements(By.cssSelector("td.datetime-cell time")).firstOrNull()?.text ?: "N/A"

        Issue(id =issueId, title=title, type = type, priority=priority, lastModified =  lastModified, link = link)
    }
}

// ✅ Helper to estimate total pages from pagination text like "1 – 50 of 1000" or "1 – 50 of many"
fun extractTotalPages(paginationText: String): String {
    val lowerText = paginationText.lowercase().trim()

    if (lowerText.endsWith("of many")) {
        return "many" // keep "many" as is
    }

    val regex = """of\s+(\d+)""".toRegex()
    val totalItems = regex.find(paginationText)?.groupValues?.get(1)?.toIntOrNull()
        ?: return "1"

    val pageSize = paginationText.split("–", "-")
        .getOrNull(1)
        ?.trim()
        ?.split(" ")
        ?.firstOrNull()
        ?.toIntOrNull() ?: 50

    val totalPages = (totalItems + pageSize - 1) / pageSize
    return totalPages.toString()
}



