package br.edu.unasp.granaflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.edu.unasp.granaflow.navigation.GranaNavHost
import br.edu.unasp.granaflow.ui.theme.GranaFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as GranaFlowApp).container
        setContent {
            val dark by container.session.darkTheme.collectAsStateWithLifecycle()
            GranaFlowTheme(darkTheme = dark) {
                GranaNavHost(container.session)
            }
        }
    }
}
