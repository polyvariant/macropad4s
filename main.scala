//> using platform native
//> using nativeVersion 0.5.8
//> using scala 3.3.7
//> using dep co.fs2::fs2-io::3.13.0-M7
//> using dep com.lihaoyi::os-lib::0.11.6
//> using dep com.softwaremill.sttp.client4::core_native0.5:4.0.15
//> using dep com.outr::scribe::3.17.0

package org.polyvariant.macropad4s

import cats.effect.{IO, IOApp, ExitCode}
import InputEventCodes.*
import os._
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import org.polyvariant.macropad4s.Logger
import fs2.Stream

object App extends IOApp {

  def run(args: List[String]): IO[ExitCode] = {
    // Delegate argument parsing to ArgParser
    import org.polyvariant.macropad4s.ArgParser

    // Create scribe-based logger instance
    val logger = ScribeLogger

    ArgParser.parse(args).flatMap {
      case Left(usageMsg) =>
        logger.info(usageMsg) *> IO.pure(ExitCode.Success)
      case Right(devicePath) =>
        for {
          _ <- logger
            .info(s"Running keyboard grabber! Args: $args Device: $devicePath")
          homeAssistantClient = new HomeAssistantClient(logger)
          _ <- Macropad.make(devicePath).grabKeyboardEventsStream.use {
            stream =>
              processWithState(stream)
                .evalTap { case (state, event) =>
                  logger.debug(s"Found event: $event with state: $state")
                }
                .evalMap { case (state, event) =>
                  handleEventWithState(homeAssistantClient, logger)(state, event)
                }
                .compile
                .drain
          }
        } yield ExitCode.Success
    }
  }

  // Function that processes events with keyboard state using fs2 scan
  def processWithState(stream: fs2.Stream[IO, InputEvent]): fs2.Stream[IO, (KeyboardState, InputEvent)] = {
    stream.scan(KeyboardState(Set.empty[Int])) {
      (state, event) =>
        if (event.isKeyPress) {
          // Add key to unreleased set
          KeyboardState(state.unreleased + event.code)
        } else if (event.isKeyRelease) {
          // Remove key from unreleased set and return current state with event
          val newState = KeyboardState(state.unreleased - event.code)
          newState
        } else {
          state
        }
    }.zip(stream)
  }

  private def handleEventWithState(
      homeAssistantClient: HomeAssistantClient,
      logger: Logger
  )(state: KeyboardState, ev: InputEvent): IO[Unit] = {
    if (ev.isKeyPress && ev.code == KEY_1) {
      logger.info(s"Got $ev turning vol down") *>
        volumeDown
    } else if (ev.isKeyPress && ev.code == KEY_2) {
      logger.info("Got $ev - KEY 2 - IGNORING")
    } else if (ev.isKeyPress && ev.code == KEY_3) {
      logger.info(s"Got $ev turning vol up") *>
        volumeUp
    } else if (ev.isKeyPress && ev.code == KEY_A) {
      logger.info("Got $ev - KEY A - Toggling light") *>
        homeAssistantClient.toggleLight("light.led_regal_m_swiatlo")
    } else if (ev.isKeyPress && ev.code == KEY_B) {
      logger.info("Got $ev - KEY B - Setting light color") *>
        homeAssistantClient.setLightColor(
          "light.led_regal_m_swiatlo",
          "#ffbe87",
          0.8
        )
    } else if (ev.isKeyPress && ev.code == KEY_C) {
      logger.info("Got $ev - KEY C - Setting light color") *>
        homeAssistantClient.setLightColor(
          "light.led_regal_m_swiatlo",
          "#7facff",
          1.0
        )
    } else IO.unit
  }

  private def handleEvent(
      homeAssistantClient: HomeAssistantClient,
      logger: Logger
  )(ev: InputEvent): IO[Unit] = {
    if (ev.isKeyPress && ev.code == KEY_1) {
      logger.info(s"Got $ev turning vol down") *>
        volumeDown
    } else if (ev.isKeyPress && ev.code == KEY_2) {
      logger.info("Got $ev - KEY 2 - IGNORING")
    } else if (ev.isKeyPress && ev.code == KEY_3) {
      logger.info(s"Got $ev turning vol up") *>
        volumeUp
    } else if (ev.isKeyPress && ev.code == KEY_A) {
      logger.info("Got $ev - KEY A - Toggling light") *>
        homeAssistantClient.toggleLight("light.led_regal_m_swiatlo")
    } else if (ev.isKeyPress && ev.code == KEY_B) {
      logger.info("Got $ev - KEY B - Setting light color") *>
        homeAssistantClient.setLightColor(
          "light.led_regal_m_swiatlo",
          "#ffbe87",
          0.8
        )
    } else if (ev.isKeyPress && ev.code == KEY_C) {
      logger.info("Got $ev - KEY C - Setting light color") *>
        homeAssistantClient.setLightColor(
          "light.led_regal_m_swiatlo",
          "#7facff",
          1.0
        )
    } else IO.unit
  }

  private def volumeUp: IO[Unit] =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%+")))

  private def volumeDown: IO[Unit] =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%-")))

  private def runCommand(cmd: os.Shellable): IO[Unit] =
    IO.delay(os.call(cmd)).void

  case class KeyboardState(unreleased: Set[Int])
}