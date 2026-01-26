package org.polyvariant.macropad4s

import cats.effect.IO
import scribe.{info, warn, debug, error}
trait Logger {
  def info(message: String): IO[Unit]
  def warn(message: String): IO[Unit]
  def debug(message: String): IO[Unit]
  def error(message: String): IO[Unit]
}

object ScribeLogger extends Logger {
  inline def info(message: String): IO[Unit] = IO.delay(scribe.info(message))
  inline def warn(message: String): IO[Unit] = IO.delay(scribe.warn(message))
  inline def debug(message: String): IO[Unit] = IO.delay(scribe.debug(message))
  inline def error(message: String): IO[Unit] = IO.delay(scribe.error(message))
}
