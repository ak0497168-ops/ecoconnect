package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.CommunityCard
import com.example.ui.theme.*

@Composable
fun CommunityScreen(
    uiState: EcoConnectUiState,
    onBackClick: () -> Unit,
    onNavigateRegisterPartner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = uiState.language
    var selectedType by remember { mutableStateOf<ProviderType?>(null) }
    var showContactDialog by remember { mutableStateOf<CommunityProvider?>(null) }

    val filteredProviders = remember(selectedType) {
        if (selectedType == null) CommunityData.providers
        else CommunityData.providers.filter { it.type == selectedType }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("community_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = Translations.get("support_communities", language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Grassroots eco-tourism providers in Jharkhand",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ForestGreen800,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Hero Community Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(listOf(ForestGreen800, EarthBrown700))
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = "Empowering Tribal & Rural Livelihoods",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Translations.get("communities_desc", language),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CreamBackground,
                            lineHeight = 18.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onNavigateRegisterPartner,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmGold,
                            contentColor = ForestGreen900
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("become_partner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = Translations.get("become_partner", language),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Category Filter Tabs
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isAll = selectedType == null
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isAll) ForestGreen800 else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isAll) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedType = null }
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "सभी सेवाएँ" else "All Services",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isAll) FontWeight.Bold else FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                items(ProviderType.values().filter { it != ProviderType.GUIDE }) { type ->
                    val isSelected = selectedType == type
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ForestGreen800 else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedType = type }
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) type.hindiLabel else type.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Providers list
        items(filteredProviders) { provider ->
            CommunityCard(
                provider = provider,
                language = language,
                onContactClick = { showContactDialog = provider }
            )
        }
    }

    // Contact Dialog
    if (showContactDialog != null) {
        val provider = showContactDialog!!
        AlertDialog(
            onDismissRequest = { showContactDialog = null },
            title = {
                Text(
                    text = "Contact ${provider.name}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Connect with this grassroots partner located in ${provider.village}, ${provider.district}.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CreamSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Contact: ${provider.contactPlaceholder}",
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen800
                            )
                            Text(
                                text = "Offering: ${provider.offering}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showContactDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
