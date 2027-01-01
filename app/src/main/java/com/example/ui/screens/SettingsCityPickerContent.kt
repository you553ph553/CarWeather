package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SavedCity
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherSnapshot
import com.example.data.repository.WeatherFormatters
import com.example.ui.components.PixelWeatherIcon
import com.example.ui.theme.OutfitFontFamily

/**
 * Inline city picker rendered inside the unified Android Auto Settings card
 * so choosing, searching, adding, or deleting cities stays inside one consistent panel.
 */
@Composable
fun SettingsCityPickerContent(
    savedCities: List<SavedCity>,
    selectedCityId: String,
    snapshots: Map<String, WeatherSnapshot>,
    tempUnit: TemperatureUnit,
    searchQuery: String,
    searchResults: List<SavedCity>,
    isSearching: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    rowIconTint: Color,
    dividerColor: Color,
    accentBg: Color,
    accentInk: Color,
    surfaceItemBg: Color,
    selectedItemBg: Color,
    onSearchQueryChange: (String) -> Unit,
    onSelectCity: (SavedCity) -> Unit,
    onAddCity: (SavedCity) -> Unit,
    onRemoveCity: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Rechercher une ville…",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = OutfitFontFamily),
                    color = secondaryInk
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = rowIconTint,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Effacer",
                            tint = rowIconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = OutfitFontFamily),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = surfaceItemBg,
                unfocusedContainerColor = surfaceItemBg,
                focusedBorderColor = accentBg,
                unfocusedBorderColor = dividerColor,
                focusedTextColor = primaryInk,
                unfocusedTextColor = primaryInk,
                cursorColor = accentBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("city_search_input")
        )

        if (searchQuery.trim().length >= 2) {
            when {
                isSearching -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = accentBg, strokeWidth = 2.5.dp)
                    }
                }
                searchResults.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucune ville trouvée",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = OutfitFontFamily),
                            color = secondaryInk
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(searchResults, key = { it.id }) { city ->
                            val alreadySaved = savedCities.any { it.id == city.id }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onAddCity(city) }
                                    .testTag("search_result_${city.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = surfaceItemBg
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = city.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = primaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val regionText = listOfNotNull(
                                            city.region.takeIf { it.isNotBlank() },
                                            city.country.takeIf { it.isNotBlank() }
                                        ).joinToString(", ")
                                        if (regionText.isNotBlank()) {
                                            Text(
                                                text = regionText,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                                color = secondaryInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                if (alreadySaved) dividerColor else accentBg,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (alreadySaved) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = if (alreadySaved) "Ajoutée" else "Ajouter",
                                            tint = if (alreadySaved) primaryInk else accentInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(savedCities, key = { it.id }) { city ->
                    val snap = snapshots[city.id]
                    val isSelected = city.id == selectedCityId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCity(city) }
                            .testTag("saved_city_card_${city.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) selectedItemBg else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (snap != null) {
                                PixelWeatherIcon(
                                    visualType = snap.condition.visualType,
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = accentBg,
                                    strokeWidth = 2.dp
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            fontSize = 16.sp
                                        ),
                                        color = if (isSelected) accentBg else primaryInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (city.isCurrentLocation) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = "Position GPS",
                                            tint = if (isSelected) accentBg else rowIconTint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (snap != null) {
                                        "${snap.condition.labelFr} • ${WeatherFormatters.formatTemp(snap.tempMaxTodayC, tempUnit)}/${WeatherFormatters.formatTemp(snap.tempMinTodayC, tempUnit)}"
                                    } else {
                                        city.country.ifBlank { "Chargement…" }
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = OutfitFontFamily),
                                    color = secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (snap != null) {
                                Text(
                                    text = WeatherFormatters.formatTemp(snap.currentTempC, tempUnit),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = if (isSelected) accentBg else primaryInk
                                )
                            }

                            if (savedCities.size > 1) {
                                IconButton(
                                    onClick = { onRemoveCity(city.id) },
                                    modifier = Modifier.testTag("delete_city_${city.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Supprimer cette ville",
                                        tint = secondaryInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = dividerColor.copy(alpha = 0.55f),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}
