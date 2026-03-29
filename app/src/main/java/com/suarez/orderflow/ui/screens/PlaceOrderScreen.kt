package com.suarez.orderflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suarez.orderflow.ui.theme.Indigo20
import com.suarez.orderflow.ui.theme.Indigo40
import com.suarez.orderflow.ui.theme.Orange40
import com.suarez.orderflow.viewmodel.OrderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceOrderScreen(
    viewModel: OrderViewModel,
    onNavigateToOrders: () -> Unit
) {
    var itemName    by remember { mutableStateOf("") }
    var quantity    by remember { mutableStateOf("") }
    var totalAmount by remember { mutableStateOf("") }

    val orderPlaced  by viewModel.orderPlaced.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(orderPlaced) {
        if (orderPlaced) {
            snackbarHostState.showSnackbar("✅ Order placed successfully!")
            viewModel.resetOrderPlaced()
            itemName    = ""
            quantity    = ""
            totalAmount = ""
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val isFormValid = itemName.isNotBlank()
            && (quantity.toIntOrNull() ?: 0) > 0
            && (totalAmount.toDoubleOrNull() ?: 0.0) > 0.0

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Gradient header ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Indigo20, Indigo40))
                    )
                    .padding(horizontal = 24.dp, vertical = 36.dp)
            ) {
                Column {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Place an Order",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fill in the details below",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            // ── Form card ────────────────────────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-20).dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OrderTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = "Item Name",
                        placeholder = "e.g. Burger"
                    )
                    Spacer(Modifier.height(16.dp))
                    OrderTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = "Quantity",
                        placeholder = "e.g. 2",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(Modifier.height(16.dp))
                    OrderTextField(
                        value = totalAmount,
                        onValueChange = { totalAmount = it },
                        label = "Total Amount (₱)",
                        placeholder = "e.g. 199.00",
                        keyboardType = KeyboardType.Decimal
                    )
                    Spacer(Modifier.height(28.dp))

                    Button(
                        onClick = {
                            val qty    = quantity.toIntOrNull() ?: 0
                            val amount = totalAmount.toDoubleOrNull() ?: 0.0
                            viewModel.placeOrder(itemName.trim(), qty, amount)
                        },
                        enabled = isFormValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange40,
                            disabledContainerColor = Orange40.copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = "Place Order",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // ── View orders link ─────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onNavigateToOrders) {
                    Icon(
                        Icons.AutoMirrored.Filled.List,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("View My Orders", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun OrderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = MaterialTheme.colorScheme.outline) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
