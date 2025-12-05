package com.example.labx.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.labx.domain.model.Producto
import com.example.labx.ui.viewmodel.CarritoViewModel

/**
 * Pantalla principal de la app (Versión Legacy/Obsoleta)
 * Se mantiene solo para referencia o evitar errores de compilación.
 * La pantalla real ahora es HomeScreen.kt
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CarritoViewModel) {

    // 🟢 CORREGIDO: Observar los flows correctos del ViewModel
    val itemsCarrito by viewModel.estadoCarrito.collectAsState()
    val totalCarrito by viewModel.totalPagar.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carrito con Room (Legacy)") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Sección 1: Productos disponibles
            Text(
                text = "Productos Disponibles",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Nota: En el nuevo diseño, los productos vienen de ProductoRepository, no de CarritoViewModel.
            // Aquí mostramos un texto placeholder para que compile.
            Text("Usa HomeScreen para ver los productos.")

            Spacer(modifier = Modifier.height(24.dp))

            // Sección 2: Carrito actual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = " Mi Carrito (${itemsCarrito.size})",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                if (itemsCarrito.isNotEmpty()) {
                    Button(
                        onClick = { viewModel.pagar() }, // 🟢 USA LA FUNCIÓN CORRECTA
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Vaciar/Pagar", color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de items en carrito
            if (itemsCarrito.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = "El carrito está vacío",
                        modifier = Modifier.padding(24.dp),
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(itemsCarrito) { item ->
                        // 🟢 ADAPTADO A CarritoItemEntity
                        val productoTemp = Producto(
                            id = item.productoId,
                            nombre = item.nombreProducto,
                            descripcion = "",
                            precio = item.precioUnitario,
                            imagenUrl = item.imagenUrl,
                            categoria = "",
                            stock = item.cantidad
                        )
                        CarritoItemCardLegacy(productoTemp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Total
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOTAL:",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Text(
                        text = "$ ${totalCarrito.toInt()}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

/**
 * Card para item en carrito (Legacy)
 */
@Composable
fun CarritoItemCardLegacy(producto: Producto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = producto.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$ ${producto.precio}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}
