package com.example.labx.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.labx.data.local.PreferenciasManager
import com.example.labx.data.repository.CarritoRepository
import com.example.labx.data.repository.ProductoRepositoryImpl
import com.example.labx.domain.toDomainModel
import com.example.labx.domain.toEntity
import com.example.labx.ui.screen.*
import com.example.labx.ui.viewmodel.CarritoViewModel
import com.example.labx.ui.viewmodel.ProductoViewModel
import com.example.labx.ui.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun NavGraph(
    navController: NavHostController,
    productoRepository: ProductoRepositoryImpl,
    carritoRepository: CarritoRepository,
    preferenciasManager: PreferenciasManager,
    productoViewModel: ProductoViewModel,
    carritoViewModel: CarritoViewModel
) {
    val scope = rememberCoroutineScope()
    val estaLogueado by preferenciasManager.isUserLoggedIn.collectAsState(initial = false)
    val adminUsername by preferenciasManager.adminUsername.collectAsState(initial = null)

    NavHost(navController = navController, startDestination = Rutas.PORTADA) {

        composable(Rutas.PORTADA) {
            PortadaScreen(
                onEntrarClick = { navController.navigate(Rutas.HOME) },
                onAdminClick = {
                    if (adminUsername != null) {
                        navController.navigate(Rutas.PANEL_ADMIN)
                    } else {
                        navController.navigate(Rutas.LOGIN_ADMIN)
                    }
                }
            )
        }

        composable(Rutas.HOME) {
            HomeScreen(
                productoRepository = productoRepository,
                carritoRepository = carritoRepository,
                estaLogueado = estaLogueado,
                onProductoClick = { productoId ->
                    navController.navigate(Rutas.detalleConId(productoId))
                },
                onCarritoClick = { navController.navigate(Rutas.CARRITO) },
                onLoginClick = { navController.navigate(Rutas.LOGIN_USUARIO) },
                onPerfilClick = { navController.navigate(Rutas.PERFIL_USUARIO) },
                onVolverPortada = {
                    navController.navigate(Rutas.PORTADA) {
                        popUpTo(Rutas.PORTADA) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "${Rutas.DETALLE}/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getInt("productoId")
            requireNotNull(productoId) { "El ID del producto no puede ser nulo" }
            DetalleProductoScreen(
                productoId = productoId,
                productoRepository = productoRepository,
                carritoRepository = carritoRepository,
                onVolverClick = { navController.popBackStack() }
            )
        }

        composable(Rutas.CARRITO) {
            val items by carritoViewModel.estadoCarrito.collectAsState()
            val total by carritoViewModel.totalPagar.collectAsState()

            CarritoScreen(
                items = items,
                total = total,
                onAumentar = carritoViewModel::aumentarCantidad,
                onDisminuir = carritoViewModel::disminuirCantidad,
                onEliminar = carritoViewModel::eliminarProducto,
                onPagar = {
                    carritoViewModel.pagar()
                    navController.navigate(Rutas.PAGO_EXITOSO) {
                        popUpTo(Rutas.HOME)
                    }
                },
                onVolverClick = { navController.popBackStack() },
                onProductoClick = { productoId ->
                    navController.navigate(Rutas.detalleConId(productoId))
                }
            )
        }

        composable(Rutas.PAGO_EXITOSO) {
            PagoExitosoScreen(
                onVolverAlHome = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.LOGIN_USUARIO) {
            LoginUsuarioScreen(
                onLoginExitoso = {
                    navController.navigate(Rutas.HOME) {
                        popUpTo(Rutas.PORTADA)
                    }
                },
                onVolverClick = { navController.popBackStack() },
                onIrARegistro = { navController.navigate(Rutas.REGISTRO) },
                onValidarCredenciales = { email, pass ->
                    email.isNotBlank() && pass.isNotBlank()
                },
                onGuardarSesion = { email ->
                    scope.launch {
                        preferenciasManager.guardarSesionUsuario(email)
                    }
                }
            )
        }

        composable(Rutas.LOGIN_ADMIN) {
             LoginAdminScreen(
                 onLoginExitoso = {
                     navController.navigate(Rutas.PANEL_ADMIN) {
                         popUpTo(Rutas.PORTADA)
                     }
                 },
                 onVolverClick = { navController.popBackStack() },
                 onValidarCredenciales = { user, pass ->
                     user == "admin" && pass == "admin123"
                 },
                 onGuardarSesion = { username ->
                     scope.launch {
                         preferenciasManager.guardarSesionAdmin(username)
                     }
                 }
             )
        }

        composable(Rutas.PANEL_ADMIN) {
            val productosState by productoViewModel.uiState.collectAsState()

            LaunchedEffect(adminUsername) {
                if (adminUsername == null) {
                    navController.navigate(Rutas.PORTADA) {
                        popUpTo(Rutas.PORTADA) { inclusive = true }
                    }
                }
            }
            
            val productos = when (val state = productosState) {
                is UiState.Success -> state.productos.map { it.toDomainModel() }
                else -> emptyList()
            }

            if (adminUsername != null) {
                AdminPanelScreen(
                    productos = productos,
                    usernameAdmin = adminUsername!!,
                    onAgregarProducto = {
                         navController.navigate(Rutas.FORMULARIO_PRODUCTO)
                    },
                    onEditarProducto = { producto ->
                        navController.navigate(Rutas.formularioEditar(producto.id))
                    },
                    onEliminarProducto = { producto ->
                        productoViewModel.eliminarProducto(producto.toEntity())
                    },
                    onCerrarSesion = {
                        scope.launch {
                            preferenciasManager.limpiarSesionAdmin()
                        }
                    }
                )
            }
        }
    }
}