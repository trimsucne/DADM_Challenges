package com.example.reto10.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reto10.R
import com.example.reto10.auth.AuthUser

@Composable
fun DelegatedAuthBanner(
    user: AuthUser,
    onLoginClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (user.isAuthenticated) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (user.isAuthenticated) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 18.sp)
                    }
                    Column {
                        Text(user.displayName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Autenticado con Google", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(onClick = onProfileClick) {
                    Text("Mi Perfil")
                }
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Delegar Autenticación", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text("Sin contraseñas locales (Google Sign-In)", style = MaterialTheme.typography.labelSmall)
                }
                Button(
                    onClick = onLoginClick,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_google_logo),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Iniciar Sesión")
                }
            }
        }
    }
}

@Composable
fun AuthProfileDialog(
    user: AuthUser,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perfil de Usuario Autenticado", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Nombre:", fontWeight = FontWeight.Bold)
                        Text(user.displayName)

                        Text("Correo Electrónico:", fontWeight = FontWeight.Bold)
                        Text(user.email)

                        Text("Proveedor Delegado:", fontWeight = FontWeight.Bold)
                        Text(user.providerId)

                        Text("ID Token / Sesión:", fontWeight = FontWeight.Bold)
                        Text(
                            text = user.idToken,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 2
                        )
                    }
                }
                Text(
                    text = "✓ La aplicación delega las credenciales a Google sin guardar contraseñas en el dispositivo.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onLogout()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Cerrar Sesión")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
