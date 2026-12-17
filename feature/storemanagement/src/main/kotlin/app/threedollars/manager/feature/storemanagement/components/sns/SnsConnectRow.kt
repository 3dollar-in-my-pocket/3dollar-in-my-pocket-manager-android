package app.threedollars.manager.feature.storemanagement.components.sns

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.manager.feature.storemanagement.R

@Composable
internal fun SnsDisconnectedRow(
    platform: SnsPlatform,
    enabled: Boolean,
    onConnect: () -> Unit,
    onShowProfessionalGuide: () -> Unit,
) {
    SnsRowContainer(isExpired = false) {
        SnsRowHeader(
            platform = platform,
            title = stringResource(platform.labelRes),
            subtitle = {
                if (platform.requiresProfessionalAccount) {
                    SnsProfessionalRequirement(onInfoClick = onShowProfessionalGuide)
                } else {
                    Text(text = stringResource(R.string.sns_platform_threads_hint), style = SnsLinkTextStyles.rowSubtitle)
                }
            },
        ) {
            SnsFilledButton(
                text = stringResource(R.string.sns_connect),
                color = SnsLinkColors.connectButton,
                enabled = enabled,
                onClick = onConnect,
            )
        }
    }
}

@Composable
internal fun SnsLinkedRow(
    link: SnsLinkDto,
    enabled: Boolean,
    onReconnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val isExpired = link.status == SnsLinkStatus.EXPIRED
    val platformLabel = stringResource(link.platform.labelRes)
    SnsRowContainer(isExpired = isExpired) {
        SnsRowHeader(
            platform = link.platform,
            title = stringResource(R.string.sns_username, link.username),
            subtitle = {
                if (isExpired) {
                    Text(text = stringResource(R.string.sns_expired_status), style = SnsLinkTextStyles.rowExpired)
                } else {
                    SnsConnectedStatus(platformLabel = platformLabel)
                }
            },
        ) {
            if (isExpired) {
                SnsFilledButton(
                    text = stringResource(R.string.sns_reconnect),
                    color = SnsLinkColors.reconnectButton,
                    enabled = enabled,
                    onClick = onReconnect,
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            SnsOutlineButton(
                text = stringResource(R.string.sns_disconnect),
                enabled = enabled,
                onClick = onDisconnect,
            )
        }
        if (isExpired) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SnsLinkColors.expiredBackground, RoundedCornerShape(SnsLinkSpacing.buttonCorner))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                text = stringResource(R.string.sns_expired_guide, platformLabel),
                style = SnsLinkTextStyles.expiredGuide,
            )
        }
    }
}

@Composable
private fun SnsRowContainer(
    isExpired: Boolean,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(SnsLinkSpacing.rowCorner)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape)
            .border(1.dp, if (isExpired) SnsLinkColors.expiredBorder else SnsLinkColors.rowBorder, shape)
            .padding(horizontal = SnsLinkSpacing.rowHorizontalPadding, vertical = SnsLinkSpacing.rowVerticalPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}

@Composable
private fun SnsRowHeader(
    platform: SnsPlatform,
    title: String,
    subtitle: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SnsPlatformIcon(platform = platform)
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, style = SnsLinkTextStyles.rowTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            subtitle()
        }
        Spacer(modifier = Modifier.width(12.dp))
        actions()
    }
}

@Composable
private fun SnsPlatformIcon(platform: SnsPlatform) {
    Box(
        modifier = Modifier
            .size(SnsLinkSpacing.iconSize)
            .clip(CircleShape)
            .background(platform.iconBackground),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            modifier = Modifier.size(SnsLinkSpacing.iconGlyphSize),
            painter = painterResource(platform.iconRes),
            contentDescription = stringResource(platform.labelRes),
        )
    }
}

@Composable
private fun SnsProfessionalRequirement(onInfoClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SnsProfessionalBadge()
        Image(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onInfoClick)
                .padding(4.dp)
                .size(SnsLinkSpacing.infoIconSize),
            painter = painterResource(R.drawable.ic_sns_info),
            contentDescription = stringResource(R.string.sns_professional_info),
        )
    }
}

@Composable
private fun SnsProfessionalBadge() {
    Text(
        modifier = Modifier
            .background(SnsLinkColors.badgeBackground, RoundedCornerShape(SnsLinkSpacing.badgeCorner))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        text = stringResource(R.string.sns_professional_badge),
        style = SnsLinkTextStyles.badge,
    )
}

@Composable
private fun SnsConnectedStatus(platformLabel: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(SnsLinkSpacing.connectedDotSize)
                .background(SnsLinkColors.connectedDot, CircleShape),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = stringResource(R.string.sns_connected_status, platformLabel), style = SnsLinkTextStyles.rowSubtitle)
    }
}

@Composable
private fun SnsFilledButton(
    text: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Text(
        modifier = Modifier
            .clip(RoundedCornerShape(SnsLinkSpacing.buttonCorner))
            .background(color)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        text = text,
        style = SnsLinkTextStyles.filledButton,
    )
}

@Composable
private fun SnsOutlineButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(SnsLinkSpacing.buttonCorner)
    Text(
        modifier = Modifier
            .clip(shape)
            .border(1.dp, SnsLinkColors.outlineButtonBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        text = text,
        style = SnsLinkTextStyles.outlineButton,
    )
}

@Preview(showBackground = true)
@Composable
private fun SnsConnectRowPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SnsDisconnectedRow(platform = SnsPlatform.THREADS, enabled = true, onConnect = {}, onShowProfessionalGuide = {})
        SnsDisconnectedRow(platform = SnsPlatform.INSTAGRAM, enabled = true, onConnect = {}, onShowProfessionalGuide = {})
        SnsLinkedRow(
            link = SnsLinkDto("1", SnsPlatform.THREADS, SnsLinkStatus.CONNECTED, "bungeo.lab", "2026-12-13T14:05:00"),
            enabled = true,
            onReconnect = {},
            onDisconnect = {},
        )
        SnsLinkedRow(
            link = SnsLinkDto("2", SnsPlatform.INSTAGRAM, SnsLinkStatus.EXPIRED, "bungeo_lab", "2026-12-14T09:30:00"),
            enabled = true,
            onReconnect = {},
            onDisconnect = {},
        )
    }
}
