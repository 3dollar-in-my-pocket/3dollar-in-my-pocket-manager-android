package app.threedollars.manager.feature.storemanagement.components.sns

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.manager.feature.storemanagement.R

@Composable
internal fun SnsAccountSection(
    state: SnsLinkState,
    onConnect: (SnsPlatform) -> Unit,
    onShowProfessionalGuide: () -> Unit,
    onDisconnect: (SnsLinkDto) -> Unit,
    addressInput: @Composable () -> Unit,
) {
    val actionsEnabled = !state.isProcessing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = SnsLinkSpacing.sectionTop, start = SnsLinkSpacing.screenHorizontal, end = SnsLinkSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(SnsLinkSpacing.rowGap),
    ) {
        if (state.expiredPlatforms.isNotEmpty()) {
            SnsExpiredBanner(platforms = state.expiredPlatforms)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = stringResource(R.string.sns_section_title), style = SnsLinkTextStyles.sectionTitle)
            Text(text = stringResource(R.string.sns_section_description), style = SnsLinkTextStyles.sectionDescription)
        }
        state.platformGroups.forEach { group ->
            SnsPlatformGroupRows(
                group = group,
                enabled = actionsEnabled,
                onConnect = { onConnect(group.platform) },
                onShowProfessionalGuide = onShowProfessionalGuide,
                onDisconnect = onDisconnect,
            )
        }
    }
    SnsAddressOnlyInput(addressInput = addressInput)
}

@Composable
private fun SnsPlatformGroupRows(
    group: SnsPlatformGroup,
    enabled: Boolean,
    onConnect: () -> Unit,
    onShowProfessionalGuide: () -> Unit,
    onDisconnect: (SnsLinkDto) -> Unit,
) {
    if (group.links.isEmpty()) {
        SnsDisconnectedRow(
            platform = group.platform,
            enabled = enabled,
            onConnect = onConnect,
            onShowProfessionalGuide = onShowProfessionalGuide,
        )
        return
    }
    group.links.forEach { link ->
        SnsLinkedRow(
            link = link,
            enabled = enabled,
            onReconnect = onConnect,
            onDisconnect = { onDisconnect(link) },
        )
    }
}

@Composable
private fun SnsExpiredBanner(platforms: List<SnsPlatform>) {
    val separator = stringResource(R.string.sns_platform_separator)
    val platformNames = platforms.map { stringResource(it.labelRes) }.joinToString(separator)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SnsLinkColors.expiredBackground, RoundedCornerShape(SnsLinkSpacing.bannerCorner))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painter = painterResource(R.drawable.ic_sns_warning), contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.sns_expired_banner, platformNames), style = SnsLinkTextStyles.banner)
    }
}

@Composable
private fun SnsAddressOnlyInput(addressInput: @Composable () -> Unit) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(top = 16.dp, start = SnsLinkSpacing.screenHorizontal, end = SnsLinkSpacing.screenHorizontal)
                .clickable { isExpanded = !isExpanded },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = stringResource(R.string.sns_address_only_toggle), style = SnsLinkTextStyles.toggle)
            Image(
                modifier = Modifier.rotate(if (isExpanded) 0f else 180f),
                painter = painterResource(R.drawable.ic_sns_chevron_up),
                contentDescription = null,
            )
        }
        if (isExpanded) {
            addressInput()
            Text(
                modifier = Modifier.padding(top = 6.dp, start = SnsLinkSpacing.screenHorizontal, end = SnsLinkSpacing.screenHorizontal),
                text = stringResource(R.string.sns_address_only_guide),
                style = SnsLinkTextStyles.addressGuide,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SnsAccountSectionPreview() {
    SnsAccountSection(
        state = SnsLinkState(
            storeId = "store",
            isLoaded = true,
            links = listOf(
                SnsLinkDto("1", SnsPlatform.THREADS, SnsLinkStatus.CONNECTED, "bungeo.lab", "2026-12-13T14:05:00"),
                SnsLinkDto("2", SnsPlatform.INSTAGRAM, SnsLinkStatus.EXPIRED, "bungeo_lab", "2026-12-14T09:30:00"),
            ),
        ),
        onConnect = {},
        onShowProfessionalGuide = {},
        onDisconnect = {},
        addressInput = {},
    )
}
