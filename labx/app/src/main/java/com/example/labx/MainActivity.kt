package com.example.labx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.labx.data.local.AppDatabase
import com.example.labx.data.local.PreferenciasManager
import com.example.labx.data.local.ProductoInicializador
import com.example.labx.data.remote.RetrofitClient
import com.example.labx.data.remote.api.ProductoApiService
import com.example.labx.data.repository.CarritoRepository
import com.example.labx.data.repository.ProductoRepositoryImpl
import com.example.labx.ui.navigation.NavGraph
import com.example.labx.ui.theme.LabxTheme
import com.example.labx.ui.viewmodel.CarritoViewModel
import com.example.labx.ui.viewmodel.CarritoViewModelFactory
import com.example.labx.ui.viewmodel.ProductoViewModel
import com.example.labx.ui.viewmodel.ProductoViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicializar Base de Datos
        val database = AppDatabase.getDatabase(applicationContext)

        // 2. Inicializador de datos (Opcional)
        // 🟢 MODIFICADO: Ejecutar en una coroutine para no bloquear el hilo principal
        lifecycleScope.launch {
            ProductoInicializador.inicializarProductos(applicationContext)
        }

        // 3. Crear el servicio de API con Retrofit
        val apiService = RetrofitClient.crearServicio(ProductoApiService::class.java)

        // 4. Crear Repositorios
        val productoRepository = ProductoRepositoryImpl(apiService, database.productoDao())
        val carritoRepository = CarritoRepository(database.carritoDao())

        val preferenciasManager = PreferenciasManager(applicationContext)

        setContent {
            LabxTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.frutas_y_verduras),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.White.copy(alpha = 0.7f)
                    ) {
                        val navController = rememberNavController()

                        val productoViewModel: ProductoViewModel = viewModel(
                            factory = ProductoViewModelFactory(productoRepository)
                        )
                        
                        val carritoViewModel: CarritoViewModel = viewModel(
                            factory = CarritoViewModelFactory(carritoRepository)
                        )

                        NavGraph(
                            navController = navController,
                            productoRepository = productoRepository,
                            carritoRepository = carritoRepository,
                            preferenciasManager = preferenciasManager,
                            productoViewModel = productoViewModel,
                            carritoViewModel = carritoViewModel
                        )
                    }
                }
            }
        }
    }
}