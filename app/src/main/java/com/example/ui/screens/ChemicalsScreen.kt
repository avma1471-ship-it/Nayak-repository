package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Chemical
import com.example.model.ChemicalCategory
import com.example.model.HazardType
import com.example.ui.theme.HazardCorrosive
import com.example.ui.theme.HazardFlammable
import com.example.ui.theme.HazardOxidizer
import com.example.ui.theme.HazardReactive
import com.example.ui.theme.HazardSafe
import com.example.ui.theme.HazardToxic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChemicalsScreen(
    allChemicals: List<Chemical>,
    searchQuery: String,
    selectedCategory: ChemicalCategory?,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ChemicalCategory?) -> Unit,
    onAddChemicalToBench: (Chemical, Double?) -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedChemical by remember { mutableStateOf<Chemical?>(null) }

    val filtered = remember(allChemicals, searchQuery, selectedCategory) {
        allChemicals.filter { chem ->
            val catOk = selectedCategory == null || chem.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                chem.name.contains(searchQuery, ignoreCase = true) ||
                chem.formula.contains(searchQuery, ignoreCase = true) ||
                chem.description.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Chemical Stockroom",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${allChemicals.size} reagents, acids, bases, metals & indicators",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search name, formula, or property...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chemical_search_field")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("All (${allChemicals.size})") },
                    modifier = Modifier.testTag("chem_cat_all")
                )
            }
            items(ChemicalCategory.entries) { cat ->
                val count = allChemicals.count { it.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                    label = { Text("${cat.label} ($count)") },
                    modifier = Modifier.testTag("chem_cat_${cat.name}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filtered, key = { it.id }) { chem ->
                ChemicalStockCard(
                    chemical = chem,
                    onInspect = { inspectedChemical = chem },
                    onQuickAdd = { onAddChemicalToBench(chem, null) }
                )
            }
        }
    }

    inspectedChemical?.let { chem ->
        var customDose by remember(chem.id) { mutableDoubleStateOf(chem.defaultPortion) }
        ModalBottomSheet(
            onDismissRequest = { inspectedChemical = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(chem.color)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chem.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${chem.formula} • ${chem.category.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HazardPill(hazard = chem.hazard)
                }

                Text(
                    text = chem.description,
                    style = MaterialTheme.typography.bodyMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PropertyChip("Molar Mass", "${chem.molarMass} g/mol", Modifier.weight(1f))
                    PropertyChip("State", chem.state.label, Modifier.weight(1f))
                    PropertyChip("pH", chem.basePh?.let { "%.1f".format(it) } ?: "N/A", Modifier.weight(0.8f))
                }

                if (chem.flameColor != null && chem.flameDescription != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = chem.flameColor.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = chem.flameColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Flame Test: ${chem.flameDescription}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Column {
                    val amtText = if (customDose % 1.0 == 0.0) customDose.toInt().toString() else "%.1f".format(customDose)
                    Text(
                        text = "Dispense Quantity: $amtText ${chem.unitLabel}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    val maxRange = if (chem.unitLabel == "mL") 50f else 10f
                    val minRange = if (chem.unitLabel == "mL") 1f else 0.2f
                    Slider(
                        value = customDose.toFloat().coerceIn(minRange, maxRange),
                        onValueChange = { customDose = (it * 10).toInt() / 10.0 },
                        valueRange = minRange..maxRange
                    )
                }

                Button(
                    onClick = {
                        onAddChemicalToBench(chem, customDose)
                        inspectedChemical = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("sheet_add_${chem.id}")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add to Active Vessel on Bench")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChemicalStockCard(
    chemical: Chemical,
    onInspect: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Card(
        onClick = onInspect,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chem_card_${chemical.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(chemical.color)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = chemical.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = chemical.formula,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HazardPill(hazard = chemical.hazard)
                    Text(
                        text = "${chemical.state.label} • ${chemical.molarMass} g/mol",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = chemical.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val doseStr = if (chemical.defaultPortion % 1.0 == 0.0) {
                chemical.defaultPortion.toInt().toString()
            } else {
                "%.1f".format(chemical.defaultPortion)
            }
            Button(
                onClick = onQuickAdd,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("add_chem_${chemical.id}")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("$doseStr${chemical.unitLabel}")
            }
        }
    }
}

@Composable
private fun HazardPill(hazard: HazardType) {
    val color = when (hazard) {
        HazardType.SAFE -> HazardSafe
        HazardType.CORROSIVE -> HazardCorrosive
        HazardType.OXIDIZER -> HazardOxidizer
        HazardType.FLAMMABLE -> HazardFlammable
        HazardType.TOXIC -> HazardToxic
        HazardType.WATER_REACTIVE -> HazardReactive
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hazard != HazardType.SAFE) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = hazard.label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PropertyChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge)
        }
    }
}
