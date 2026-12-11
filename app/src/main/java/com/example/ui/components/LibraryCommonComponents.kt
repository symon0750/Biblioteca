package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LibraryDate
import com.example.domain.RoomSlotItem
import com.example.domain.SlotStatus
import com.example.ui.theme.BibliotecaThemeExtras

@Composable
fun BibliotecaTopHeader(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extras = BibliotecaThemeExtras.colors
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = extras.headerBackground,
    contentColor = extras.headerContent,
    shadowElevation = 2.dp,
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      Text(
        text = stringResource(R.string.header_title_biblioteca),
        style = MaterialTheme.typography.titleLarge,
        color = extras.headerContent,
        modifier = Modifier.align(Alignment.Center),
      )
      IconButton(
        onClick = onToggleTheme,
        modifier =
          Modifier.align(Alignment.CenterEnd)
            .size(48.dp)
            .testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector =
            if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
          contentDescription =
            stringResource(
              if (isDarkTheme) {
                R.string.action_toggle_theme_light
              } else {
                R.string.action_toggle_theme_dark
              }
            ),
          tint = extras.headerContent,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  trailingContent: @Composable (() -> Unit)? = null,
) {
  val extras = BibliotecaThemeExtras.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f, fill = false),
    ) {
      Icon(
        imageVector = Icons.Filled.Star,
        contentDescription = null,
        tint = extras.statusReserved,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailingContent != null) {
      Spacer(modifier = Modifier.width(8.dp))
      trailingContent()
    }
  }
}

@Composable
fun slotStatusColor(status: SlotStatus): Color {
  val extras = BibliotecaThemeExtras.colors
  return when (status) {
    SlotStatus.FREE -> extras.statusFree
    SlotStatus.RESERVED -> extras.statusReserved
    SlotStatus.OCCUPIED -> extras.statusOccupied
  }
}

@Composable
fun StatusDotAndText(
  status: SlotStatus,
  modifier: Modifier = Modifier,
) {
  val dotColor = slotStatusColor(status)
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = status.labelPtBr,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = dotColor,
      maxLines = 1,
    )
  }
}

@Composable
fun DateBannerCard(
  date: LibraryDate,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  onClick: (() -> Unit)? = null,
  testTag: String = "date_banner",
) {
  val extras = BibliotecaThemeExtras.colors
  val baseModifier =
    modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(14.dp))
      .then(
        if (onClick != null) {
          Modifier.clickable(onClick = onClick)
        } else {
          Modifier
        }
      )
      .testTag(testTag)

  Surface(
    modifier = baseModifier,
    color = extras.dateBannerBackground,
    contentColor = extras.dateBannerContent,
    shape = RoundedCornerShape(14.dp),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.CalendarMonth,
          contentDescription = stringResource(R.string.action_select_date),
          tint = extras.dateBannerContent,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = date.toDisplayString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = extras.dateBannerContent,
          )
          if (subtitle != null) {
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelMedium,
              color = extras.dateBannerContent.copy(alpha = 0.85f),
            )
          }
        }
      }
      if (onClick != null) {
        Text(
          text = stringResource(R.string.action_select_date),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = extras.dateBannerContent,
        )
      }
    }
  }
}

@Composable
fun SlotGrid(
  slots: List<RoomSlotItem>,
  selectedStartHour: Int?,
  onSlotClick: (RoomSlotItem) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    slots.chunked(2).forEach { rowSlots ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowSlots.forEach { item ->
          SlotOptionCard(
            slotItem = item,
            isSelected = selectedStartHour == item.slot.startHour,
            onClick = { onSlotClick(item) },
            modifier =
              Modifier.weight(1f).testTag("${tagPrefix}_${item.slot.startHour}"),
          )
        }
        if (rowSlots.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun SlotOptionCard(
  slotItem: RoomSlotItem,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extras = BibliotecaThemeExtras.colors
  val statusColor = slotStatusColor(slotItem.status)
  val containerColor =
    when {
      isSelected -> extras.statusFree.copy(alpha = 0.14f)
      slotItem.isOwnedByCurrentReschedule ->
        extras.statusReserved.copy(alpha = 0.14f)
      else -> MaterialTheme.colorScheme.surface
    }
  val borderColor =
    when {
      isSelected -> extras.statusFree
      slotItem.isOwnedByCurrentReschedule -> extras.statusReserved
      else -> MaterialTheme.colorScheme.outline
    }

  Surface(
    modifier =
      modifier
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    tonalElevation = if (isSelected) 2.dp else 0.dp,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(11.dp).clip(CircleShape).background(statusColor)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = slotItem.slot.label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = slotItem.status.labelPtBr,
          style = MaterialTheme.typography.labelMedium,
          color = statusColor,
        )
      }
    }
  }
}

@Composable
fun StatusLegendRow(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    StatusDotAndText(status = SlotStatus.FREE)
    StatusDotAndText(status = SlotStatus.RESERVED)
    StatusDotAndText(status = SlotStatus.OCCUPIED)
  }
}
