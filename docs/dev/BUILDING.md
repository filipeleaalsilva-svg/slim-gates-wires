# Building

Install JDK 25 and set JAVA_HOME to its installation directory. Run `./gradlew build` (Windows PowerShell uses `.\gradlew.bat build`).

Gradle uses the Java 25 toolchain. Alternatively set `org.gradle.java.home` in your user-level `~/.gradle/gradle.properties` to select the daemon JVM. Keep machine-specific paths out of the project properties.

The distribution JAR is `build/libs/redlogicslim-1.0.0-beta.1.jar`. The dev JAR is for development only.
