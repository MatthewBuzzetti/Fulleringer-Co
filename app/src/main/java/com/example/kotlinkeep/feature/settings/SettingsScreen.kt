package com.example.kotlinkeep.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kotlinkeep.data.UserStats
import com.example.kotlinkeep.feature.authentication.LocalUserProvider
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import com.example.kotlinkeep.core.ui.DarkBackground

/**
 * App settings page allowing users to change display name, profile picture, and password,
 * view lifetime game statistics, and sign out.
 *
 * @param displayName current display name
 * @param username current username/email
 * @param imageUrl current profile picture URL or URI string
 * @param stats cumulative user statistics
 * @param onSignOut callback triggered when the user taps Sign Out
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    displayName: String,
    username: String = "",
    imageUrl: String = "",
    stats: UserStats = UserStats(),
    onSignOut: () -> Unit = {}
) {
    val userProvider = LocalUserProvider.current
    val scope = rememberCoroutineScope()
    val activeUsername = username.ifBlank { userProvider.currentUserEmail.orEmpty() }

    // State for Display Name form
    var displayNameInput by remember(displayName) { mutableStateOf(displayName) }
    var isUpdatingName by remember { mutableStateOf(false) }
    var nameStatusMessage by remember { mutableStateOf<StatusMessage?>(null) }

    // State for Profile Picture form
    var imageInput by remember(imageUrl) { mutableStateOf(imageUrl) }
    var isUpdatingImage by remember { mutableStateOf(false) }
    var imageStatusMessage by remember { mutableStateOf<StatusMessage?>(null) }

    // State for Password form
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var isUpdatingPassword by remember { mutableStateOf(false) }
    var passwordStatusMessage by remember { mutableStateOf<StatusMessage?>(null) }

    // Activity launcher for choosing an image from gallery
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageInput = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.85f))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header & User Card
        Text(
            text = "Settings",
            fontSize = 28.sp,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 8.dp)
        )

        ProfileHeaderCard(
            displayName = displayName,
            username = activeUsername,
            imageUrl = imageUrl.ifBlank { imageInput }
        )

        // Lifetime Statistics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lifetime Statistics",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatItem("Runs Played", stats.runsPlayed.toString(), Modifier.weight(1f))
                    StatItem("Wins / Losses", "${stats.wins} / ${stats.losses}", Modifier.weight(1f))
                    StatItem("Enemies Slain", stats.enemiesKilled.toString(), Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatItem("Damage Dealt", stats.damageDone.toString(), Modifier.weight(1f))
                    StatItem("Damage Taken", stats.damageTaken.toString(), Modifier.weight(1f))
                    StatItem("Health Healed", stats.healthHealed.toString(), Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatItem("Potions Used", stats.potionsUsed.toString(), Modifier.weight(1f))
                    StatItem("Mulligans", stats.mulligansUsed.toString(), Modifier.weight(1f))
                    StatItem("Win Rate", if (stats.runsPlayed > 0) "${(stats.wins * 100) / stats.runsPlayed}%" else "0%", Modifier.weight(1f))
                }
            }
        }

        // 1. Change Display Name
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change Display Name",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedTextField(
                    value = displayNameInput,
                    onValueChange = {
                        displayNameInput = it
                        nameStatusMessage = null
                    },
                    label = { Text("Display Name") },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                nameStatusMessage?.let { status ->
                    StatusBanner(status)
                }

                Button(
                    onClick = {
                        if (activeUsername.isBlank()) {
                            nameStatusMessage = StatusMessage.Error("No user logged in")
                            return@Button
                        }
                        scope.launch {
                            isUpdatingName = true
                            nameStatusMessage = null
                            val result = userProvider.updateDisplayName(activeUsername, displayNameInput)
                            isUpdatingName = false
                            if (result.isSuccess) {
                                nameStatusMessage = StatusMessage.Success("Display name updated successfully!")
                            } else {
                                nameStatusMessage = StatusMessage.Error(
                                    result.exceptionOrNull()?.message ?: "Failed to update display name"
                                )
                            }
                        }
                    },
                    enabled = !isUpdatingName && displayNameInput.trim() != displayName,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUpdatingName) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Display Name")
                    }
                }
            }
        }

        // 2. Change Profile Picture
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change Profile Picture",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Image Preview
                    ProfileAvatar(
                        imageUrl = imageInput,
                        sizeDp = 64
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = imageInput,
                            onValueChange = {
                                imageInput = it
                                imageStatusMessage = null
                            },
                            label = { Text("Image URL or URI") },
                            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Choose Photo")
                    }

                    Button(
                        onClick = {
                            if (activeUsername.isBlank()) {
                                imageStatusMessage = StatusMessage.Error("No user logged in")
                                return@Button
                            }
                            scope.launch {
                                isUpdatingImage = true
                                imageStatusMessage = null
                                val result = userProvider.updateProfilePicture(activeUsername, imageInput)
                                isUpdatingImage = false
                                if (result.isSuccess) {
                                    imageStatusMessage = StatusMessage.Success("Profile picture updated successfully!")
                                } else {
                                    imageStatusMessage = StatusMessage.Error(
                                        result.exceptionOrNull()?.message ?: "Failed to update profile picture"
                                    )
                                }
                            }
                        },
                        enabled = !isUpdatingImage && imageInput.trim() != imageUrl,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isUpdatingImage) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save Picture")
                        }
                    }
                }

                imageStatusMessage?.let { status ->
                    StatusBanner(status)
                }
            }
        }

        // 3. Change Password
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Change Password",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        passwordStatusMessage = null
                    },
                    label = { Text("New Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        TextButton(onClick = { showNewPassword = !showNewPassword }) {
                            Text(if (showNewPassword) "Hide" else "Show", fontSize = 12.sp)
                        }
                    },
                    visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        passwordStatusMessage = null
                    },
                    label = { Text("Confirm New Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        TextButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                            Text(if (showConfirmPassword) "Hide" else "Show", fontSize = 12.sp)
                        }
                    },
                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                passwordStatusMessage?.let { status ->
                    StatusBanner(status)
                }

                Button(
                    onClick = {
                        if (activeUsername.isBlank()) {
                            passwordStatusMessage = StatusMessage.Error("No user logged in")
                            return@Button
                        }
                        if (newPassword.isBlank()) {
                            passwordStatusMessage = StatusMessage.Error("Please enter a new password")
                            return@Button
                        }
                        if (newPassword.length < 6) {
                            passwordStatusMessage = StatusMessage.Error("Password must be at least 6 characters")
                            return@Button
                        }
                        if (newPassword != confirmPassword) {
                            passwordStatusMessage = StatusMessage.Error("Passwords do not match")
                            return@Button
                        }
                        scope.launch {
                            isUpdatingPassword = true
                            passwordStatusMessage = null
                            val result = userProvider.updatePassword(activeUsername, newPassword)
                            isUpdatingPassword = false
                            if (result.isSuccess) {
                                newPassword = ""
                                confirmPassword = ""
                                passwordStatusMessage = StatusMessage.Success("Password updated successfully!")
                            } else {
                                passwordStatusMessage = StatusMessage.Error(
                                    result.exceptionOrNull()?.message ?: "Failed to update password"
                                )
                            }
                        }
                    },
                    enabled = !isUpdatingPassword && newPassword.isNotEmpty() && confirmPassword.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUpdatingPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Update Password")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Sign Out Button
        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Sign Out", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Individual statistic display cell. */
@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Header card displaying the current profile photo, display name, and username. */
@Composable
private fun ProfileHeaderCard(
    displayName: String,
    username: String,
    imageUrl: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatar(imageUrl = imageUrl, sizeDp = 72)

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = displayName.ifBlank { "User" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (username.isNotBlank()) {
                    Text(
                        text = "Signed in as $username",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

/** Circular avatar component loading [imageUrl] with fallback to default person icon. */
@Composable
private fun ProfileAvatar(
    imageUrl: String,
    sizeDp: Int
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Default Profile Picture",
                modifier = Modifier.size((sizeDp * 0.6).dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Status message state representation. */
private sealed class StatusMessage {
    data class Success(val message: String) : StatusMessage()
    data class Error(val message: String) : StatusMessage()
}

/** Banner showing success or error status feedback. */
@Composable
private fun StatusBanner(status: StatusMessage) {
    val backgroundColor = when (status) {
        is StatusMessage.Success -> Color(0xFFE8F5E9)
        is StatusMessage.Error -> Color(0xFFFFEBEE)
    }
    val contentColor = when (status) {
        is StatusMessage.Success -> Color(0xFF2E7D32)
        is StatusMessage.Error -> Color(0xFFC62828)
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (status) {
                    is StatusMessage.Success -> Icons.Default.Check
                    is StatusMessage.Error -> Icons.Default.Lock
                },
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (status) {
                    is StatusMessage.Success -> status.message
                    is StatusMessage.Error -> status.message
                },
                color = contentColor,
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
