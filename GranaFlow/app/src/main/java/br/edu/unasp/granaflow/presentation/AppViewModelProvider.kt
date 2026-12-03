package br.edu.unasp.granaflow.presentation

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.unasp.granaflow.GranaFlowApp
import br.edu.unasp.granaflow.presentation.auth.AuthViewModel
import br.edu.unasp.granaflow.presentation.goals.GoalsViewModel
import br.edu.unasp.granaflow.presentation.home.HomeViewModel
import br.edu.unasp.granaflow.presentation.movements.MovementsViewModel
import br.edu.unasp.granaflow.presentation.profile.ProfileViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(app().container.authRepository) }
        initializer {
            val c = app().container
            HomeViewModel(c.authRepository, c.financeRepository, c.session)
        }
        initializer {
            val c = app().container
            MovementsViewModel(c.financeRepository, c.session)
        }
        initializer {
            val c = app().container
            GoalsViewModel(c.financeRepository, c.rateRepository, c.session)
        }
        initializer {
            val c = app().container
            ProfileViewModel(app(), c.authRepository, c.financeRepository, c.session)
        }
    }
}

fun CreationExtras.app(): GranaFlowApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GranaFlowApp
