package br.edu.unasp.granaflow

import br.edu.unasp.granaflow.data.remote.BcbApi
import br.edu.unasp.granaflow.data.remote.HttpClientFactory
import br.edu.unasp.granaflow.data.repository.RateRepository
import br.edu.unasp.granaflow.data.repository.RateResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class RateRepositoryTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun repository(status: HttpStatusCode, body: String, onRequest: (String) -> Unit = {}): RateRepository {
        val engine = MockEngine { request ->
            onRequest(request.url.toString())
            respond(body, status, jsonHeaders)
        }
        return RateRepository(BcbApi(HttpClientFactory.create(engine)))
    }

    @Test
    fun parsesSelic() = runTest {
        var url = ""
        val repo = repository(HttpStatusCode.OK, """[{"data":"01/12/2026","valor":"13.75"}]""") { url = it }
        val result = repo.selic()
        assertTrue(result is RateResult.Success)
        result as RateResult.Success
        assertEquals(0, BigDecimal("13.75").compareTo(result.rate.annualPercent))
        assertEquals("01/12/2026", result.rate.date)
        assertTrue(url.contains("bcdata.sgs.432/dados/ultimos/1"))
        assertTrue(url.contains("formato=json"))
    }

    @Test
    fun serverErrorBecomesFailure() = runTest {
        val result = repository(HttpStatusCode.ServiceUnavailable, "").selic()
        assertTrue(result is RateResult.Failure)
        assertTrue((result as RateResult.Failure).message.contains("503"))
    }

    @Test
    fun emptyListBecomesFailure() = runTest {
        val result = repository(HttpStatusCode.OK, "[]").selic()
        assertTrue(result is RateResult.Failure)
    }

    @Test
    fun invalidJsonBecomesFailure() = runTest {
        val result = repository(HttpStatusCode.OK, "{ erro").selic()
        assertTrue(result is RateResult.Failure)
    }
}
