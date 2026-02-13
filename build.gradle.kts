plugins {
    id("java")
    id("application")
}

group = "com.codehun7er"
version = "1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.18.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")
    implementation("org.knowm.xchart:xchart:3.8.8")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.3")
}

application {
    mainClass.set("com.codehun7er.cli.ControllerMain")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

tasks.register<JavaExec>("runNode") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.codehun7er.node.NodeMain")
    standardInput = System.`in`
}

tasks.register<JavaExec>("runController") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.codehun7er.cli.ControllerMain")
    standardInput = System.`in`
}
