package org.polyvariant.macropad4s

import cats.effect.{IO}
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import sttp.model.*
import scala.util.{Try, Success, Failure}

class HomeAssistantClient(logger: Logger) {
  private val backend = CurlBackend()
  private val baseUrl = "http://192.168.50.149:8123/api"
  private val authToken = sys.env.getOrElse("HA_TOKEN", "------------------")

  /** Toggles a Home Assistant light using the light.toggle action
    * @return
    *   IO[Unit] representing the asynchronous operation
    */
  def toggleLight(entityId: String): IO[Unit] = {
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
      _ <- logger.debug(s"Toggle request sent successfully: $response")
    } yield ()
  }

  /** Changes the light intensity by a specified delta percentage
    * @param entityId
    *   The entity ID of the light to adjust
    * @param delta
    *   The delta percentage to adjust brightness by (-1.0 to 1.0)
    * @return
    *   IO[Unit] representing the asynchronous operation
    */
  def changeLightIntensity(entityId: String, delta: Double): IO[Unit] = {
    // Validate that delta is between -1.0 and 1.0
    if (delta < -1.0 || delta > 1.0) {
      IO.raiseError(
        new IllegalArgumentException("Delta must be between -1.0 and 1.0")
      )
    } else {
      val request = IO.blocking(
        basicRequest
          .post(uri"$baseUrl/services/light/turn_on")
          .header("Authorization", s"Bearer $authToken")
          .body(
            s"""{"entity_id": "$entityId", "brightness_step_pct": $delta}"""
          )
          .contentType("application/json")
          .send(backend)
      )

      for {
        response <- request.map(_.body)
        _ <- logger.debug(
          s"Change light intensity request sent successfully: $response"
        )
      } yield ()
    }
  }

  /** Sets the color and intensity of a Home Assistant light
    * @param entityId
    *   The entity ID of the light to set
    * @param hexColor
    *   The hex color string (e.g. "#FF0000")
    * @param intensity
    *   The brightness intensity (0.0 to 1.0)
    * @return
    *   IO[Unit] representing the asynchronous operation
    */
  def setLightColor(
      entityId: String,
      hexColor: String,
      intensity: Double
  ): IO[Unit] = {
    // Validate intensity is between 0.0 and 1.0
    if (intensity < 0.0 || intensity > 1.0) {
      IO.raiseError(
        new IllegalArgumentException("Intensity must be between 0.0 and 1.0")
      )
    } else {
      // Parse hex color to extract RGB values
      val rgbColor = parseHexColor(hexColor)

      // Create the request body with entity_id, rgb_color, and brightness
      val requestBody = s"""{
        "entity_id": "$entityId",
        "rgb_color": [$rgbColor],
        "brightness": ${math.round(intensity * 255).toInt}
      }"""

      val request = IO.blocking(
        basicRequest
          .post(uri"$baseUrl/services/light/turn_on")
          .header("Authorization", s"Bearer $authToken")
          .body(requestBody)
          .contentType("application/json")
          .send(backend)
      )

      for {
        response <- request.map(_.body)
        _ <- logger.debug(
          s"Set light color request sent successfully: $response"
        )
      } yield ()
    }
  }

  /** Parses a hex color string to extract RGB values
    * @param hexColor
    *   The hex color string (e.g. "#FF0000")
    * @return
    *   A string with comma-separated RGB values
    */
  private def parseHexColor(hexColor: String): String = {
    // Remove the # prefix if present
    val cleanHex =
      if (hexColor.startsWith("#")) hexColor.substring(1) else hexColor

    // Parse the hex values to RGB components
    val r = Integer.parseInt(cleanHex.substring(0, 2), 16)
    val g = Integer.parseInt(cleanHex.substring(2, 4), 16)
    val b = Integer.parseInt(cleanHex.substring(4, 6), 16)

    s"$r, $g, $b"
  }
}
