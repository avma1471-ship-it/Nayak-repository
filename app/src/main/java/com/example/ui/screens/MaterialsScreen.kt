package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.LabMaterial
import com.example.model.MaterialCategory
import com.example.model.VesselType

@Composable
fun MaterialsScreen(
    allMaterials: List<LabMaterial>,
    activeVessel: VesselType,
    searchQuery: String,
    selectedCategory: MaterialCategory?,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (MaterialCategory?) -> Unit,
    onActivateMaterial: (LabMaterial) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(allMaterials, searchQuery, selectedCategory) {
        allMaterials.filter { mat ->
            val catOk = selectedCategory == null || mat.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                mat.name.contains(searchQuery, ignoreCase = true) ||
                mat.materialSpec.contains(searchQuery, ignoreCase = true) ||
                mat.purpose.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column {
            Text(
                text = "Materials & Apparatus",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "${allMaterials.size} glassware vessels, burners, probes & handling tools",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search glassware, burner, probes, crucible...") },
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
                .testTag("material_search_field")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("All (${allMaterials.size})") }
                )
            }
            items(MaterialCategory.entries) { cat ->
                val count = allMaterials.count { it.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                    label = { Text("${cat.label} ($count)") }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filtered, key = { it.id }) { mat ->
                val isCurrentlyEquipped = mat.vesselType != null && mat.vesselType == activeVessel
                MaterialCard(
                    material = mat,
                    isEquipped = isCurrentlyEquipped,
                    onActivate = { onActivateMaterial(mat) }
                )
            }
        }
    }
}

@Composable
private fun MaterialCard(
    material: LabMaterial,
    isEquipped: Boolean,
    onActivate: () -> Unit
) {
    val icon: ImageVector = when (material.category) {
        MaterialCategory.GLASSWARE -> Icons.Default.Science
        MaterialCategory.PORCELAIN -> Icons.Default.Whatshot
        MaterialCategory.HEATING_COOLING -> Icons.Default.LocalFireDepartment
        MaterialCategory.MEASURING -> Icons.Default.Speed
        MaterialCategory.TOOLS -> Icons.Default.Build
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_card_${material.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = material.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${material.materialSpec} • ${material.capacityOrRange}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Text(
                text = material.purpose,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = material.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                when {
                    isEquipped -> {
                        OutlinedButton(
                            onClick = onActivate,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Equipped on Bench")
                        }
                    }
                    material.vesselType != null -> {
                        Button(
                            onClick = onActivate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("equip_${material.id}")
                        ) {
                            Text("Switch Vessel")
                        }
                    }
                    material.toolAction != null -> {
                        Button(
                            onClick = onActivate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("activate_${material.id}")
                        ) {
                            Text("Use on Bench")
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = onActivate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("inspect_${material.id}")
                        ) {
                            Text("Open Bench")
                        }
                    }
                }
            }
        }
    }
}
