ThisBuild / scalaVersion := "3.3.6"
ThisBuild / javacOptions ++= Seq("-encoding", "UTF-8")
ThisBuild / scalacOptions ++= Seq("-encoding", "UTF-8")

lazy val root = (project in file("."))
  .settings(
    name := "compilador",
    Compile / mainClass := Some("Main"),
    fork := true
  )
