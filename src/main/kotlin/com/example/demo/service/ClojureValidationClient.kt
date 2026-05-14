package com.example.demo.service

import com.example.demo.dto.ClojureReservationValidationRequest
import com.example.demo.dto.ClojureReservationValidationResponse
import com.example.demo.exception.ServiceUnavailableException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Service
class ClojureValidationClient(
    restClientBuilder: RestClient.Builder,
    @Value("\${clojure.validator.url}") validatorUrl: String
) {
    private val logger = LoggerFactory.getLogger(ClojureValidationClient::class.java)
    private val restClient = restClientBuilder.baseUrl(validatorUrl).build()

    fun validate(request: ClojureReservationValidationRequest): ClojureReservationValidationResponse {
        return try {
            logger.info("Calling Clojure reservation validator")

            val response = restClient.post()
                .uri("/validate-reservation")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ClojureReservationValidationResponse::class.java)

            logger.info(
                "Clojure reservation validator result: valid={}, reason={}",
                response?.valid,
                response?.reason
            )

            response ?: throw ServiceUnavailableException("Clojure validation service is unavailable")
        } catch (exception: RestClientException) {
            throw ServiceUnavailableException("Clojure validation service is unavailable")
        }
    }
}
