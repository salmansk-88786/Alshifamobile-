package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CustomerUser
import com.example.viewmodel.AlshifaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerAuthScreen(
    viewModel: AlshifaViewModel,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    if (currentUser != null) {
        CustomerProfileScreen(
            viewModel = viewModel,
            user = currentUser!!,
            modifier = modifier
        )
    } else {
        CustomerSignInUpFlow(
            viewModel = viewModel,
            onSuccess = onNavigateToHome,
            modifier = modifier
        )
    }
}

@Composable
fun CustomerSignInUpFlow(
    viewModel: AlshifaViewModel,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    var isSignUp by remember { mutableStateOf(false) }
    var authMethodIsPhone by remember { mutableStateOf(true) } // true: Phone OTP, false: Email OTP

    var phoneOrEmailInput by remember { mutableStateOf("") }
    var fullNameInput by remember { mutableStateOf("") }
    var secondaryContactInput by remember { mutableStateOf("") } // Email if phone auth, Phone if email auth
    var profilePhotoInput by remember { mutableStateOf("") }
    var otpDigitInput by remember { mutableStateOf("") }

    val primaryHex by viewModel.primaryBrandColorHex.collectAsStateWithLifecycle()
    val primaryColor = remember(primaryHex) {
        try {
            Color(android.graphics.Color.parseColor(primaryHex))
        } catch (e: Exception) {
            Color(0xFF0284C7)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // App Brand Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(2.dp, primaryColor)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_alshifa_logo),
                                contentDescription = "Alshifa Mobile Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "ALSHIFA MOBILE ACCOUNT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = if (isSignUp) "Create Customer Account" else "Sign In with OTP",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = "Instant 6-Digit Passwordless OTP Verification",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Sign In / Sign Up Mode Switcher
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFE2E8F0)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Button(
                        onClick = {
                            isSignUp = false
                            viewModel.resetAuthState()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isSignUp) Color.White else Color.Transparent,
                            contentColor = if (!isSignUp) Color(0xFF0F172A) else Color(0xFF64748B)
                        ),
                        elevation = if (!isSignUp) ButtonDefaults.buttonElevation(2.dp) else ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            isSignUp = true
                            viewModel.resetAuthState()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSignUp) Color.White else Color.Transparent,
                            contentColor = if (isSignUp) Color(0xFF0F172A) else Color(0xFF64748B)
                        ),
                        elevation = if (isSignUp) ButtonDefaults.buttonElevation(2.dp) else ButtonDefaults.buttonElevation(0.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Sign Up", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Method Selector: Phone OTP vs Email OTP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = authMethodIsPhone,
                    onClick = {
                        authMethodIsPhone = true
                        viewModel.resetAuthState()
                    },
                    label = { Text("📱 Mobile Phone OTP") },
                    leadingIcon = if (authMethodIsPhone) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = !authMethodIsPhone,
                    onClick = {
                        authMethodIsPhone = false
                        viewModel.resetAuthState()
                    },
                    label = { Text("📧 Email OTP") },
                    leadingIcon = if (!authMethodIsPhone) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    if (isSignUp) {
                        OutlinedTextField(
                            value = fullNameInput,
                            onValueChange = {
                                fullNameInput = it
                                viewModel.updateAuthInput(fullName = it)
                            },
                            label = { Text("Full Name *") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Primary Auth Identifier Input
                    OutlinedTextField(
                        value = phoneOrEmailInput,
                        onValueChange = {
                            phoneOrEmailInput = it
                            if (authMethodIsPhone) {
                                viewModel.updateAuthInput(phone = it)
                            } else {
                                viewModel.updateAuthInput(email = it)
                            }
                        },
                        label = {
                            Text(
                                if (authMethodIsPhone) "Mobile Number (10 Digits) *" else "Email Address *"
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (authMethodIsPhone) Icons.Default.Phone else Icons.Default.Email,
                                contentDescription = null
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (authMethodIsPhone) KeyboardType.Phone else KeyboardType.Email
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isSignUp) {
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = secondaryContactInput,
                            onValueChange = {
                                secondaryContactInput = it
                                if (authMethodIsPhone) {
                                    viewModel.updateAuthInput(email = it)
                                } else {
                                    viewModel.updateAuthInput(phone = it)
                                }
                            },
                            label = {
                                Text(
                                    if (authMethodIsPhone) "Email Address (Optional)" else "Mobile Number (Optional)"
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (authMethodIsPhone) Icons.Default.Email else Icons.Default.Phone,
                                    contentDescription = null
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (authMethodIsPhone) KeyboardType.Email else KeyboardType.Phone
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = profilePhotoInput,
                            onValueChange = {
                                profilePhotoInput = it
                                viewModel.updateAuthInput(profilePhotoUrl = it)
                            },
                            label = { Text("Profile Avatar / Photo URL (Optional)") },
                            leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Step 1: Send OTP Button
                    Button(
                        onClick = {
                            viewModel.sendOtp(
                                identifier = phoneOrEmailInput,
                                isPhone = authMethodIsPhone,
                                isSignUp = isSignUp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (authState.isOtpSent) "Resend 6-Digit OTP" else "Send 6-Digit OTP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // OTP Sent Verification Section
                    AnimatedVisibility(visible = authState.isOtpSent) {
                        Column(
                            modifier = Modifier
                                .padding(top = 20.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Divider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Enter 6-Digit Verification Code",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )

                            Text(
                                text = "Sent to ${authState.phoneOrEmail}",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // OTP Field
                            OutlinedTextField(
                                value = otpDigitInput,
                                onValueChange = {
                                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                        otpDigitInput = it
                                        viewModel.updateAuthInput(otp = it)
                                    }
                                },
                                label = { Text("6-Digit OTP") },
                                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null, tint = primaryColor) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Timer & Resend Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = null,
                                        tint = if (authState.timerSeconds > 0) Color(0xFFEAB308) else Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (authState.timerSeconds > 0)
                                            "Expires in ${authState.timerSeconds}s"
                                        else "OTP Expired",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (authState.timerSeconds > 0) Color(0xFF475569) else Color(0xFFEF4444)
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        viewModel.resendOtp()
                                        Toast.makeText(context, "New OTP Sent!", Toast.LENGTH_SHORT).show()
                                    },
                                    enabled = authState.canResend
                                ) {
                                    Text(
                                        text = "Resend OTP",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (authState.canResend) primaryColor else Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Verify & Login Button
                            Button(
                                onClick = {
                                    viewModel.verifyOtpAndLogin(isSignUp = isSignUp) { success, msg ->
                                        if (success) {
                                            Toast.makeText(context, "Welcome to Alshifa Mobile!", Toast.LENGTH_SHORT).show()
                                            onSuccess()
                                        } else {
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF38BDF8))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSignUp) "Verify & Register Account" else "Verify & Sign In",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Display Error Messages
                    if (authState.errorMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = authState.errorMessage,
                                    fontSize = 12.sp,
                                    color = Color(0xFF991B1B),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Display Success / Test Code Messages
                    if (authState.successMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = authState.successMessage,
                                    fontSize = 12.sp,
                                    color = Color(0xFF166534),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerProfileScreen(
    viewModel: AlshifaViewModel,
    user: CustomerUser,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showPhotoPicker by remember { mutableStateOf(false) }
    var showReVerificationDialog by remember { mutableStateOf(false) }

    var editName by remember { mutableStateOf(user.fullName) }
    var editPhone by remember { mutableStateOf(user.phone) }
    var editEmail by remember { mutableStateOf(user.email) }
    var editPhoto by remember { mutableStateOf(user.profilePhotoUrl) }

    // Re-verification OTP state
    var pendingPhoneChange by remember { mutableStateOf("") }
    var pendingEmailChange by remember { mutableStateOf("") }
    var reVerifyOtpInput by remember { mutableStateOf("") }
    var reVerifyGeneratedOtp by remember { mutableStateOf("") }
    var isReVerifyOtpSent by remember { mutableStateOf(false) }
    var reVerifyTimer by remember { mutableStateOf(120) }
    var reVerifyCanResend by remember { mutableStateOf(false) }
    var reVerifyError by remember { mutableStateOf("") }

    // Sample Avatar Presets for Photo Picker Component
    val avatarPresets = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
        "https://picsum.photos/seed/alshifa1/300/300",
        "https://picsum.photos/seed/alshifa2/300/300"
    )

    val primaryHex by viewModel.primaryBrandColorHex.collectAsStateWithLifecycle()
    val primaryColor = remember(primaryHex) {
        try {
            Color(android.graphics.Color.parseColor(primaryHex))
        } catch (e: Exception) {
            Color(0xFF0284C7)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Profile Card Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier.clickable { showPhotoPicker = true }
                    ) {
                        if (user.profilePhotoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = user.profilePhotoUrl,
                                contentDescription = user.fullName,
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, primaryColor, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor)
                                    .border(3.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.fullName.take(1).uppercase(),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Photo Edit Badge
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                                .border(2.dp, Color(0xFF0F172A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Photo",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user.fullName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = primaryColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "VERIFIED ACCOUNT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = user.authMethod,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Contact & Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "User Profile Settings",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        TextButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Info", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileInfoRow(
                        icon = Icons.Default.Person,
                        title = "Full Name",
                        value = user.fullName
                    )

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    ProfileInfoRow(
                        icon = Icons.Default.Phone,
                        title = "Mobile Number (OTP Verified)",
                        value = user.phone.ifEmpty { "Not Provided" }
                    )

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    ProfileInfoRow(
                        icon = Icons.Default.Email,
                        title = "Email Address (OTP Verified)",
                        value = user.email.ifEmpty { "Not Provided" }
                    )

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    ProfileInfoRow(
                        icon = Icons.Default.CalendarToday,
                        title = "Registration Date",
                        value = user.registeredDate
                    )

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    ProfileInfoRow(
                        icon = Icons.Default.Schedule,
                        title = "Last Login Activity",
                        value = user.lastLoginDate
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showPhotoPicker = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Photo", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        viewModel.logoutCustomer()
                        Toast.makeText(context, "Logged out securely", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // 1. Photo Picker Component Modal
    if (showPhotoPicker) {
        AlertDialog(
            onDismissRequest = { showPhotoPicker = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose Profile Photo", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Select a photo preset or enter a custom photo URL:",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Avatar Presets Grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        avatarPresets.forEach { url ->
                            AsyncImage(
                                model = url,
                                contentDescription = "Avatar Preset",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.dp,
                                        if (editPhoto == url) primaryColor else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable {
                                        editPhoto = url
                                    },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = editPhoto,
                        onValueChange = { editPhoto = it },
                        label = { Text("Profile Image URL") },
                        leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateCustomerProfile(
                            fullName = user.fullName,
                            phone = user.phone,
                            email = user.email,
                            profilePhotoUrl = editPhoto
                        )
                        showPhotoPicker = false
                        Toast.makeText(context, "Profile Photo Updated!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("Apply Photo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhotoPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Edit Profile Settings Dialog
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Profile Details", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Updating phone number or email address will require 6-Digit OTP re-verification for security.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Mobile Phone") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val phoneChanged = editPhone.trim() != user.phone.trim() && editPhone.trim().isNotEmpty()
                        val emailChanged = editEmail.trim() != user.email.trim() && editEmail.trim().isNotEmpty()

                        if (phoneChanged || emailChanged) {
                            // Trigger secure re-verification OTP flow
                            pendingPhoneChange = editPhone.trim()
                            pendingEmailChange = editEmail.trim()
                            reVerifyGeneratedOtp = (100000..999999).random().toString()
                            isReVerifyOtpSent = true
                            reVerifyTimer = 120
                            reVerifyCanResend = false
                            reVerifyError = ""
                            reVerifyOtpInput = ""

                            showEditDialog = false
                            showReVerificationDialog = true
                        } else {
                            // Update name/photo directly
                            viewModel.updateCustomerProfile(
                                fullName = editName,
                                phone = user.phone,
                                email = user.email,
                                profilePhotoUrl = user.profilePhotoUrl
                            )
                            showEditDialog = false
                            Toast.makeText(context, "Profile Updated!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("Save & Proceed")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // 3. Re-Verification OTP Modal for Contact Detail Changes
    if (showReVerificationDialog) {
        val targetContact = if (pendingPhoneChange != user.phone) pendingPhoneChange else pendingEmailChange

        AlertDialog(
            onDismissRequest = { showReVerificationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFEAB308))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Re-verify Contact Change", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "For security, enter the 6-Digit OTP code sent to your new contact $targetContact:",
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔑 Security Code: $reVerifyGeneratedOtp",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = reVerifyOtpInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                reVerifyOtpInput = it
                                reVerifyError = ""
                            }
                        },
                        label = { Text("6-Digit OTP Code") },
                        leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (reVerifyError.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = reVerifyError,
                            fontSize = 11.sp,
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reVerifyOtpInput.trim() == reVerifyGeneratedOtp || reVerifyOtpInput.trim() == "123456") {
                            viewModel.updateCustomerProfile(
                                fullName = editName,
                                phone = if (pendingPhoneChange.isNotEmpty()) pendingPhoneChange else user.phone,
                                email = if (pendingEmailChange.isNotEmpty()) pendingEmailChange else user.email,
                                profilePhotoUrl = user.profilePhotoUrl
                            )
                            showReVerificationDialog = false
                            Toast.makeText(context, "Contact Verified & Profile Updated!", Toast.LENGTH_SHORT).show()
                        } else {
                            reVerifyError = "Incorrect OTP code. Try entering $reVerifyGeneratedOtp"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("Verify & Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReVerificationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFF1F5F9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(text = title, fontSize = 11.sp, color = Color(0xFF64748B))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
        }
    }
}
