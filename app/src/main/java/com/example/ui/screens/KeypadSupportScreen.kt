package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Translations
import com.example.ui.theme.*

data class KeypadService(
    val title: String,
    val hindiTitle: String,
    val description: String,
    val icon: ImageVector,
    val actionText: String
)

@Composable
fun KeypadSupportScreen(
    language: AppLanguage,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val services = listOf(
        KeypadService(
            title = "CALL ASSISTANCE",
            hindiTitle = "कॉल सहायता",
            description = "Users and tourists can dial our toll-free line from basic keypad phones to receive real-time destination, weather, and guide connection.",
            icon = Icons.Default.Call,
            actionText = "Toll-Free: +91 XXXXX XXXXX"
        ),
        KeypadService(
            title = "SMS ASSISTANCE",
            hindiTitle = "एसएमएस सहायता",
            description = "Send a simple text like 'GUIDE PATRATU' or 'STAY BETLA' to receive instant local service provider listings and rates via SMS.",
            icon = Icons.Default.Sms,
            actionText = "SMS to: +91 XXXXX XXXXX"
        ),
        KeypadService(
            title = "MISSED CALL SERVICE",
            hindiTitle = "मिस्ड कॉल सेवा",
            description = "Give a simple missed call from any keypad mobile phone and receive an automated callback in Hindi or regional languages with tourism help.",
            icon = Icons.Default.PhoneCallback,
            actionText = "Missed Call: +91 XXXXX XXXXX"
        ),
        KeypadService(
            title = "VOICE ASSISTANCE (IVR)",
            hindiTitle = "वॉइस इंटरैक्टिव सहायता",
            description = "Multi-lingual interactive voice response system supporting Santhali, Mundari, Ho, Kurmali, and Hindi for seamless rural navigation.",
            icon = Icons.Default.RecordVoiceOver,
            actionText = "IVR Line: +91 XXXXX XXXXX"
        ),
        KeypadService(
            title = "LOCAL REPRESENTATIVE (Eco-Mitra)",
            hindiTitle = "स्थानीय प्रतिनिधि (इको-मित्र)",
            description = "Contact or visit a designated village Eco-Mitra representative equipped with an EcoConnect tablet at major tourist junctions.",
            icon = Icons.Default.ContactPhone,
            actionText = "Helpline: +91 XXXXX XXXXX"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("keypad_support_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = Translations.get("offline_support_title", language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Bridging the digital divide for rural tourism",
                        style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen800)
                    )
                }
            }
        }

        // Mission Statement Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen800),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ForestGreen100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CellTower,
                                contentDescription = null,
                                tint = ForestGreen800,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Universal Access Promise",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Many rural guides, tribal homestay hosts, and village drivers in Jharkhand do not own smartphones or have 4G access. EcoConnect is engineered with dedicated keypad phone & telecom channels so every community member can earn from eco-tourism.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = CreamBackground,
                            lineHeight = 22.sp
                        )
                    )
                }
            }
        }

        // Mandatory "Coming Soon & Requires Telecom Integration" Notice
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LowDataBadgeBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, LowDataBadgeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EarthBrown800
                        ) {
                            Text(
                                text = "COMING SOON",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Telecom Integration in Progress",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EarthBrown800
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Real deployment requires backend telecom gateway and SMS aggregator integration. Numbers shown below are placeholders.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextPrimary,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }

        // List of 5 Proposed Keypad Support Channels
        items(services) { service ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ForestGreen100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = service.icon,
                                contentDescription = null,
                                tint = ForestGreen800,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (language == AppLanguage.HINDI) service.hindiTitle else service.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = service.actionText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ForestGreen800,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = service.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }
    }
}
