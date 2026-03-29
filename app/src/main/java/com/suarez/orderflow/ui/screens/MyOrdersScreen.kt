package com.suarez.orderflow.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suarez.orderflow.data.model.Order
import com.suarez.orderflow.ui.theme.*
import com.suarez.orderflow.viewmodel.OrderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    viewModel: OrderViewModel,
    onNavigateBack: () -> Unit
) {
    val orders       by viewModel.orders.collectAsState()
    val isLoading    by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    DisposableEffect(Unit) {
        viewModel.startPolling()
        onDispose { viewModel.stopPolling() }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ── Gradient header ───────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Indigo20, Indigo40)))
                    .padding(start = 8.dp, end = 24.dp, top = 24.dp, bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "My Orders",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${orders.size} order${if (orders.size != 1) "s" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                    if (isLoading) {
                        Spacer(Modifier.weight(1f))
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // ── Order list ────────────────────────────────────────────────────
            if (orders.isEmpty() && !isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛍️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No orders yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Place your first order to see it here",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = orders,
                        key   = { it.id?.toLong() ?: it.orderId ?: it.hashCode().toLong() }
                    ) { order ->
                        OrderCard(
                            order = order,
                            onCancel = { order.id?.let { viewModel.cancelOrder(it) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order, onCancel: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title   = { Text("Cancel Order?") },
            text    = { Text("Are you sure you want to cancel \"${order.itemName}\"?") },
            confirmButton = {
                TextButton(
                    onClick = { showDialog = false; onCancel() },
                    colors  = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Yes, Cancel") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Keep") }
            }
        )
    }

    val (statusBg, statusText) = statusColors(order.status)
    val isCancellable = order.status in listOf("Pending", "Placed")

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top row: item name + status badge
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = order.itemName,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusChip(status = order.status, bg = statusBg, textColor = statusText)
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            // Detail row
            Row(modifier = Modifier.fillMaxWidth()) {
                DetailItem(label = "Qty",   value = order.quantity.toString())
                Spacer(Modifier.width(24.dp))
                DetailItem(label = "Total", value = "₱${order.totalAmount}")
                order.id?.let {
                    Spacer(Modifier.width(24.dp))
                    DetailItem(label = "Order #", value = it.toString())
                }
            }

            order.timestamp?.let { ts ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text  = ts,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Cancel button — only for cancellable statuses
            if (isCancellable) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick  = { showDialog = true },
                    modifier = Modifier.align(Alignment.End),
                    shape    = RoundedCornerShape(10.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cancel Order", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String, bg: Color, textColor: Color) {
    val animatedBg   by animateColorAsState(targetValue = bg,        label = "bgColor")
    val animatedText by animateColorAsState(targetValue = textColor, label = "textColor")

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(animatedBg)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text       = status,
            color      = animatedText,
            fontWeight = FontWeight.Bold,
            fontSize   = 12.sp
        )
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column {
        Text(
            text  = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text       = value,
            style      = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun statusColors(status: String): Pair<Color, Color> = when (status) {
    "Pending"   -> StatusPendingBg   to StatusPendingText
    "Placed"    -> StatusPlacedBg    to StatusPlacedText
    "Preparing" -> StatusPreparingBg to StatusPreparingText
    "Delivered" -> StatusDeliveredBg to StatusDeliveredText
    "Cancelled" -> StatusCancelledBg to StatusCancelledText
    else        -> StatusCancelledBg to StatusCancelledText
}
