package com.example.iphoneviiiage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iphoneviiiage.model.PhoneItem
import com.example.iphoneviiiage.ui.theme.VillageGreen
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordSalesScreen(
    phones: List<PhoneItem>,
    onBack: () -> Unit,
    onRecordSale: (phoneId: String, quantity: Int, customer: String) -> Unit
) {
    var selectedPhone by remember { mutableStateOf(phones.firstOrNull()) }
    var quantitySold by remember { mutableStateOf("1") }
    var customerName by remember { mutableStateOf("Walk-in Customer") }
    var expanded by remember { mutableStateOf(false) }

    val tzsFormat = NumberFormat.getNumberInstance(Locale.US)
    val qty = quantitySold.toIntOrNull() ?: 1
    val sellPrice = selectedPhone?.sellingPrice ?: 0.0
    val buyPrice = selectedPhone?.buyingPrice ?: 0.0
    val totalSale = sellPrice * qty
    val costPrice = buyPrice * qty
    val profit = totalSale - costPrice

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Sales", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = VillageGreen)
            )
        },
        containerColor = Color(0xFFFBF8F4)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = "Select Phone", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)

                    // Dropdown for Phone Selection
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPhone?.let { "${it.name} - ${it.storage} (Stock: ${it.quantity})" } ?: "Select Phone",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            phones.forEach { phone ->
                                DropdownMenuItem(
                                    text = { Text("${phone.name} - ${phone.storage} (Stock: ${phone.quantity})") },
                                    onClick = {
                                        selectedPhone = phone
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = quantitySold,
                        onValueChange = { quantitySold = it },
                        label = { Text("Quantity Sold") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Customer Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = selectedPhone?.let { "TZS ${tzsFormat.format(it.sellingPrice)}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selling Price (TZS)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Calculation Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow(label = "Total Sale:", value = "TZS ${tzsFormat.format(totalSale)}", color = Color(0xFF1F2937))
                    SummaryRow(label = "Cost Price:", value = "TZS ${tzsFormat.format(costPrice)}", color = Color.Gray)
                    HorizontalDivider()
                    SummaryRow(label = "Profit:", value = "TZS ${tzsFormat.format(profit)}", color = Color(0xFF15803D), isBold = true)
                }
            }

            Button(
                onClick = {
                    selectedPhone?.let { phone ->
                        onRecordSale(phone.id, qty, customerName)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Record Sale", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, color: Color, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 15.sp, color = color)
        Text(text = value, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp, color = color)
    }
}
