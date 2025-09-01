plugins {
    kotlin("jvm") version "2.1.20"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.seleniumhq.selenium:selenium-java:4.35.0")
    implementation("org.seleniumhq.selenium:selenium-chrome-driver:4.35.0")
    implementation("org.jsoup:jsoup:1.21.2")

    implementation("org.apache.poi:poi:5.4.1")            // For .xls support
    implementation("org.apache.poi:poi-ooxml:5.4.1")      // For .xlsx support

}

tasks.test {
    useJUnitPlatform()
}
