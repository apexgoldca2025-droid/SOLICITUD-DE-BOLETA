package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ADMIN_EMAIL
import com.example.data.BoletaRepository
import com.example.data.TipoBoleta
import com.example.data.UiState
import com.example.ui.BoletaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.notifications.BoletaNotificationHelper
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BoletaFormScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BoletasGhTheme
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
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
    private var openAdminFromNotification by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        BoletaNotificationHelper.ensureChannel(this)
        openAdminFromNotification = intent?.getBooleanExtra(BoletaNotificationHelper.EXTRA_OPEN_ADMIN, false) == true
        setContent {
            BoletasGhTheme {
                AppRoot(
                    openAdminRequested = openAdminFromNotification,
                    onOpenAdminConsumed = { openAdminFromNotification = false },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(BoletaNotificationHelper.EXTRA_OPEN_ADMIN, false)) {
            openAdminFromNotification = true
        }
    }
}

@Composable
private fun AppRoot(
    openAdminRequested: Boolean,
    onOpenAdminConsumed: () -> Unit,
) {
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
            AuthenticatedApp(
                user = user,
                openAdminRequested = openAdminRequested,
                onOpenAdminConsumed = onOpenAdminConsumed,
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    user: FirebaseUser,
    openAdminRequested: Boolean,
    onOpenAdminConsumed: () -> Unit,
) {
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
    val isMarkingId by viewModel.isMarkingId.collectAsStateWithLifecycle()

    var destination by remember { mutableStateOf(AppDestination.HOME) }
    var showAdminDeniedDialog by remember { mutableStateOf(false) }

    // Request notification permission on Android 13+ strictly for the authorized admin
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    LaunchedEffect(isAdmin) {
        if (isAdmin && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!BoletaNotificationHelper.hasNotificationPermission(context)) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Route directly to Admin Panel when tapping a notification (verified admin only)
    LaunchedEffect(openAdminRequested, isAdmin) {
        if (openAdminRequested) {
            if (isAdmin) {
                destination = AppDestination.ADMIN
            }
            onOpenAdminConsumed()
        }
    }

    // Track seen boletas and fire real system notifications when new pending requests arrive for admin
    var hasLoadedInitialBoletas by remember(user.uid) { mutableStateOf(false) }
    var seenBoletaIds by remember(user.uid) { mutableStateOf(emptySet<String>()) }

    LaunchedEffect(boletasState, isAdmin) {
        if (!isAdmin) return@LaunchedEffect
        val success = boletasState as? UiState.Success ?: return@LaunchedEffect
        val currentIds = success.data.map { it.id }.toSet()
        if (!hasLoadedInitialBoletas) {
            seenBoletaIds = currentIds
            hasLoadedInitialBoletas = true
        } else {
            val newBoletas = success.data.filter { it.id !in seenBoletaIds }
            if (newBoletas.isNotEmpty()) {
                seenBoletaIds = currentIds
                newBoletas.forEach { boleta ->
                    BoletaNotificationHelper.showNewBoletaNotification(context, boleta)
                }
                val latest = newBoletas.first()
                snackbarHostState.showSnackbar(
                    "Nueva solicitud pendiente de ${latest.tipo}: ${latest.grado} ${latest.nombresApellidos}"
                )
            } else if (currentIds != seenBoletaIds) {
                seenBoletaIds = currentIds
            }
        }
    }

    LaunchedEffect(deleteMessage) {
        val msg = deleteMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearDeleteMessage()
        }
    }

    // Safety guard: never render ADMIN for non-admin accounts
    if (destination == AppDestination.ADMIN && !isAdmin) {
        destination = AppDestination.HOME
    }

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
                            onOpenAdminPanel = {
                                if (isAdmin) {
                                    destination = AppDestination.ADMIN
                                } else {
                                    showAdminDeniedDialog = true
                                }
                            },
                        )
                    } else {
                        AdminPanelScreen(
                            isAdmin = isAdmin,
                            boletasState = boletasState,
                            isDeletingId = isDeletingId,
                            isMarkingId = isMarkingId,
                            onBack = { destination = AppDestination.HOME },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                            onToggleListo = viewModel::toggleBoletaListo,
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

    if (showAdminDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDeniedDialog = false },
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = RoyalBlueDark,
                    modifier = Modifier.size(30.dp),
                )
            },
            title = {
                Text(
                    text = "Acceso restringido",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "Solo el correo autorizado $ADMIN_EMAIL puede ingresar al Panel Administrador.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdminDeniedDialog = false
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                ) {
                    Text("Cambiar cuenta")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminDeniedDialog = false }) {
                    Text("Cerrar")
                }
            },
        )
    }
}
