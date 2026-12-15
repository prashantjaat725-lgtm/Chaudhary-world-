package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    state: AppUiState,
    onLoginSuccess: (String, String) -> Unit, // provider, identifier
    onShowToast: (String) -> Unit
) {
    var showPhoneLogin by remember { mutableStateOf(false) }
    var phoneNumber by remember { mutableStateOf("") }
    var selectedCountryCode by remember { mutableStateOf("+91") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .testTag("login_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Icon / Mascot
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFF38BDF8))))
                    .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFF1E293B), modifier = Modifier.size(48.dp))
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Chaudhary World",
                color = Color(0xFF1E293B),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Party Game & Voice Chat",
                color = Color(0xFF64748B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(24.dp))

            if (!showPhoneLogin) {
                // Logout banner if logged out
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF334155))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text("You have already logged out.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))

                // Google Sign In Button
                Button(
                    onClick = {
                        if (state.savedAccounts.size >= 2) {
                            onShowToast("Device limit reached: Maximum 2 accounts allowed per device!")
                        } else {
                            onLoginSuccess("Google", "google_${System.currentTimeMillis().toString().takeLast(4)}@gmail.com")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(28.dp))
                        .testTag("login_google_btn")
                ) {
                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = Color(0xFFEA4335), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Sign in with Google", color = Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(12.dp))

                // Facebook Sign In Button
                Button(
                    onClick = {
                        if (state.savedAccounts.size >= 2) {
                            onShowToast("Device limit reached: Maximum 2 accounts allowed per device!")
                        } else {
                            onLoginSuccess("Facebook", "fb_user_${System.currentTimeMillis().toString().takeLast(4)}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("login_facebook_btn")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Sign in with Facebook", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(12.dp))

                // Phone number login toggle button
                OutlinedButton(
                    onClick = { showPhoneLogin = true },
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("login_phone_toggle_btn")
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, tint = Color(0xFF0EA5E9), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Login with Phone Number", color = Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

            } else {
                // Phone Number Input Screen (matching Screenshot 2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showPhoneLogin = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                        }
                        Text("Login with phone number", color = Color(0xFF1E293B), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    Text("Phone number", color = Color(0xFF64748B), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF0EA5E9), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedCountryCode, color = Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = Color(0xFF64748B))
                        Spacer(Modifier.width(10.dp))
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            placeholder = { Text("Enter mobile number") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("phone_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (phoneNumber.length < 8) {
                                onShowToast("Please enter a valid mobile number")
                            } else if (state.savedAccounts.size >= 2) {
                                onShowToast("Device limit reached: Maximum 2 accounts allowed per device!")
                            } else {
                                onLoginSuccess("Phone", "$selectedCountryCode $phoneNumber")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C7FF)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("send_whatsapp_code_btn")
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send code via WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(Modifier.height(40.dp))

            Text(
                text = "Login means you agree to Terms of Service and Privacy Policy",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SwitchAccountDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onAddNewAccount: () -> Unit,
    onDeleteAccount: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = BgCard,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Switch Account", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    TextButton(onClick = onDismiss) {
                        Text("Done", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("After adding an account, you can switch accounts on this device (Max 2 accounts).", color = TextSecondary, fontSize = 12.sp)

                Spacer(Modifier.height(16.dp))

                // List of saved accounts (max 2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.savedAccounts.forEach { acc ->
                        val isCurrent = acc.userId == state.profile.userId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isCurrent) BgCardElevated else BgDeep)
                                .border(1.2.dp, if (isCurrent) GoldPrimary else BgBorderSubtle, RoundedCornerShape(16.dp))
                                .clickable {
                                    onSwitchAccount(acc.userId)
                                    onDismiss()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF8B5CF6).copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(acc.playerName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(acc.playerName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("ID: ${acc.userId} • ${acc.handle}", color = TextSecondary, fontSize = 11.sp)
                                if (isCurrent) {
                                    Spacer(Modifier.height(2.dp))
                                    Text("Current Login", color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (!isCurrent) {
                                IconButton(
                                    onClick = { onDeleteAccount(acc.userId) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (state.savedAccounts.size < 2) {
                    OutlinedButton(
                        onClick = {
                            if (state.savedAccounts.size >= 2) {
                                onShowToast("Device limit reached: Maximum 2 accounts allowed per device!")
                            } else {
                                onAddNewAccount()
                                onDismiss()
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_new_account_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add New Account (Max 2)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                } else {
                    Text(
                        text = "Device limit reached (2/2 accounts). Switch between them or delete one to add another.",
                        color = TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
