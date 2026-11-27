package com.example.ui.components

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.SupporterMessageEntity
import com.example.model.PaymentMethod
import com.example.model.SupportTier
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GoldSponsor
import com.example.ui.theme.InstaPayMint
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianOutlineSubtle
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.OrangeCashContainer
import com.example.ui.theme.OrangeCashOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VodafoneCrimson

@Composable
fun SupportSection(
    tiers: List<SupportTier>,
    selectedTierAmount: Int,
    isCustomAmountSelected: Boolean,
    customAmountInput: String,
    activeSupportAmountEgp: Int,
    isQrZoomed: Boolean,
    supporterNameInput: String,
    supporterMessageInput: String,
    supporterFormError: String?,
    supporterMessages: List<SupporterMessageEntity>,
    onSelectTier: (Int) -> Unit,
    onSelectCustomMode: () -> Unit,
    onCustomAmountChange: (String) -> Unit,
    onSetQrZoomed: (Boolean) -> Unit,
    onSupporterNameChange: (String) -> Unit,
    onSupporterMessageChange: (String) -> Unit,
    onSubmitSupporterMessage: () -> Unit,
    onDeleteSupporterMessage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HubSectionHeader(
            eyebrow = "Support & Donations",
            title = "Fuel the Channel",
            subtitle = "Pick a tier from 5 EGP to 100 EGP or enter a custom amount, scan the Orange Cash QR code, and drop your shoutout.",
            accentColor = OrangeCashOrange,
            badgeText = "5 – 100 EGP",
        )

        // Responsive Support Tier Cards Grid
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 600.dp) 4 else 2
            val chunkedTiers = tiers.chunked(columns)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                chunkedTiers.forEach { rowTiers ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowTiers.forEach { tier ->
                            val isSelected = !isCustomAmountSelected && selectedTierAmount == tier.amountEgp
                            SupportTierCard(
                                tier = tier,
                                isSelected = isSelected,
                                onClick = { onSelectTier(tier.amountEgp) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowTiers.size < columns) {
                            repeat(columns - rowTiers.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Custom Amount Selector & Input Card
        CustomAmountCard(
            isSelected = isCustomAmountSelected,
            customAmountInput = customAmountInput,
            onSelectCustomMode = onSelectCustomMode,
            onCustomAmountChange = onCustomAmountChange,
        )

        // Orange Cash QR Code Transfer Box (No Phone Numbers Displayed)
        OrangeCashQrBox(
            activeAmountEgp = activeSupportAmountEgp,
            onEnlargeClick = { onSetQrZoomed(true) },
        )

        // Supporter Name & Message Form
        SupporterMessageFormCard(
            activeAmountEgp = activeSupportAmountEgp,
            nameInput = supporterNameInput,
            messageInput = supporterMessageInput,
            errorText = supporterFormError,
            onNameChange = onSupporterNameChange,
            onMessageChange = onSupporterMessageChange,
            onSubmit = onSubmitSupporterMessage,
        )

        // Supporter Shoutout Wall
        SupporterWallSection(
            messages = supporterMessages,
            onDeleteMessage = onDeleteSupporterMessage,
        )
    }

    if (isQrZoomed) {
        OrangeCashQrZoomDialog(
            activeAmountEgp = activeSupportAmountEgp,
            onDismiss = { onSetQrZoomed(false) },
        )
    }
}

@Composable
private fun SupportTierCard(
    tier: SupportTier,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (tier.amountEgp) {
        100 -> GoldSponsor
        50 -> OrangeCashOrange
        15 -> InstaPayMint
        else -> ElectricCyan
    }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accent else ObsidianOutline,
        animationSpec = spring(),
        label = "tierBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) accent.copy(alpha = 0.14f) else ObsidianSurface,
        animationSpec = spring(),
        label = "tierBg",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("support_tier_${tier.amountEgp}_egp"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${tier.amountEgp} EGP",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (isSelected) accent else TextPrimary,
                )
                if (tier.badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.2f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tier.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                    }
                } else if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = ObsidianBg,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            Text(
                text = tier.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = tier.perk,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CustomAmountCard(
    isSelected: Boolean,
    customAmountInput: String,
    onSelectCustomMode: () -> Unit,
    onCustomAmountChange: (String) -> Unit,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) OrangeCashOrange else ObsidianOutline,
        label = "customBorder",
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) OrangeCashOrange.copy(alpha = 0.08f) else ObsidianSurface,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectCustomMode)
            .testTag("support_custom_amount_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) OrangeCashOrange.copy(alpha = 0.18f) else ObsidianSurfaceHigh
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = if (isSelected) OrangeCashOrange else TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Custom Amount",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Send any amount (5 EGP or more)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) OrangeCashOrange else ObsidianSurfaceHigh)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isSelected) "Active" else "Choose",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) ObsidianBg else TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            AnimatedVisibility(visible = isSelected) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customAmountInput,
                        onValueChange = onCustomAmountChange,
                        label = { Text("Enter custom amount (EGP)") },
                        placeholder = { Text("e.g. 25, 75, 200") },
                        suffix = {
                            Text(
                                text = "EGP",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = OrangeCashOrange,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeCashOrange,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedContainerColor = ObsidianSurfaceHigh,
                            unfocusedContainerColor = ObsidianSurfaceHigh,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = OrangeCashOrange,
                            unfocusedLabelColor = TextSecondary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_egp_input"),
                    )
                }
            }
        }
    }
}

@Composable
private fun OrangeCashQrBox(
    activeAmountEgp: Int,
    onEnlargeClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.3.dp, OrangeCashOrange.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("orange_cash_qr_box"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            OrangeCashOrange.copy(alpha = 0.16f),
                            ObsidianSurface,
                        )
                    )
                )
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header Row: Orange Cash Brand + Selected EGP Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrangeCashContainer)
                            .border(1.dp, OrangeCashOrange.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = null,
                            tint = OrangeCashOrange,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Orange Cash",
                            style = MaterialTheme.typography.titleLarge,
                            color = OrangeCashOrange,
                        )
                        Text(
                            text = "Scan QR Code to Support",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(OrangeCashOrange.copy(alpha = 0.18f))
                        .border(1.dp, OrangeCashOrange.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (activeAmountEgp > 0) "$activeAmountEgp EGP" else "Set EGP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = OrangeCashOrange,
                    )
                }
            }

            // Crisp Scannable QR Code Frame
            Surface(
                onClick = onEnlargeClick,
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(2.dp, OrangeCashOrange),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .sizeIn(maxWidth = 240.dp)
                    .fillMaxWidth(0.72f)
                    .aspectRatio(1f)
                    .testTag("orange_cash_qr_image_card"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_orange_cash_qr),
                    contentDescription = stringResource(R.string.orange_cash_qr_desc),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(10.dp)
                        .testTag("orange_cash_qr_image"),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Open Orange Cash app → Scan QR → Enter ${if (activeAmountEgp > 0) "$activeAmountEgp EGP" else "your amount"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )

                OutlinedButton(
                    onClick = onEnlargeClick,
                    border = BorderStroke(1.dp, OrangeCashOrange.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = OrangeCashContainer.copy(alpha = 0.55f),
                        contentColor = OrangeCashOrange,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("enlarge_qr_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Enlarge QR to Scan",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrangeCashQrZoomDialog(
    activeAmountEgp: Int,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.5.dp, OrangeCashOrange),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Orange Cash QR",
                            style = MaterialTheme.typography.titleLarge,
                            color = OrangeCashOrange,
                        )
                        if (activeAmountEgp > 0) {
                            Text(
                                text = "Selected tier: $activeAmountEgp EGP",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close QR preview",
                            tint = TextSecondary,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, OrangeCashOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_orange_cash_qr),
                        contentDescription = stringResource(R.string.orange_cash_qr_desc),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                Text(
                    text = "Point your Orange Cash scanner at this QR code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SupporterMessageFormCard(
    activeAmountEgp: Int,
    nameInput: String,
    messageInput: String,
    errorText: String?,
    onNameChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = OrangeCashOrange,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = "Leave a Supporter Message",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Sent via ${PaymentMethod.ORANGE_CASH.displayName} • ${if (activeAmountEgp > 0) "$activeAmountEgp EGP" else "Enter EGP"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = OrangeCashOrange,
                    )
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = { Text("Your Name or Gamer Tag") },
                placeholder = { Text("e.g. Omar_FPS") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeCashOrange,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedContainerColor = ObsidianSurfaceHigh,
                    unfocusedContainerColor = ObsidianSurfaceHigh,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = OrangeCashOrange,
                    unfocusedLabelColor = TextSecondary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("supporter_name_input"),
            )

            OutlinedTextField(
                value = messageInput,
                onValueChange = onMessageChange,
                label = { Text("Your Message") },
                placeholder = { Text("Keep up the insane PC builds!") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangeCashOrange,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedContainerColor = ObsidianSurfaceHigh,
                    unfocusedContainerColor = ObsidianSurfaceHigh,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = OrangeCashOrange,
                    unfocusedLabelColor = TextSecondary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("supporter_message_input"),
            )

            if (errorText != null) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = VodafoneCrimson,
                )
            }

            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeCashOrange,
                    contentColor = ObsidianBg,
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("send_shoutout_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (activeAmountEgp > 0) {
                        "Post $activeAmountEgp EGP Shoutout"
                    } else {
                        stringResource(R.string.send_shoutout)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun SupporterWallSection(
    messages: List<SupporterMessageEntity>,
    onDeleteMessage: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Recent Supporter Wall",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Text(
                text = "${messages.size} shoutouts",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }

        if (messages.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianOutlineSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(OrangeCashOrange.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = OrangeCashOrange,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Supporter wall is ready",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Scan the Orange Cash QR above and drop your name and message to appear right here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                messages.forEach { entry ->
                    SupporterMessageCard(
                        entry = entry,
                        onDelete = { onDeleteMessage(entry.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SupporterMessageCard(
    entry: SupporterMessageEntity,
    onDelete: () -> Unit,
) {
    val tierColor = when {
        entry.amountEgp >= 100 -> GoldSponsor
        entry.amountEgp >= 50 -> OrangeCashOrange
        entry.amountEgp >= 15 -> InstaPayMint
        else -> ElectricCyan
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutlineSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("supporter_wall_item_${entry.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(tierColor.copy(alpha = 0.18f))
                            .border(1.dp, tierColor.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = entry.supporterName.firstOrNull()?.uppercase() ?: "G",
                            style = MaterialTheme.typography.labelLarge,
                            color = tierColor,
                        )
                    }
                    Column {
                        Text(
                            text = entry.supporterName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${entry.paymentMethod} • ${
                                DateUtils.getRelativeTimeSpanString(
                                    entry.createdAt,
                                    System.currentTimeMillis(),
                                    DateUtils.MINUTE_IN_MILLIS,
                                )
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(tierColor.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${entry.amountEgp} EGP",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = tierColor,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Remove shoutout",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}
