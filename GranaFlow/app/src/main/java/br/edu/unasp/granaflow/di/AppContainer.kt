package br.edu.unasp.granaflow.di

import android.content.Context
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.core.SessionManager
import br.edu.unasp.granaflow.data.local.AppDatabase
import br.edu.unasp.granaflow.data.remote.BcbApi
import br.edu.unasp.granaflow.data.remote.HttpClientFactory
import br.edu.unasp.granaflow.data.repository.AuthRepository
import br.edu.unasp.granaflow.data.repository.FinanceRepository
import br.edu.unasp.granaflow.data.repository.RateRepository

class AppContainer(context: Context) {
    val session: Session = SessionManager(context)
    private val database = AppDatabase.build(context)
    private val httpClient = HttpClientFactory.create()
    val authRepository = AuthRepository(database.userDao(), session)
    val financeRepository = FinanceRepository(database)
    val rateRepository = RateRepository(BcbApi(httpClient))
}
