package com.abdala.sleeptight

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Font Families
val Orbitron = FontFamily(Font(R.font.orbitron_variablefont_wght, FontWeight.Bold))
val Rajdhani = FontFamily(Font(R.font.rajdhani_bold, FontWeight.SemiBold))
val Inter = FontFamily(Font(R.font.inter_variablefont_opsz_wght, FontWeight.Normal))
val Audiowide = FontFamily(Font(R.font.audiowide_regular, FontWeight.Normal))

@Composable
fun LockScreen(
    isCharging: Boolean = false,
    batteryLevel: Int = 0,
    isFull: Boolean = false,
    onPinRequested: () -> Unit = {},
    onUnlock: () -> Unit
) {
    var tapCount by remember { mutableStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    var showPinInput by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    var currentTimeString by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }

    val cyanAccent = Color(0xFF00E5FF)
    val purpleAccent = Color(0xFFD500F9)

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalTime.now()
            currentTimeString = now.format(DateTimeFormatter.ofPattern("HH:mm"))
            val secondsUntilNextMinute = 60 - now.second
            delay(secondsUntilNextMinute * 1000L)
        }
    }

    LaunchedEffect(showPinInput) {
        if (showPinInput) {
            onPinRequested()
            delay(500) // Wait for focus to be enabled in service
            focusRequester.requestFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Block all touches from reaching the system status bar
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Consume */ },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(64.dp))

            // Sci-Fi Cool Clock with Orbitron
            SciFiClock(currentTimeString, cyanAccent)

            Spacer(modifier = Modifier.height(16.dp))

            // Battery Percentage Display
            BatteryStatus(batteryLevel, isCharging, isFull, cyanAccent)

            // Center Logo Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (isCharging) {
                    ChargingFireEffect(cyanAccent, purpleAccent, isFull)
                }

                Image(
                    painter = painterResource(id = R.drawable.blackbackground),
                    contentDescription = "Cyber Owl Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.9f)
                )

                // Secret Gesture - Right Eye
                Box(
                    modifier = Modifier
                        .offset(x = 60.dp, y = (-10).dp)
                        .size(100.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val currentTime = System.currentTimeMillis()
                            if (currentTime - lastTapTime < 2000) {
                                tapCount++
                            } else {
                                tapCount = 1
                            }
                            lastTapTime = currentTime

                            if (tapCount >= 5) {
                                showPinInput = true
                                tapCount = 0
                            }
                        }
                )
            }

            // Instructions Text using Inter and Cyan color
            Text(
                text = "It's time to sleep, little brother. You have school tomorrow, so charge the phone for me and go to bed.",
                color = cyanAccent.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = Inter,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth(0.85f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Hidden PIN Area
            AnimatedVisibility(
                visible = showPinInput,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 48.dp)
                ) {
                    Text(
                        text = "TERMINAL SEQUENCE [####]",
                        color = cyanAccent,
                        fontSize = 14.sp,
                        fontFamily = Audiowide,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4-Square PIN Input
                    PinInputField(
                        value = pinValue,
                        isError = isError,
                        focusRequester = focusRequester,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                pinValue = it
                                isError = false
                                if (it.length == 4) {
                                    if (validatePin(it)) {
                                        onUnlock()
                                    } else {
                                        isError = true
                                        pinValue = "" // Reset on error
                                    }
                                }
                            }
                        }
                    )

                    if (isError) {
                        Text(
                            text = "SEQUENCE MISMATCH",
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp),
                            fontFamily = Rajdhani
                        )
                    }
                }
            }
            
            if (!showPinInput) {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun BatteryStatus(level: Int, isCharging: Boolean, isFull: Boolean, accentColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isFull) "SYSTEM FULLY CHARGED" else if (isCharging) "POWERING SYSTEM..." else "BATTERY LEVEL",
            color = if (isFull) Color.Green else accentColor.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontFamily = Rajdhani,
            letterSpacing = 1.sp
        )
        Text(
            text = "$level%",
            color = if (isFull) Color.Green else Color.White,
            fontSize = 32.sp,
            fontFamily = Orbitron,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.shadow(
                elevation = if (isCharging) 10.dp else 0.dp,
                spotColor = if (isFull) Color.Green else accentColor,
                ambientColor = if (isFull) Color.Green else accentColor
            )
        )
    }
}

@Composable
fun SciFiClock(time: String, accentColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "clock_glow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            // Glow effect behind the text
            Text(
                text = time,
                color = accentColor.copy(alpha = 0.2f * alpha),
                fontSize = 64.sp,
                fontFamily = Orbitron,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp,
                modifier = Modifier.offset(y = 2.dp)
            )
            Text(
                text = time,
                color = accentColor,
                fontSize = 60.sp,
                fontFamily = Orbitron,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center
            )
        }
        
        // Technical decorative line
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(4.dp).background(accentColor))
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, accentColor, Color.Transparent)
                        )
                    )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(4.dp).background(accentColor))
        }
    }
}

@Composable
fun ChargingFireEffect(cyanAccent: Color, purpleAccent: Color, isFull: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "charging")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isFull) 800 else 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isFull) 600 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val baseRadius = size.minDimension / 2.2f
                val color1 = if (isFull) Color.Green else cyanAccent
                val color2 = if (isFull) Color(0xFF00FF00) else purpleAccent
                
                rotate(rotation) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, color1.copy(alpha = 0.6f), color1, Color.Transparent)
                        ),
                        radius = baseRadius * pulse,
                        style = Stroke(width = if (isFull) 60f else 40f),
                    )
                }

                rotate(-rotation * 1.5f) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, color2.copy(alpha = 0.4f), color2, Color.Transparent)
                        ),
                        radius = baseRadius * 0.9f * pulse,
                        style = Stroke(width = if (isFull) 30f else 20f),
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color1.copy(alpha = 0.2f * pulse), color2.copy(alpha = 0.1f * pulse), Color.Transparent)
                    ),
                    radius = baseRadius * 1.6f,
                )
            }
    )
}

@Composable
fun PinInputField(
    value: String,
    isError: Boolean,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit
) {
    val cyanAccent = Color(0xFF00E5FF)
    val purpleAccent = Color(0xFFD500F9)
    
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { index ->
                    val char = value.getOrNull(index)
                    val isFocused = value.length == index
                    
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = when {
                                        isError -> listOf(Color.Red, Color.Red)
                                        isFocused || char != null -> listOf(cyanAccent, purpleAccent)
                                        else -> listOf(Color.Black, Color.Black)
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .shadow(
                                elevation = if (isFocused || char != null) 12.dp else 0.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = cyanAccent,
                                spotColor = purpleAccent,
                                clip = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char?.toString() ?: "",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = Rajdhani
                        )
                    }
                }
            }
        }
    )
}

private fun validatePin(enteredPin: String): Boolean {
    val now = LocalTime.now()
    val format24 = now.format(DateTimeFormatter.ofPattern("HHmm")).reversed()
    val format12 = now.format(DateTimeFormatter.ofPattern("hhmm")).reversed()
    return enteredPin == format24 || enteredPin == format12
}
