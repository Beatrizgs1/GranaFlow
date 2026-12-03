package br.edu.unasp.granaflow.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.unasp.granaflow.presentation.AppViewModelProvider
import br.edu.unasp.granaflow.presentation.components.GranaLogo
import br.edu.unasp.granaflow.presentation.components.GranaTextField
import br.edu.unasp.granaflow.presentation.components.PrimaryButton
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme

@Composable
fun LoginScreen(vm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by vm.state.collectAsStateWithLifecycle()
    val c = GranaTheme.colors
    val snackbar = remember { SnackbarHostState() }
    var showReset by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(c.surface)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            GranaLogo(highlightFlow = true)
            Spacer(Modifier.height(56.dp))
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.mintSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.AccountBalanceWallet, null, tint = c.primary, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (state.isRegister) "Crie sua conta" else "Bem-vinda de volta",
                style = MaterialTheme.typography.headlineLarge,
                color = c.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (state.isRegister) "Comece hoje a cuidar do seu futuro." else "Entre para continuar cuidando do seu futuro.",
                style = MaterialTheme.typography.bodyLarge,
                color = c.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(28.dp))
            if (state.isRegister) {
                GranaTextField(state.name, vm::onName, "Nome", placeholder = "Seu nome")
                Spacer(Modifier.height(16.dp))
            }
            GranaTextField(state.email, vm::onEmail, "E-mail", placeholder = "voce@email.com", keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(16.dp))
            GranaTextField(state.password, vm::onPassword, "Senha", placeholder = "••••••", isPassword = true)
            if (!state.isRegister) {
                Text(
                    "Esqueci minha senha",
                    color = c.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showReset = true }
                        .padding(vertical = 10.dp, horizontal = 4.dp)
                )
            } else {
                Spacer(Modifier.height(16.dp))
            }
            state.error?.let {
                Text(it, color = c.expense, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 10.dp))
            }
            PrimaryButton(
                if (state.isRegister) "Criar conta" else "Entrar",
                onClick = vm::submit,
                loading = state.loading
            )
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).height(1.dp).background(c.line))
                Text("ou continue com", color = c.muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 10.dp))
                Box(Modifier.weight(1f).height(1.dp).background(c.line))
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, c.line, RoundedCornerShape(18.dp))
                    .background(c.surface)
                    .clickable(onClick = vm::googleUnavailable),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("G", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFF4285F4))
                Spacer(Modifier.width(12.dp))
                Text("Entrar com Google", style = MaterialTheme.typography.labelLarge, color = c.ink)
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(
                    if (state.isRegister) "Já tem conta? " else "Ainda não tem conta? ",
                    color = c.muted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    if (state.isRegister) "Entrar" else "Criar conta",
                    color = c.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable(onClick = vm::toggleMode)
                )
            }
            Spacer(Modifier.height(32.dp))
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }

    if (showReset) {
        ResetPasswordDialog(
            initialEmail = state.email,
            onDismiss = { showReset = false },
            onConfirm = { name, email, password ->
                vm.resetPassword(name, email, password) { showReset = false }
            }
        )
    }
}

@Composable
private fun ResetPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    val c = GranaTheme.colors
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("Redefinir senha", color = c.ink) },
        text = {
            Column {
                Text("Confirme o nome e o e-mail da conta para criar uma nova senha.", color = c.muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                GranaTextField(name, { name = it }, "Nome cadastrado")
                Spacer(Modifier.height(10.dp))
                GranaTextField(email, { email = it }, "E-mail", keyboardType = KeyboardType.Email)
                Spacer(Modifier.height(10.dp))
                GranaTextField(password, { password = it }, "Nova senha", isPassword = true)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, email, password) }) {
                Text("Redefinir", color = c.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = c.ink) }
        }
    )
}
