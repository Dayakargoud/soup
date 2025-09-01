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
    options.addArguments("--headless") // remove if you want to see browser
    val driver: WebDriver = ChromeDriver(options)

    try {
        val url = "https://issuetracker.google.com/issues?q=componentid:409906%20status:open%20WorkManager%202.10.0%0A"
        driver.get(url)

        // Just wait 10 seconds to let everything load
        Thread.sleep(10000)

        // Get full HTML after load
        val pageSource = driver.pageSource

        // Save HTML to file
        val outputFile = File("issue_tracker_result.html")
        outputFile.writeText(pageSource.orEmpty())

        println("✅ Page saved to ${outputFile.absolutePath}")

        printIssues()
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        driver.quit()
    }
}



fun printIssues() {
    // Load your saved HTML file
    val file = File("issue_tracker_result.html")  // replace with your file path
    val doc: Document = Jsoup.parse(file, "UTF-8")

    // Select all rows inside tbody
    val rows = doc.select("tbody tr")

    for (row in rows) {
        // Extract Issue ID
        val issueId = row.attr("data-row-id")

        // Extract Priority (P1, P2, P3 etc.)
        val priority = row.selectFirst("td.priority-cell div")?.text() ?: "N/A"

        // Extract Type (like Bug, Feature etc.)
        val type = row.selectFirst("td[data-stable-cell=type]")?.text()?.trim() ?: "N/A"

        // Extract Title text
        val title = row.selectFirst("a.row-issue-title")?.attr("title") ?: "N/A"

        val lastModified =   row.selectFirst("td.datetime-cell time")?.text()


        println("ID: $issueId | Title: $title | Type: $type | Priority: $priority | Last Modified: $lastModified")
    }
}

//data class Issue(
//    val priority: String,
//    val type: String,
//    val title: String,
//    val link: String,
//    val status: String,
//    val id: String,
//    val lastModified: String
//)