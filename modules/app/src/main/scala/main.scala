package org.polyvariant.macropad4s

import cats.effect.{IO, ExitCode}
import org.polyvariant.macropad4s.InputEventCodes.*
import os._
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import org.polyvariant.macropad4s.Logger
import org.polyvariant.macropad4s.ArgParser
import org.polyvariant.macropad4s.HomeAssistantClient
import fs2.Stream

object App extends MacropadApp {

  private val lightEntity = "light.led_regal_m_swiatlo"
  private val homeAssistantClient = HomeAssistantClient(logger)

  def handleEvent(state: KeyboardState, ev: InputEvent): IO[Unit] = {
    ev.code match {
      case KEY_1 if ev.isKeyRelease => volumeDown(ev)
      case KEY_2 =>
        logger.info(s"Got $ev - KEY 2 - IGNORING")
      case KEY_3 if ev.isKeyRelease => volumeUp(ev)
      case KEY_A if ev.isKeyRelease => toggleLight(ev)
      case KEY_B if ev.isKeyRelease => setLightWhite(ev)
      case KEY_C if ev.isKeyRelease => setLightBlue(ev)
      case _ => IO.unit
    }
  }

  private def setLightWhite(ev: InputEvent): IO[Unit] =
    logger.info(s"Got $ev - KEY B - Setting light color") *>
      homeAssistantClient.setLightColor(
        lightEntity,
        "#ffffee",
        0.8
      )

  private def setLightBlue(ev: InputEvent): IO[Unit] =
    logger.info(s"Got $ev - KEY C - Setting light color") *>
      homeAssistantClient.setLightColor(
        lightEntity,
        "#7facff",
        1.0
      )

  private def toggleLight(ev: InputEvent): IO[Unit] =
    logger.info(s"Got $ev - KEY A - Toggling light") *>
      homeAssistantClient.toggleLight(lightEntity)

  private def volumeUp(ev: InputEvent): IO[Unit] =
    logger.info(s"Got $ev turning vol up") *>
      runCommand(os.Shellable(List("amixer", "sset", "Master", "5%+")))

  private def volumeDown(ev: InputEvent): IO[Unit] =
    logger.info(s"Got $ev turning vol down") *>
      runCommand(os.Shellable(List("amixer", "sset", "Master", "5%-")))

  private def runCommand(cmd: os.Shellable): IO[Unit] =
    IO.delay(os.call(cmd)).void
}