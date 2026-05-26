package com.money.management.app.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.money.management.app.presentation.common.FullScreenError
import com.money.management.app.presentation.common.FullScreenLoading
import com.money.management.app.presentation.ui.theme.GreenPositive
import com.money.management.app.presentation.ui.theme.RedNegative

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsState()
    val profileForm by viewModel.profileForm.collectAsState()
    val passwordForm by viewModel.passwordForm.collectAsState()
    val isLoggedOut by viewModel.isLoggedOut.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current

    // Navigate on logout
    LaunchedEffect(isLoggedOut) { if (isLoggedOut) onLogout() }

    // Show success toasts
    LaunchedEffect(profileForm.isSuccess) {
        if (profileForm.isSuccess) {
            Toast.makeText(context, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
            viewModel.resetProfileSuccess()
        }
    }
    LaunchedEffect(passwordForm.isSuccess) {
        if (passwordForm.isSuccess) {
            Toast.makeText(context, "Password berhasil diubah", Toast.LENGTH_SHORT).show()
            viewModel.resetPasswordSuccess()
        }
    }

    var showProfileSheet by remember { mutableStateOf(false) }
    var showPasswordSheet by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pengaturan", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        when (val state = profileState) {
            is SettingsProfileState.Loading -> FullScreenLoading()
            is SettingsProfileState.Error -> FullScreenError(state.message) { viewModel.loadProfile() }
            is SettingsProfileState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Avatar + name
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Text(
                                            text = state.user.fullName.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(state.user.fullName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(state.user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(state.user.currency, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    item {
                        SettingsSection(title = "Akun") {
                            SettingsItem(icon = Icons.Default.Person, label = "Edit Profil", onClick = { showProfileSheet = true })
                            SettingsItem(icon = Icons.Default.Lock, label = "Ubah Password", onClick = { showPasswordSheet = true })
                        }
                    }

                    item {
                        SettingsSection(title = "Tampilan") {
                            SettingsSwitchItem(
                                icon = Icons.Default.DarkMode,
                                label = "Mode Gelap",
                                checked = isDarkMode,
                                onToggle = { viewModel.toggleDarkMode() }
                            )
                        }
                    }

                    item {
                        SettingsSection(title = "Informasi Aplikasi") {
                            SettingsItem(icon = Icons.Default.Info, label = "Versi Aplikasi", trailing = "1.0.0")
                        }
                    }

                    item {
                        Button(
                            onClick = { showLogoutConfirm = true },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                        ) {
                            Icon(Icons.Default.Logout, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Keluar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Bottom Sheet
    if (showProfileSheet) {
        ModalBottomSheet(onDismissRequest = { showProfileSheet = false }) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Edit Profil", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = profileForm.fullName, onValueChange = { viewModel.updateProfileForm(fullName = it) },
                    label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = profileForm.phone, onValueChange = { viewModel.updateProfileForm(phone = it) },
                    label = { Text("Nomor Telepon") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("Mata Uang", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("IDR", "USD", "EUR").forEach { currency ->
                        FilterChip(selected = profileForm.currency == currency, onClick = { viewModel.updateProfileForm(currency = currency) }, label = { Text(currency) })
                    }
                }
                if (profileForm.error != null) Text(profileForm.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                Button(onClick = { viewModel.saveProfile() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), enabled = !profileForm.isLoading) {
                    if (profileForm.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Simpan Perubahan")
                }
            }
        }
    }

    // Change Password Bottom Sheet
    if (showPasswordSheet) {
        ModalBottomSheet(onDismissRequest = { showPasswordSheet = false }) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Ubah Password", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = passwordForm.oldPassword, onValueChange = { viewModel.updatePasswordForm(old = it) },
                    label = { Text("Password Lama") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(value = passwordForm.newPassword, onValueChange = { viewModel.updatePasswordForm(new = it) },
                    label = { Text("Password Baru") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(value = passwordForm.confirmPassword, onValueChange = { viewModel.updatePasswordForm(confirm = it) },
                    label = { Text("Konfirmasi Password Baru") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                if (passwordForm.error != null) Text(passwordForm.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                Button(onClick = { viewModel.changePassword() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), enabled = !passwordForm.isLoading) {
                    if (passwordForm.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Simpan Password")
                }
            }
        }
    }

    // Logout confirmation
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            icon = { Icon(Icons.Default.Logout, null, tint = RedNegative) },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun ini?") },
            confirmButton = {
                Button(onClick = { viewModel.logout(); showLogoutConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)) { Text("Keluar") }
            },
            dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            content()
        }
    }
}

@Composable
private fun SettingsItem(icon: ImageVector, label: String, trailing: String? = null, onClick: () -> Unit = {}) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, modifier = Modifier.weight(1f))
            if (trailing != null) Text(trailing, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            else Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsSwitchItem(icon: ImageVector, label: String, checked: Boolean, onToggle: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = { onToggle() })
        }
    }
}
