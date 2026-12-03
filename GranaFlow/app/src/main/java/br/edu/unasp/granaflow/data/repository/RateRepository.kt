package br.edu.unasp.granaflow.data.repository

import br.edu.unasp.granaflow.data.remote.BcbApi
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.math.BigDecimal

data class SelicRate(val annualPercent: BigDecimal, val date: String)

sealed interface RateResult {
    data class Success(val rate: SelicRate) : RateResult
    data class Failure(val message: String) : RateResult
}

class RateRepository(private val api: BcbApi) {
    private var cache: SelicRate? = null

    suspend fun selic(forceRefresh: Boolean = false): RateResult {
        cache?.takeIf { !forceRefresh }?.let { return RateResult.Success(it) }
        return try {
            val item = api.latestSelic().lastOrNull()
                ?: return RateResult.Failure("O Banco Central não retornou dados.")
            val value = item.valor.trim().replace(',', '.').toBigDecimalOrNull()
                ?: return RateResult.Failure("Resposta inválida do Banco Central.")
            SelicRate(value, item.data).also { cache = it }.let { RateResult.Success(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpRequestTimeoutException) {
            RateResult.Failure("O Banco Central demorou para responder.")
        } catch (e: ConnectTimeoutException) {
            RateResult.Failure("O Banco Central demorou para responder.")
        } catch (e: ResponseException) {
            RateResult.Failure("Serviço do Banco Central indisponível (${e.response.status.value}).")
        } catch (e: ContentConvertException) {
            RateResult.Failure("Resposta inválida do Banco Central.")
        } catch (e: SerializationException) {
            RateResult.Failure("Resposta inválida do Banco Central.")
        } catch (e: IOException) {
            RateResult.Failure("Sem conexão com a internet.")
        } catch (e: Exception) {
            RateResult.Failure("Não foi possível consultar a Selic.")
        }
    }
}
