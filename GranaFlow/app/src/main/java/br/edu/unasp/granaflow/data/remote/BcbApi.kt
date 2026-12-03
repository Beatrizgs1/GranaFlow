package br.edu.unasp.granaflow.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class BcbApi(private val client: HttpClient) {
    suspend fun latestSelic(): List<SelicDto> =
        client.get("$BASE_URL/bcdata.sgs.$SELIC_SERIES/dados/ultimos/1") {
            parameter("formato", "json")
        }.body()

    companion object {
        const val BASE_URL = "https://api.bcb.gov.br/dados/serie"
        const val SELIC_SERIES = 432
    }
}
