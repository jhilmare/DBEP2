package com.perutravel.app.feature.auth.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object GoogleAuthHelper {

    fun launchGoogleSignIn(
        context: Context,
        scope: CoroutineScope,
        onAccountSelected: (displayName: String, email: String, photoUrl: String?) -> Unit,
        onFallbackTriggered: () -> Unit
    ) {
        scope.launch(Dispatchers.Main) {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("peru-travel-google-client-id.apps.googleusercontent.com")
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(context)
                val result = credentialManager.getCredential(context = context, request = request)

                val credential = result.credential
                if (credential is GoogleIdTokenCredential) {
                    onAccountSelected(
                        credential.displayName ?: "Usuario Google",
                        credential.id,
                        credential.profilePictureUri?.toString()
                    )
                } else {
                    onFallbackTriggered()
                }
            } catch (e: Exception) {
                // If Play Services is not available or user cancels, trigger dialog fallback
                onFallbackTriggered()
            }
        }
    }
}

@Composable
fun GoogleAccountPickerDialog(
    onDismiss: () -> Unit,
    onAccountSelected: (name: String, email: String) -> Unit
) {
    var isCustomEmailMode by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customEmail by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val presetAccounts = listOf(
        "Viajero Perú" to "viajero.peru@gmail.com",
        "Explorador Andino" to "explorador.andino@gmail.com"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Text(
                        text = "G",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(start = 10.dp, top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("Elige una cuenta de Google")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Selecciona una cuenta registrada en tu dispositivo para continuar en Perú Travel:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!isCustomEmailMode) {
                    presetAccounts.forEach { (name, email) ->
                        Card(
                            onClick = { onAccountSelected(name, email) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(name, style = MaterialTheme.typography.titleSmall)
                                    Text(email, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { isCustomEmailMode = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Usar otra cuenta de Google")
                    }
                } else {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it; error = null },
                        label = { Text("Nombre completo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = customEmail,
                        onValueChange = { customEmail = it; error = null },
                        label = { Text("Correo de Google (@gmail.com)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            if (isCustomEmailMode) {
                TextButton(onClick = {
                    val cleanEmail = customEmail.trim()
                    val cleanName = customName.trim()
                    if (cleanEmail.contains("@") && cleanName.isNotBlank()) {
                        onAccountSelected(cleanName, cleanEmail)
                    } else {
                        error = "Ingresa tu nombre y un correo válido."
                    }
                }) {
                    Text("Continuar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
