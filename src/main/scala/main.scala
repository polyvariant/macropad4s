//> using platform native
//> using nativeVersion 0.5.8
//> using scala 3.3.7
//> using dep co.fs2::fs2-io::3.13.0-M7
//> using dep com.lihaoyi::os-lib::0.11.6
//> using dep com.softwaremill.sttp.client4::core_native0.5:4.0.15
//> using dep com.outr::scribe::3.17.0

package org.polyvariant.macropad4s

import cats.effect.{IO, ExitCode}
import InputEventCodes.*
import os._
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import org.polyvariant.macropad4s.Logger
import org.polyvariant.macropad4s.ArgParser
import fs2.Stream

object App extends MacropadApp {

  private val lightEntity = "light.led_regal_m_swiatlo"

  def handleEvent(
    homeAssistantClient: HomeAssistantClient,
    logger: Logger
  )(state: KeyboardState, ev: InputEvent): IO[Unit] = {
    println(state.unreleased)
    ev.code match {
      case KEY_1 if ev.isKeyRelease =>
        logger.info(s"Got $ev turning vol down") *> volumeDown
      case KEY_2 =>
        logger.info(s"Got $ev - KEY 2 - IGNORING")
      case KEY_3 if ev.isKeyRelease =>
        logger.info(s"Got $ev turning vol up") *> volumeUp
      case KEY_A if ev.isKeyRelease =>
        logger.info(s"Got $ev - KEY A - Toggling light") *>
          homeAssistantClient.toggleLight(lightEntity)
      case KEY_B if ev.isKeyRelease =>
        logger.info(s"Got $ev - KEY B - Setting light color") *>
          homeAssistantClient.setLightColor(
            lightEntity,
            "#ffffee",
            0.8
          )
      case KEY_C if ev.isKeyRelease =>
        logger.info(s"Got $ev - KEY C - Setting light color") *>
          homeAssistantClient.setLightColor(
            lightEntity,
            "#7facff",
            1.0
          )
      case _ => IO.unit
    }
  }

  private def volumeUp: IO[Unit] =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%+")))

  private def volumeDown: IO[Unit] =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%-")))

  private def runCommand(cmd: os.Shellable): IO[Unit] =
    IO.delay(os.call(cmd)).void
}