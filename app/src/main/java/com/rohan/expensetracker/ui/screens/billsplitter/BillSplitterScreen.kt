package com.rohan.expensetracker.ui.screens.billsplitter

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.NumberFormat

data class BillItem(
    val name: String,
    val amount: Double,
    val assignedTo: List<String> // empty = split among everyone
)

data class Person(val name: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillSplitterScreen(
    onNavigateBack: () -> Unit
) {
    var people by remember { mutableStateOf(listOf<Person>()) }
    var items by remember { mutableStateOf(listOf<BillItem>()) }
    var showAddPersonDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    val formatter = NumberFormat.getCurrencyInstance()
    val totalBill = items.sumOf { it.amount }

    // Calculate per-person totals
    val perPersonTotals = remember(items, people) {
        val totals = mutableMapOf<String, Double>()
        people.forEach { totals[it.name] = 0.0 }
        items.forEach { item ->
            val assignees = if (item.assignedTo.isEmpty()) people.map { it.name } else item.assignedTo
            if (assignees.isNotEmpty()) {
                val share = item.amount / assignees.size
                assignees.forEach { name -> totals[name] = (totals[name] ?: 0.0) + share }
            }
        }
        totals
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bill Splitter", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Bill", fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatter.format(totalBill), fontSize = 36.sp,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (people.isNotEmpty()) {
                            Text("Split among ${people.size} people", fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // People section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("People", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    FilledTonalIconButton(onClick = { showAddPersonDialog = true }) {
                        Icon(Icons.Default.PersonAdd, "Add Person", modifier = Modifier.size(20.dp))
                    }
                }
            }

            if (people.isEmpty()) {
                item {
                    Text("Add people to split the bill with",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            items(people) { person ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(person.name.first().uppercase(), fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(person.name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text(formatter.format(perPersonTotals[person.name] ?: 0.0),
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        IconButton(onClick = {
                            people = people.filter { it.name != person.name }
                        }) {
                            Icon(Icons.Default.Delete, "Remove",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            // Items section
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Items", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    FilledTonalIconButton(onClick = { showAddItemDialog = true }) {
                        Icon(Icons.Default.Add, "Add Item", modifier = Modifier.size(20.dp))
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    Text("Add items to split",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            items(items) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth().animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Medium)
                            Text(
                                if (item.assignedTo.isEmpty()) "Split equally"
                                else "Split: ${item.assignedTo.joinToString(", ")}",
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(formatter.format(item.amount), fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            items = items.filter { it !== item }
                        }) {
                            Icon(Icons.Default.Delete, "Remove",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddPersonDialog) {
        var name by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddPersonDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Add Person", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Name") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddPersonDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    people = people + Person(name.trim())
                                    showAddPersonDialog = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Add") }
                    }
                }
            }
        }
    }

    if (showAddItemDialog) {
        var itemName by remember { mutableStateOf("") }
        var itemAmount by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showAddItemDialog = false }) {
            Card(shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Add Item", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = itemName, onValueChange = { itemName = it },
                        label = { Text("Item Name") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = itemAmount, onValueChange = { itemAmount = it },
                        label = { Text("Amount") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddItemDialog = false }) { Text("Cancel") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val a = itemAmount.toDoubleOrNull() ?: return@Button
                                if (itemName.isNotBlank() && a > 0) {
                                    items = items + BillItem(itemName.trim(), a, emptyList())
                                    showAddItemDialog = false
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Add") }
                    }
                }
            }
        }
    }
}
