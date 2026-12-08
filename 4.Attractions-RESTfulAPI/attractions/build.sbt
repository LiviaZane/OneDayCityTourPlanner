name := """attractions"""
maintainer:= "livia.zane@zane.com"
organization := "livia.zane"

version := "1.0"

lazy val root = (project in file(".")).enablePlugins(PlayScala)

scalaVersion := "2.13.13"

libraryDependencies += guice
libraryDependencies += "org.scalatestplus.play" %% "scalatestplus-play" % "7.0.0" % Test


// Establish mysql database connection
libraryDependencies ++= Seq(
  jdbc
)
libraryDependencies ++= Seq(
  "mysql" % "mysql-connector-java" % "8.0.33"
)
libraryDependencies += "com.typesafe.play" %% "play-slick" % "5.2.0"
//libraryDependencies += "com.typesafe.play" %% "play-slick-evolutions" % "5.2.0"

// Adds additional packages into Twirl
//TwirlKeys.templateImports += "livia.zane.controllers._"

// Adds additional packages into conf/routes
// play.sbt.routes.RoutesKeys.routesImport += "livia.zane.binders._"
