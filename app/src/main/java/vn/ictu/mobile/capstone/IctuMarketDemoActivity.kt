package vn.ictu.mobile.capstone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandBlueDark
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.TextSecondary

object MarketDestination {
    const val Catalog = "market/catalog"
    const val Detail = "market/detail/{productId}"
    const val Cart = "market/cart"
    const val Orders = "market/orders"

    fun detail(productId: Int) = "market/detail/$productId"
}

class IctuMarketViewModel(
    private val repository: MarketRepositoryContract
) : ViewModel() {
    private val _uiState = MutableStateFlow(MarketUiState())
    val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

    init {
        combine(
            repository.observeProducts(),
            repository.observeCart(),
            repository.observeOrders()
        ) { products, cart, orders -> Triple(products, cart, orders) }
            .onEach { (products, cart, orders) ->
                _uiState.update {
                    it.copy(
                        products = products,
                        cart = cart,
                        orders = orders,
                        sourceLabel = if (products.isEmpty()) "Room chưa có dữ liệu" else it.sourceLabel
                    )
                }
            }
            .launchIn(viewModelScope)
        refreshCatalog()
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingCatalog = true, errorMessage = null, message = "Đang gọi GET /products") }
            runCatching { repository.refreshProducts() }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            loadingCatalog = false,
                            sourceLabel = "API → Room",
                            message = "Danh mục đã được cập nhật từ API và lưu vào Room"
                        )
                    }
                }
                .onFailure {
                    val hasCache = repository.hasCachedProducts()
                    _uiState.update { state ->
                        state.copy(
                            loadingCatalog = false,
                            sourceLabel = if (hasCache) "Room cache" else "Không có nguồn dữ liệu",
                            message = if (hasCache) "API chưa sẵn sàng; tiếp tục dùng dữ liệu Room" else "Không tải được danh mục",
                            errorMessage = if (hasCache) "Đang ngoại tuyến hoặc API không phản hồi" else "Không kết nối được API lớp học"
                        )
                    }
                }
        }
    }

    fun addToCart(productId: Int) {
        viewModelScope.launch {
            repository.addToCart(productId)
            _uiState.update { it.copy(message = "Giỏ hàng đã được cập nhật trong Room", errorMessage = null) }
        }
    }

    fun changeQuantity(productId: Int, delta: Int) {
        viewModelScope.launch { repository.changeQuantity(productId, delta) }
    }

    fun createOrder() {
        viewModelScope.launch {
            val localId = repository.createLocalOrder()
            _uiState.update {
                if (localId == null) it.copy(errorMessage = "Giỏ hàng đang trống")
                else it.copy(
                    message = "Đã lưu đơn $localId vào Room với trạng thái chờ đồng bộ",
                    errorMessage = null
                )
            }
        }
    }

    fun syncPendingOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(syncingOrders = true, errorMessage = null, message = "Đang gửi từng đơn chờ lên API") }
            val report = repository.syncPendingOrders()
            _uiState.update {
                it.copy(
                    syncingOrders = false,
                    message = "Đồng bộ thành công ${report.synced} đơn; còn lỗi ${report.failed} đơn",
                    errorMessage = if (report.failed > 0) "Đơn lỗi vẫn được giữ trong Room để thử lại" else null
                )
            }
        }
    }
}

class IctuMarketViewModelFactory(
    private val repository: MarketRepositoryContract
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return IctuMarketViewModel(repository) as T
    }
}

class IctuMarketDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scenario = MarketScenario.fromValue(intent.getStringExtra("demo_state"))
        val repository = MarketRepository(MarketDatabase.getInstance(this), MarketApiClient.api)
        setContent {
            MobileProgrammingDemoTheme {
                val viewModel: IctuMarketViewModel = viewModel(
                    factory = IctuMarketViewModelFactory(repository)
                )
                IctuMarketApp(viewModel, scenario)
            }
        }
    }
}

@Composable
fun IctuMarketApp(
    viewModel: IctuMarketViewModel,
    initialScenario: MarketScenario = MarketScenario.Home
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var initialRouteApplied by remember { mutableStateOf(false) }

    LaunchedEffect(initialScenario) {
        if (!initialRouteApplied) {
            val route = when (initialScenario) {
                MarketScenario.Home -> MarketDestination.Catalog
                MarketScenario.Detail -> MarketDestination.detail(1)
                MarketScenario.Cart -> MarketDestination.Cart
                MarketScenario.Orders, MarketScenario.SyncOffline, MarketScenario.SyncDone -> MarketDestination.Orders
            }
            if (route != MarketDestination.Catalog) navController.navigate(route)
            initialRouteApplied = true
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        DemoHeader(
            "ICTU Market",
            "Retrofit → repository → Room → ViewModel → Compose",
            "nguồn=${state.sourceLabel}; giỏ=${state.cart.sumOf { it.quantity }}; chờ=${state.pendingOrderCount}"
        )
        MarketNavigationBar(currentRoute) { route ->
            navController.navigate(route) {
                launchSingleTop = true
                popUpTo(MarketDestination.Catalog) { saveState = true }
                restoreState = true
            }
        }
        StatusPanel(
            text = listOfNotNull(state.message, state.errorMessage).joinToString("\n"),
            kind = if (state.errorMessage == null) StatusKind.Success else StatusKind.Warning
        )
        NavHost(
            navController = navController,
            startDestination = MarketDestination.Catalog,
            modifier = Modifier.weight(1f)
        ) {
            composable(MarketDestination.Catalog) {
                MarketCatalogScreen(
                    state = state,
                    onRefresh = viewModel::refreshCatalog,
                    onCategory = viewModel::selectCategory,
                    onProduct = { navController.navigate(MarketDestination.detail(it)) }
                )
            }
            composable(
                route = MarketDestination.Detail,
                arguments = listOf(navArgument("productId") { type = NavType.IntType })
            ) { entry ->
                val productId = entry.arguments?.getInt("productId") ?: -1
                MarketDetailScreen(
                    product = state.products.firstOrNull { it.id == productId },
                    onAdd = {
                        viewModel.addToCart(productId)
                        navController.navigate(MarketDestination.Cart)
                    }
                )
            }
            composable(MarketDestination.Cart) {
                MarketCartScreen(
                    state = state,
                    onChangeQuantity = viewModel::changeQuantity,
                    onCreateOrder = {
                        viewModel.createOrder()
                        navController.navigate(MarketDestination.Orders)
                    }
                )
            }
            composable(MarketDestination.Orders) {
                MarketOrdersScreen(state, viewModel::syncPendingOrders)
            }
        }
    }
}

@Composable
private fun MarketNavigationBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            "Danh mục" to MarketDestination.Catalog,
            "Giỏ hàng" to MarketDestination.Cart,
            "Đơn hàng" to MarketDestination.Orders
        ).forEach { (label, route) ->
            FilterChip(
                selected = currentRoute == route,
                onClick = { onNavigate(route) },
                label = { Text(label) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MarketCatalogScreen(
    state: MarketUiState,
    onRefresh: () -> Unit,
    onCategory: (String) -> Unit,
    onProduct: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("market_catalog"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(onRefresh, Modifier.fillMaxWidth().testTag("refresh_catalog"), enabled = !state.loadingCatalog) {
                Text(if (state.loadingCatalog) "Đang tải…" else "Làm mới từ API")
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.categories) { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { onCategory(category) },
                        label = { Text(category) }
                    )
                }
            }
        }
        if (!state.loadingCatalog && state.filteredProducts.isEmpty()) {
            item { StatusPanel("Chưa có sản phẩm trong Room", StatusKind.Warning) }
        }
        items(state.filteredProducts, key = MarketProduct::id) { product ->
            ProductCard(product) { onProduct(product.id) }
        }
    }
}

@Composable
private fun MarketDetailScreen(product: MarketProduct?, onAdd: () -> Unit) {
    if (product == null) {
        StatusPanel("Không tìm thấy sản phẩm trong Room", StatusKind.Warning)
        return
    }
    DemoCard(Modifier.fillMaxWidth().testTag("market_detail")) {
        Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${product.category} • rating ${product.rating} • còn ${product.stock}", color = TextSecondary)
        Text("${product.price / 1000}K", color = BrandBlueDark, fontWeight = FontWeight.Bold)
        Text("remoteId=${product.remoteId}", color = TextSecondary)
        Button(onAdd, Modifier.fillMaxWidth().testTag("add_to_cart")) { Text("Thêm vào giỏ") }
    }
}

@Composable
private fun MarketCartScreen(
    state: MarketUiState,
    onChangeQuantity: (Int, Int) -> Unit,
    onCreateOrder: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("market_cart"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.cart.isEmpty()) {
            item { StatusPanel("Giỏ hàng trong Room đang trống", StatusKind.Warning) }
        }
        items(state.cart, key = { it.product.id }) { line ->
            DemoCard {
                Text(line.product.name, fontWeight = FontWeight.Bold)
                Text("${line.quantity} × ${line.product.price / 1000}K = ${line.lineTotal / 1000}K", color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ onChangeQuantity(line.product.id, -1) }, Modifier.weight(1f)) { Text("−") }
                    OutlinedButton({ onChangeQuantity(line.product.id, 1) }, Modifier.weight(1f)) { Text("+") }
                }
            }
        }
        if (state.cart.isNotEmpty()) {
            item {
                StatusPanel("Tổng tiền từ Room: ${state.cartTotal / 1000}K", StatusKind.Success)
                Spacer(Modifier.height(8.dp))
                Button(onCreateOrder, Modifier.fillMaxWidth().testTag("create_order")) { Text("Tạo đơn cục bộ") }
            }
        }
    }
}

@Composable
private fun MarketOrdersScreen(state: MarketUiState, onSync: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().testTag("market_orders"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onSync,
                Modifier.fillMaxWidth().testTag("sync_orders"),
                enabled = !state.syncingOrders && state.pendingOrderCount > 0
            ) {
                Text(if (state.syncingOrders) "Đang đồng bộ…" else "Đồng bộ từng đơn lên API")
            }
        }
        if (state.orders.isEmpty()) {
            item { StatusPanel("Room chưa có đơn hàng", StatusKind.Warning) }
        }
        items(state.orders, key = MarketOrder::localId) { order ->
            DemoCard {
                Text("Đơn ${order.localId.takeLast(8)}", fontWeight = FontWeight.Bold)
                Text("Tổng ${order.total / 1000}K", color = TextSecondary)
                Text(order.status.label, color = BrandBlueDark, fontWeight = FontWeight.Bold)
                Text("remoteId=${order.remoteId ?: "chưa có"}", color = TextSecondary)
            }
        }
    }
}

@Composable
private fun ProductCard(product: MarketProduct, onOpen: () -> Unit) {
    DemoCard(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Text(product.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text("${product.category} • rating ${product.rating} • tồn ${product.stock}", color = TextSecondary)
        Text("${product.price / 1000}K • ${product.remoteId}", color = BrandBlueDark, fontWeight = FontWeight.Bold)
    }
}
