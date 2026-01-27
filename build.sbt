scalaVersion := "3.3.7"

enablePlugins(ScalaNativePlugin)

libraryDependencies ++= Seq(
  "co.fs2" %% "fs2-io" % "3.13.0-M7" ,
  "com.lihaoyi" %% "os-lib" % "0.11.6" ,
  "com.softwaremill.sttp.client4" %% "core_native0.5" % "4.0.15" ,
  "com.outr" %% "scribe" % "3.17.0" 
)