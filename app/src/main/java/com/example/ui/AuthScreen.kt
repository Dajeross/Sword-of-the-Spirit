package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.LocalProgressStore
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.VoidBlack

private val ShellBodyTop = Color(0xFF2B2E3D)
private val ShellBodyBottom = Color(0xFF1C1F2B)
private val BezelDark = Color(0xFF10131C)
private val BerryButton = Color(0xFFA81E5A)

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onPlayOffline: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isPlaceholderConfig = remember(context) {
        LocalProgressStore.isPlaceholderFirebaseConfig(context)
    }

    var isLoading by remember { mutableStateOf(!isPlaceholderConfig) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isPlaceholderConfig) {
        if (isPlaceholderConfig) return@LaunchedEffect
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isLoading = false
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShellBodyTop, ShellBodyBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Game Boy Screen Bezel housing Title & Sign-In
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 42.dp
                ),
                color = BezelDark,
                border = BorderStroke(2.dp, Color(0xFF3E435A))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bezel Header with Battery LED
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonEmber)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BATTERY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                        }
                        Text(
                            text = "DOT MATRIX WITH STEREO SOUND",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedLavender.copy(alpha = 0.75f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Inner LCD Viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(2.dp, TwilightBorder, RoundedCornerShape(8.dp))
                            .background(VoidBlack)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_title_backdrop_1797259678671),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                            alpha = 0.42f
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            VoidBlack.copy(alpha = 0.55f),
                                            VoidBlack.copy(alpha = 0.85f),
                                            VoidBlack.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(118.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(2.dp, SpiritCyan.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                    .background(Color(0xFF131127)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_spirit_blade_fg_1797259663109),
                                    contentDescription = "Hooded Hero with Sword of the Spirit",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SacredGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.game_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredGold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.game_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = SpiritCyan,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (isPlaceholderConfig) {
                                    "Offline build detected. Progress will be saved locally on this device."
                                } else {
                                    stringResource(R.string.sign_in_prompt)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isPlaceholderConfig) SacredGold else MutedLavender,
                                textAlign = TextAlign.Center
                            )

                            if (!isPlaceholderConfig && errorMessage != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonEmber,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            if (isPlaceholderConfig) {
                                Button(
                                    onClick = onPlayOffline,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldVitality,
                                        contentColor = VoidBlack
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("play_offline_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.play_offline),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        errorMessage = null
                                        isLoading = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isLoading = false
                                                onAuthSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isLoading = false
                                                errorMessage = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = {
                                                isLoading = false
                                                errorMessage = "Sign-in was cancelled or no Google account/SHA-1 match was found on this device."
                                            }
                                        )
                                    },
                                    enabled = !isLoading,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SpiritCyan,
                                        contentColor = VoidBlack
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("google_sign_in_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = VoidBlack,
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.sign_in_google),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SPIRIT BOY  COLOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpiritCyan.copy(alpha = 0.78f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Lower Handheld Console Branding & Decorative Hardware Deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Decorative D-pad silhouette
                    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ObsidianSurface)
                                .border(1.5.dp, TwilightBorder, RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(68.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ObsidianSurface)
                                .border(1.5.dp, TwilightBorder, RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(BezelDark)
                        )
                    }

                    Text(
                        text = "DMG-SPIRIT-01",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedLavender.copy(alpha = 0.6f)
                    )

                    // Decorative angled B / A buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 18.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BerryButton.copy(alpha = 0.75f))
                                .border(1.5.dp, Color(0xFFDF4D8B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("B", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .padding(bottom = 18.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BerryButton.copy(alpha = 0.75f))
                                .border(1.5.dp, Color(0xFFDF4D8B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom speaker slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(width = 76.dp, height = 28.dp)
                            .rotate(-25f)
                    ) {
                        for (i in 0..4) {
                            val x = 10f + i * 14f
                            drawLine(
                                color = Color(0xFF0A0C12),
                                start = Offset(x, 2f),
                                end = Offset(x, size.height - 2f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}
