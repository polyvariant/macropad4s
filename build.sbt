// Root project configuration
ThisBuild / scalaVersion := "3.3.7"
ThisBuild / organization := "org.polyvariant"
ThisBuild / version := "0.1.0"

// Multi-project build definition
lazy val root = project
  .in(file("."))
  .aggregate(core, framework, app)
  .settings(
    name := "macropad4s",
    description := "A Scala Native application for Macropad devices"
  )

// Core project with fs2-io, os-lib, scribe dependencies
lazy val core = project
  .in(file("modules/core"))
  .enablePlugins(ScalaNativePlugin)
  .settings(
    name := "core",
    libraryDependencies ++= Seq(
      "co.fs2" %%% "fs2-io" % "3.13.0-M7",
      "com.lihaoyi" %%% "os-lib" % "0.11.6",
      "com.outr" %%% "scribe" % "3.17.0"
    )
  )

// Framework project that depends on core with fs2-io and sttp client dependencies
lazy val framework = project
  .in(file("modules/framework"))
  .enablePlugins(ScalaNativePlugin)
  .dependsOn(core)
  .settings(
    name := "framework",
    libraryDependencies ++= Seq(
      "co.fs2" %%% "fs2-io" % "3.13.0-M7",
      "com.softwaremill.sttp.client4" %% "core_native0.5" % "4.0.15"
    )
  )

// App project that depends on both core and framework
lazy val app = project
  .in(file("modules/app"))
  .dependsOn(core, framework)
  .enablePlugins(ScalaNativePlugin)
  .settings(
    name := "app",
    scalaVersion := "3.8.1"
  )

