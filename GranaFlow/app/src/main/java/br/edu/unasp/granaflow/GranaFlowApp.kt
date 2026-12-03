package br.edu.unasp.granaflow

import android.app.Application
import br.edu.unasp.granaflow.di.AppContainer

class GranaFlowApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
