package com.example.labx.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// 🟢 1. IMPORTAR COIL 🟢
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.labx.R
import com.example.labx.data.local.entity.ProductoEntity
import com.example.labx.data.repository.CarritoRepository
import com.example.labx.data.repository.ProductoRepositoryImpl
import com.example.labx.domain.model.Producto
import kotlinx.coroutines.flow.map

/**
 * Pantalla principal (Tienda)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    productoRepository: ProductoRepositoryImpl,
    carritoRepository: CarritoRepository,
    estaLogueado: Boolean,
    onProductoClick: (Int) -> Unit,
    onCarritoClick: () -> Unit,
    onLoginClick: () -> Unit,
    onPerfilClick: () -> Unit,
    onVolverPortada: () -> Unit,
    modifier: Modifier = Modifier
) {

    val productos by productoRepository.obtenerProductos()
        .map { listaDeEntities ->
            listaDeEntities.map { entity ->
                Producto(
                    id = entity.id,
                    nombre = entity.nombre,
                    descripcion = entity.descripcion,
                    precio = entity.precio,
                    imagenUrl = entity.imagenUrl,
                    categoria = entity.categoria,
                    stock = entity.stock
                )
            }
        }
        .collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            TopAppBar(
                title = { Text("Corazón de Palta") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onVolverPortada) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver a Portada")
                    }
                },
                actions = {
                    if (estaLogueado) {
                        IconButton(onClick = onPerfilClick) {
                            Icon(Icons.Default.AccountCircle, "Mi Perfil")
                        }
                    } else {
                        IconButton(onClick = onLoginClick) {
                            Icon(Icons.Filled.Person, "Iniciar Sesión")
                        }
                    }

                    IconButton(onClick = onCarritoClick) {
                        Icon(Icons.Default.ShoppingCart, "Carrito")
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->

        if (productos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay productos disponibles")
            }
        } else {
            // Grilla de productos
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(productos) { producto ->
                    ProductoCard(
                        producto = producto,
                        onProductoClick = { onProductoClick(producto.id) }
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta individual para un producto en la grilla
 */
@Composable
fun ProductoCard(
    producto: Producto,
    onProductoClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductoClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            val context = LocalContext.current

            // Calculamos el ID una sola vez.
            // (Aun así, getIdentifier es lento, pero Coil ayudará al no bloquear el hilo UI)
            val imageResId = remember(producto.imagenUrl) {
                context.resources.getIdentifier(
                    producto.imagenUrl,
                    "drawable",
                    context.packageName
                ).let {
                    if (it == 0) R.drawable.frutas_y_verduras else it
                }
            }

            // 🟢 2. USAMOS AsyncImage (COIL) EN LUGAR DE Image 🟢
            // Esto carga la imagen en un hilo secundario y la optimiza.
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageResId) // Cargamos el ID del recurso
                    .crossfade(true) // Animación suave al aparecer
                    .build(),
                contentDescription = producto.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f), // Mantenemos el formato cuadrado
                contentScale = ContentScale.Crop,
                // Puedes poner un placeholder mientras carga si quieres
                // placeholder = painterResource(R.drawable.ic_launcher_foreground)
            )

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = producto.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$ ${producto.precio.toInt()}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}