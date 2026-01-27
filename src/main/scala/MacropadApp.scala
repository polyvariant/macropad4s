package org.polyvariant.macropad4s

import cats.effect.{IO, IOApp, ExitCode}
import fs2.Stream
import InputEventCodes.*
import os._
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import org.polyvariant.macropad4s.Logger
import org.polyvariant.macropad4s.ArgParser

/**
 * Trait representing the Macropad application framework.
 * This trait provides the infrastructure for macropad applications while allowing
 * users to implement their own event handling logic.
 */
trait MacropadApp extends IOApp {
  
  /**
   * Main entry point for the application.
   * This method orchestrates the application flow, including argument parsing,
   * device setup, and event processing.
   */
  def run(args: List[String]): IO[ExitCode] = {
    val logger = ScribeLogger

    ArgParser.parse(args).flatMap {
      case Left(usageMsg) =>
        logger.info(usageMsg) *> IO.pure(ExitCode.Success)
      case Right(devicePath) =>
        runApplication(devicePath, logger)
    }
  }

  /**
   * Main application logic that handles device setup and event processing.
   */
  private def runApplication(devicePath: String, logger: Logger): IO[ExitCode] = {
    for {
      _ <- logger.info(s"Running keyboard grabber! Device: $devicePath")
      homeAssistantClient = new HomeAssistantClient(logger)
      _ <- Macropad.make(devicePath).grabKeyboardEventsStream.use { stream =>
        processWithState(stream)
          .evalTap { case (state, event) =>
            logger.info(s"Found event: $event, current state: $state")
            // logger.debug(s"Found event: $event, current state: $state")
          }
          .evalMap(handleEvent(homeAssistantClient, logger))
          .compile
          .drain
      }
    } yield ExitCode.Success
  }

  /**
   * Function that processes events with keyboard state using fs2 scan.
   */
  private def processWithState(stream: Stream[IO, InputEvent]): Stream[IO, (KeyboardState, InputEvent)] = {
    stream.scan(KeyboardState(Set.empty[Int])) {
      (state, event) =>
        KeyboardState.update(state, event)
    }.zip(stream)
  }

  /**
   * Abstract method that users must implement to handle events.
   * This is the main extension point for custom macropad functionality.
   */
  def handleEvent(
    homeAssistantClient: HomeAssistantClient,
    logger: Logger
  )(state: KeyboardState, ev: InputEvent): IO[Unit]

}