package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ADMIN_EMAIL
import com.example.data.BoletaRepository
import com.example.data.TipoBoleta
import com.example.ui.BoletaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BoletaFormScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BoletasGhTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class AppDestination {
    HOME,
    ADMIN,
    FORM,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoletasGhTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedApp(user = user)
        }
    }
}

@Composable
private fun AuthenticatedApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isAdmin = remember(user.email, user.isEmailVerified) {
        user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    val viewModel: BoletaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BoletaViewModel(
                    repository = BoletaRepository(db),
                    currentUserId = user.uid,
                    isAdmin = isAdmin,
                )
            }
        },
    )

    val boletasState by viewModel.boletasState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val deleteMessage by viewModel.deleteMessage.collectAsStateWithLifecycle()
    val isDeletingId by viewModel.isDeletingId.collectAsStateWithLifecycle()

    LaunchedEffect(deleteMessage) {
        val msg = deleteMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearDeleteMessage()
        }
    }

    var destination by remember { mutableStateOf(AppDestination.HOME) }

    when (destination) {
        AppDestination.FORM -> {
            BoletaFormScreen(
                state = formState,
                onBack = { destination = AppDestination.HOME },
                onGradoSelected = viewModel::onGradoSelected,
                onNombresChanged = viewModel::onNombresChanged,
                onCedulaChanged = viewModel::onCedulaChanged,
                onCargoChanged = viewModel::onCargoChanged,
                onFechaSalidaSelected = viewModel::onFechaSalidaSelected,
                onCantidadDiasChanged = viewModel::onCantidadDiasChanged,
                onStepDias = viewModel::stepDias,
                onDireccionChanged = viewModel::onDireccionChanged,
                onTelefonoPersonalChanged = viewModel::onTelefonoPersonalChanged,
                onTelefonoEmergenciaChanged = viewModel::onTelefonoEmergenciaChanged,
                onSubmit = viewModel::submitForm,
                onSuccessDismissAndHome = {
                    viewModel.dismissSuccessDialog()
                    destination = AppDestination.HOME
                },
            )
        }

        AppDestination.HOME,
        AppDestination.ADMIN,
        -> {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.White,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding(),
                ) {
                    if (destination == AppDestination.HOME) {
                        HomeScreen(
                            isAdmin = isAdmin,
                            onSelectTipo = { tipo: TipoBoleta ->
                                viewModel.startNewForm(tipo)
                                destination = AppDestination.FORM
                            },
                            onOpenAdminPanel = { destination = AppDestination.ADMIN },
                        )
                    } else {
                        AdminPanelScreen(
                            isAdmin = isAdmin,
                            boletasState = boletasState,
                            isDeletingId = isDeletingId,
                            onBack = { destination = AppDestination.HOME },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                            onDeleteBoleta = viewModel::deleteBoleta,
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                }
            }
        }
    }
}
