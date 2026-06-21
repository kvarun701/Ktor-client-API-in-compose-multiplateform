package com.ganesh.logintut

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import logintut.shared.generated.resources.Res
import logintut.shared.generated.resources.compose_multiplatform

// --- Custom SVG Icons ---
val EmailIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Email",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(2f, 4f)
            lineTo(22f, 4f)
            lineTo(22f, 20f)
            lineTo(2f, 20f)
            close()
            moveTo(2f, 4f)
            lineTo(12f, 13f)
            lineTo(22f, 4f)
        }
    }.build()
}

val LockIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Lock",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 10f)
            lineTo(20f, 10f)
            lineTo(20f, 22f)
            lineTo(4f, 22f)
            close()
        }
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(8f, 10f)
            lineTo(8f, 7f)
            quadTo(8f, 3f, 12f, 3f)
            quadTo(16f, 3f, 16f, 7f)
            lineTo(16f, 10f)
        }
    }.build()
}

val EyeIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Eye",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(1f, 12f)
            quadTo(12f, 2f, 23f, 12f)
            quadTo(12f, 22f, 1f, 12f)
            close()
        }
        path(
            fill = SolidColor(Color.White)
        ) {
            moveTo(12f, 9f)
            quadTo(15f, 9f, 15f, 12f)
            quadTo(15f, 15f, 12f, 15f)
            quadTo(9f, 15f, 9f, 12f)
            quadTo(9f, 9f, 12f, 9f)
            close()
        }
    }.build()
}

val EyeOffIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "EyeOff",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.White),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(1f, 12f)
            quadTo(12f, 2f, 23f, 12f)
            quadTo(12f, 22f, 1f, 12f)
            close()
            moveTo(3f, 3f)
            lineTo(21f, 21f)
        }
    }.build()
}

// --- Password Strength Enumeration ---
enum class PasswordStrength(val label: String, val color: Color, val progress: Float) {
    EMPTY("", Color.Transparent, 0f),
    WEAK("Weak", Color(0xFFE74C3C), 0.33f),
    MEDIUM("Medium", Color(0xFFF1C40F), 0.66f),
    STRONG("Strong", Color(0xFF2ECC71), 1f)
}

fun checkPasswordStrength(password: String): PasswordStrength {
    if (password.isEmpty()) return PasswordStrength.EMPTY
    
    var score = 0
    if (password.length >= 6) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isDigit() || !it.isLetterOrDigit() }) score++
    
    return when (score) {
        0, 1 -> PasswordStrength.WEAK
        2 -> PasswordStrength.MEDIUM
        else -> PasswordStrength.STRONG
    }
}

// --- JSON Parser Helper (Zero-dependency) ---
fun parseJsonStringField(json: String, fieldName: String): String? {
    val cleanJson = json.replace(" ", "").replace("\n", "").replace("\r", "").replace("\t", "")
    val searchString = "\"$fieldName\":\""
    val startIndex = cleanJson.indexOf(searchString)
    if (startIndex == -1) return null
    val valStart = startIndex + searchString.length
    val endIndex = cleanJson.indexOf("\"", valStart)
    if (endIndex == -1) return null
    return cleanJson.substring(valStart, endIndex)
}

// --- Email Validation Function ---
fun isValidEmail(email: String): Boolean {
    val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    return email.matches(emailRegex)
}

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit = {}) {
    // State persistence across recompositions using rememberSaveable (as recommended)
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var successState by remember { mutableStateOf(false) }
    
    val coroutineScope = rememberCoroutineScope()
    val passwordStrength = remember(password) { checkPasswordStrength(password) }

    fun handleLogin() {
        var hasError = false
        
        if (email.isBlank()) {
            emailError = "Email field cannot be empty"
            hasError = true
        } else if (!isValidEmail(email)) {
            emailError = "Please enter a valid email address"
            hasError = true
        } else {
            emailError = null
        }

        if (password.isBlank()) {
            passwordError = "Password field cannot be empty"
            hasError = true
        } else if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
            hasError = true
        } else {
            passwordError = null
        }

        if (!hasError) {
            isLoading = true
            apiLogin(email, password) { success, responseText ->
                isLoading = false
                if (success) {
                    val parsedEmail = parseJsonStringField(responseText, "email") ?: email
                    val parsedName = parseJsonStringField(responseText, "name") ?: ""
                    val welcomeText = if (parsedName.isNotEmpty()) "$parsedName ($parsedEmail)" else parsedEmail

                    successState = true
                    coroutineScope.launch {
                        delay(1000)
                        onLoginSuccess(welcomeText)
                    }
                } else {
                    val errorMsg = if (responseText.contains("\"message\"")) {
                        parseJsonStringField(responseText, "message") ?: "Invalid email or password"
                    } else {
                        responseText.take(60)
                    }
                    passwordError = errorMsg
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = successState,
            transitionSpec = {
                fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
            }
        ) { isSuccess ->
            if (isSuccess) {
                // Success screen
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        shape = RoundedCornerShape(100.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2ECC71).copy(alpha = 0.2f)),
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("✓", fontSize = 48.sp, color = Color(0xFF2ECC71), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Login Successful!",
                        fontSize = 28.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Welcome back,\n$email",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Adaptive layout using BoxWithConstraints
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeContentPadding()
                ) {
                    val isWideScreen = maxWidth >= 600.dp

                    if (isWideScreen) {
                        // Landscape/Tablet Split Layout
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Brand/Hero Section (50%)
                            Column(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight()
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF3A6073).copy(alpha = 0.5f),
                                                Color(0xFF3A7BD5).copy(alpha = 0.5f)
                                            )
                                        )
                                    )
                                    .padding(40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.compose_multiplatform),
                                    contentDescription = "Logo",
                                    modifier = Modifier.size(120.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "Simplify Your Workflow",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "One secure account connecting all your Android, iOS, and Web devices seamlessly.",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }

                            // Right Form Section (50%)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Account Login",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Enter your credentials to continue",
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(32.dp))

                                    LoginFormContent(
                                        email = email,
                                        onEmailChange = { email = it },
                                        emailError = emailError,
                                        password = password,
                                        onPasswordChange = { password = it },
                                        passwordError = passwordError,
                                        passwordStrength = passwordStrength,
                                        isPasswordVisible = isPasswordVisible,
                                        onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                                        isLoading = isLoading,
                                        onLoginClick = { handleLogin() }
                                    )
                                }
                            }
                        }
                    } else {
                        // Portrait/Mobile Layout
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // Small logo at the top
                                Image(
                                    painter = painterResource(Res.drawable.compose_multiplatform),
                                    contentDescription = "Logo",
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Welcome Back",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Sign in to your multiplatform account",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(28.dp))

                                // Centered Elevated Card for the Form
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White.copy(alpha = 0.08f)
                                    ),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        LoginFormContent(
                                            email = email,
                                            onEmailChange = { email = it },
                                            emailError = emailError,
                                            password = password,
                                            onPasswordChange = { password = it },
                                            passwordError = passwordError,
                                            passwordStrength = passwordStrength,
                                            isPasswordVisible = isPasswordVisible,
                                            onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                                            isLoading = isLoading,
                                            onLoginClick = { handleLogin() }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginFormContent(
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    passwordStrength: PasswordStrength,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    isLoading: Boolean,
    onLoginClick: () -> Unit
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Column(modifier = Modifier.fillMaxWidth()) {
        // --- Email Input ---
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email Address") },
            placeholder = { Text("example@domain.com") },
            leadingIcon = {
                Icon(
                    imageVector = EmailIcon,
                    contentDescription = "Email Icon",
                    tint = if (emailError != null) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.6f)
                )
            },
            isError = emailError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color(0xFF3498DB),
                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                focusedBorderColor = Color(0xFF3498DB),
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                cursorColor = Color(0xFF3498DB)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = emailError != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(
                text = emailError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Password Input ---
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            leadingIcon = {
                Icon(
                    imageVector = LockIcon,
                    contentDescription = "Lock Icon",
                    tint = if (passwordError != null) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.6f)
                )
            },
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (isPasswordVisible) EyeIcon else EyeOffIcon,
                        contentDescription = "Toggle Password Visibility",
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                }
            },
            isError = passwordError != null,
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onLoginClick()
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color(0xFF3498DB),
                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                focusedBorderColor = Color(0xFF3498DB),
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                cursorColor = Color(0xFF3498DB)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = passwordError != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(
                text = passwordError ?: "",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }

        // --- Real-time Password Strength Indicator ---
        AnimatedVisibility(
            visible = password.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Password Strength: ${passwordStrength.label}",
                        fontSize = 12.sp,
                        color = passwordStrength.color,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { passwordStrength.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = passwordStrength.color,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Forgot Password Link ---
        Text(
            text = "Forgot Password?",
            color = Color(0xFF3498DB),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.End)
                .clickable { /* Handle Forgot Password */ }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // --- Submit Button ---
        Button(
            onClick = onLoginClick,
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF3498DB),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF3498DB).copy(alpha = 0.5f),
                disabledContentColor = Color.White.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )
            } else {
                Text(
                    text = "Sign In",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Social Login Section ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.15f)
            )
            Text(
                text = "OR CONTINUE WITH",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.15f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SocialButton(
                text = "Google",
                iconText = "G",
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            SocialButton(
                text = "Apple",
                iconText = "",
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SocialButton(
    text: String,
    iconText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color.White
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
        contentPadding = PaddingValues(vertical = 12.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = iconText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
