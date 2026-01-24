package org.polyvariant.macropad4s

import cats.effect.{IO}
import sttp.client4.*
import sttp.client4.curl.CurlBackend
import sttp.model.*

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
