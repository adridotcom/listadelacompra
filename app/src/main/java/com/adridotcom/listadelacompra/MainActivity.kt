package com.adridotcom.listadelacompra

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private val NavyColorScheme = darkColorScheme(
    primary = Color(0xFF9DB9EC),
    onPrimary = Color(0xFF14233A),
    primaryContainer = Color(0xFF111E36),
    onPrimaryContainer = Color(0xFFDCE8FF),
    inversePrimary = Color(0xFF5878B4),
    secondary = Color(0xFFB4C7E4),
    onSecondary = Color(0xFF1F2D43),
    secondaryContainer = Color(0xFF314562),
    onSecondaryContainer = Color(0xFFDBE6F7),
    tertiary = Color(0xFFB3CEE8),
    onTertiary = Color(0xFF1C2C40),
    tertiaryContainer = Color(0xFF324B68),
    onTertiaryContainer = Color(0xFFDDEBFF),
    background = Color(0xFF101010),
    onBackground = Color(0xFFE1E8F3),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE1E8F3),
    surfaceVariant = Color(0xFF27364C),
    onSurfaceVariant = Color(0xFFBFCDDF),
    inverseSurface = Color(0xFFE1E8F3),
    inverseOnSurface = Color(0xFF222222),
    outline = Color(0xFF8798B1),
    outlineVariant = Color(0xFF3D4D65),
    surfaceTint = Color(0xFF9DB9EC),
    surfaceBright = Color(0xFF383838),
    surfaceDim = Color(0xFF101010),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF262626),
    surfaceContainerHighest = Color(0xFF303030),
    surfaceContainerLow = Color(0xFF171717),
    surfaceContainerLowest = Color(0xFF0A0A0A)
)

private data class FoodItem(
    val id: String,
    val name: String,
    val toBuy: Boolean = true
)

private fun isDuplicateFoodName(
    name: String,
    items: List<FoodItem>,
    excludingId: String? = null
): Boolean {
    val normalizedName = name.trim()
    return normalizedName.isNotEmpty() && items.any { item ->
        item.id != excludingId && item.name.trim().equals(normalizedName, ignoreCase = true)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedItems = ShoppingStorage.load(this)

        setContent {
            val items = remember {
                mutableStateListOf<FoodItem>().apply { addAll(savedItems) }
            }

            MaterialTheme(colorScheme = NavyColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShoppingListScreen(
                        items = items.toList(),
                        onAdd = { name ->
                            items.add(FoodItem(id = java.util.UUID.randomUUID().toString(), name = name))
                            ShoppingStorage.save(this, items)
                        },
                        onToggle = { id ->
                            val index = items.indexOfFirst { it.id == id }
                            if (index >= 0) {
                                items[index] = items[index].copy(toBuy = !items[index].toBuy)
                                ShoppingStorage.save(this, items)
                            }
                        },
                        onRename = { id, name ->
                            val index = items.indexOfFirst { it.id == id }
                            if (index >= 0) {
                                items[index] = items[index].copy(name = name)
                                ShoppingStorage.save(this, items)
                            }
                        },
                        onDelete = { id ->
                            items.removeAll { it.id == id }
                            ShoppingStorage.save(this, items)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingListScreen(
    items: List<FoodItem>,
    onAdd: (String) -> Unit,
    onToggle: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val input = remember { mutableStateOf("") }
    val editingItem = remember { mutableStateOf<FoodItem?>(null) }
    val duplicateInput = isDuplicateFoodName(input.value, items)

    Scaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input.value,
                    onValueChange = { input.value = it },
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(R.string.new_food_label)) },
                    isError = duplicateInput,
                    supportingText = {
                        if (duplicateInput) {
                            Text(stringResource(R.string.duplicate_food))
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val name = input.value.trim()
                            if (name.isNotEmpty() && !isDuplicateFoodName(name, items)) {
                                onAdd(name)
                                input.value = ""
                            }
                        }
                    )
                )
                Button(
                    onClick = {
                        val name = input.value.trim()
                        if (name.isNotEmpty() && !isDuplicateFoodName(name, items)) {
                            onAdd(name)
                            input.value = ""
                        }
                    },
                    enabled = input.value.isNotBlank() && !duplicateInput
                ) {
                    Text(stringResource(R.string.add_button))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (items.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_list),
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items.sortedByDescending { it.toBuy }, key = { it.id }) { item ->
                        FoodItemRow(
                            item = item,
                            onToggle = { onToggle(item.id) },
                            onEdit = { editingItem.value = item },
                            onDelete = { onDelete(item.id) }
                        )
                    }
                }
            }
        }
    }

    editingItem.value?.let { item ->
        RenameDialog(
            item = item,
            items = items,
            onDismiss = { editingItem.value = null },
            onSave = { name ->
                onRename(item.id, name)
                editingItem.value = null
            }
        )
    }
}

@Composable
private fun FoodItemRow(
    item: FoodItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.toBuy) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.name,
                modifier = Modifier
                    .weight(1f)
                    .toggleable(
                        value = item.toBuy,
                        role = Role.Checkbox,
                        onValueChange = { onToggle() }
                    )
                    .padding(vertical = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                color = if (item.toBuy) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_button),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_button),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RenameDialog(
    item: FoodItem,
    items: List<FoodItem>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val name = remember(item.id) { mutableStateOf(item.name) }
    val duplicateName = isDuplicateFoodName(name.value, items, excludingId = item.id)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_title)) },
        text = {
            OutlinedTextField(
                value = name.value,
                onValueChange = { name.value = it },
                label = { Text(stringResource(R.string.new_food_label)) },
                isError = duplicateName,
                supportingText = {
                    if (duplicateName) {
                        Text(stringResource(R.string.duplicate_food))
                    }
                },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name.value.trim()) },
                enabled = name.value.isNotBlank() && !duplicateName
            ) {
                Text(stringResource(R.string.save_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_button))
            }
        }
    )
}

private object ShoppingStorage {
    private const val PREFERENCES = "shopping_list"
    private const val ITEMS_KEY = "items"

    fun load(context: Context): List<FoodItem> {
        val stored = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(ITEMS_KEY, null) ?: return emptyList()
        val json = JSONArray(stored)
        return List(json.length()) { index ->
            val item = json.getJSONObject(index)
            FoodItem(
                id = item.getString("id"),
                name = item.getString("name"),
                toBuy = item.getBoolean("toBuy")
            )
        }
    }

    fun save(context: Context, items: List<FoodItem>) {
        val json = JSONArray()
        items.forEach { item ->
            json.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("toBuy", item.toBuy)
            )
        }
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(ITEMS_KEY, json.toString())
            .apply()
    }
}
