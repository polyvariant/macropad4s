package org.polyvariant.macropad4s

import cats.effect.IO
import scribe.{info, warn, debug, error}
trait Logger {
  def info(message: String): IO[Unit]
  def warn(message: String): IO[Unit]
  def debug(message: String): IO[Unit]
  def error(message: String): IO[Unit]
}

object Logger {
  def make(): Logger = new ScribeLoggerImpl()
}

class ScribeLoggerImpl extends Logger {
  def info(message: String): IO[Unit] = IO.delay(info(message))
  def warn(message: String): IO[Unit] = IO.delay(warn(message))
  def debug(message: String): IO[Unit] = IO.delay(debug(message))
  def error(message: String): IO[Unit] = IO.delay(error(message))
}
