// Detect the running OS so we pull the right native JavaFX classifier.
// NOTE: this match uses braces deliberately — sbt parses build.sbt with
// its own bundled (older) Scala, which can't read Scala 3's
// indentation-based syntax at the top level, even though the rest of
// the project targets Scala 3.3.
//
// Also checks CPU architecture, not just OS: Mac JavaFX artifacts come
// in two separate native builds — "mac" (Intel/x86_64) and
// "mac-aarch64" (Apple Silicon/M-series). Checking OS alone silently
// grabs the Intel build even on an M-series Mac, which fails at
// runtime with an "incompatible architecture" native library error
// (confirmed by hitting exactly this on a real M-series MacBook).
lazy val osName = {
  val osNameProp = System.getProperty("os.name")
  val osArch = System.getProperty("os.arch")
  osNameProp match {
    case n if n.startsWith("Linux") =>
      if (osArch == "aarch64") "linux-aarch64" else "linux"
    case n if n.startsWith("Mac") =>
      if (osArch == "aarch64") "mac-aarch64" else "mac"
    case n if n.startsWith("Windows") => "win"
    case other => throw new Exception(s"Unsupported OS for JavaFX natives: $other")
  }
}

lazy val javaFXModules = Seq("base", "controls", "fxml", "graphics", "media", "swing", "web")

ThisBuild / scalaVersion := "3.3.3"
ThisBuild / version      := "0.1.0"

lazy val root = (project in file("."))
  .settings(
    name := "MicroLoanTracker",
    fork := true,
    scalacOptions ++= Seq("-Wunused:all", "-deprecation", "-feature"),
    // Purely cosmetic: silences JavaFX's harmless "unnamed module" startup
    // warning in the console. Doesn't affect compile warnings or behaviour.
    javaOptions += "-Djavafx.verbose=false",
    libraryDependencies += "org.scalafx" %% "scalafx" % "21.0.0-R32",
    libraryDependencies ++= javaFXModules.map(m =>
      "org.openjfx" % s"javafx-$m" % "21" classifier osName
    ),
    libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test
  )
