ThisBuild / scalaVersion := "3.3.6"
ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalacOptions ++= Seq("-encoding", "UTF-8", "-release", "21", "-Wunused:all")
ThisBuild / javacOptions ++= Seq("-encoding", "UTF-8", "--release", "21")
Test / parallelExecution := false

lazy val root = (project in file("."))
  .settings(
    name := "compilador-minijava",
    Compile / mainClass := Some("compiler.Main"),
    assembly / mainClass := Some("compiler.Main"),
    assembly / assemblyJarName := "Compilador.jar",
    libraryDependencies ++= Seq(
    "junit" % "junit" % "4.13.2" % Test,
    "com.github.sbt" % "junit-interface" % "0.13.3" % Test,
    "org.hamcrest" % "hamcrest-core" % "1.3" % Test
  )
  )