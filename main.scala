//> using platform native
//> using nativeVersion 0.5.8
//> using scala 3.3.7
//> using dep co.fs2::fs2-io::3.13.0-M7
//> using dep com.lihaoyi::os-lib::0.11.6
//> using dep com.softwaremill.sttp.client4::core_native0.5:4.0.15

package org.polyvariant.macropad4s

import cats.effect.{IO, IOApp, ExitCode}
import InputEventCodes.*
import os._
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import sttp.client4.*
import sttp.model.*

object App extends IOApp {

  def run(args: List[String]): IO[ExitCode] = {
    // Delegate argument parsing to ArgParser
    import org.polyvariant.macropad4s.ArgParser

    ArgParser.parse(args).flatMap {
      case Left(usageMsg) =>
        IO.println(usageMsg) *> IO.pure(ExitCode.Success)
      case Right(devicePath) =>
        for {
          _ <- IO.println(s"Running keyboard grabber! $args")
          _ <- Macropad.make(devicePath).grabKeyboardEventsStream.use {
            stream =>
              stream
                .evalTap(event => IO.println(s"Found event: $event"))
                .evalTap(handleEvent)
                .compile
                .drain
          }
        } yield ExitCode.Success
    }
  }

  private def handleEvent(ev: InputEvent): IO[Unit] = {
    if (ev.isKeyPress && ev.code == KEY_1) {
      IO.println(s"Got $ev turning vol down") *>
        volumeDown
    } else if (ev.isKeyPress && ev.code == KEY_2) {
      IO.println("Got $ev - KEY 2 - IGNORING")
    } else if (ev.isKeyPress && ev.code == KEY_3) {
      IO.println(s"Got $ev turning vol up") *>
        volumeUp
    } else if (ev.isKeyPress && ev.code == KEY_A) {
      IO.println("Got $ev - KEY A - Toggling light")
      homeAssistantClient.toggleLight()
    } else if (ev.isKeyPress && ev.code == KEY_B) {
      IO.println("Got $ev - KEY B - IGNORING")
    } else if (ev.isKeyPress && ev.code == KEY_C) {
      IO.println("Got $ev - KEY C - IGNORING")
    } else IO.unit
  }

  private val volumeUp =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%+")))

  private val volumeDown =
    runCommand(os.Shellable(List("amixer", "sset", "Master", "5%-")))

  private def runCommand(cmd: os.Shellable): IO[Unit] =
    IO.delay(os.call(cmd)).void

  private val homeAssistantClient = new HomeAssistantClient()

  class HomeAssistantClient {
    private val baseUrl = "http://192.168.50.149:8123/api"
    private val authToken = sys.env.getOrElse("HA_TOKEN", "------------------")
    private val entityId = "light.led_regal_m_swiatlo"

    /** Toggles a Home Assistant light using the light.toggle action
      * @return
      *   IO[Unit] representing the asynchronous operation
      */
    def toggleLight(): IO[Unit] = {
      val backend = CurlBackend()

      val request = IO.blocking(
        basicRequest
          .post(uri"$baseUrl/services/light/toggle")
          .header("Authorization", s"Bearer $authToken")
          .body(s"""{"entity_id": "$entityId"}""")
          .contentType("application/json")
          .send(backend)
      )

      for {
        response <- request.map(_.body)
        _ <- IO.println(s"Toggle request sent successfully: $response")
      } yield ()
    }
  }
}
