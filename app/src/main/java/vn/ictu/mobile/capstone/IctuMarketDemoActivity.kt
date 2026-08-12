package vn.ictu.mobile.capstone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.ictu.mobile.ui.components.DemoCard
import vn.ictu.mobile.ui.components.DemoHeader
import vn.ictu.mobile.ui.components.StatusKind
import vn.ictu.mobile.ui.components.StatusPanel
import vn.ictu.mobile.ui.theme.BrandBlueDark
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.TextSecondary

enum class MarketTab(val label: String) {
    Home("Trang chủ"), Detail("Chi tiết"), Cart("Giỏ hàng"), Orders("Đơn hàng"), Sync("Đồng bộ")
}

enum class MarketScenario {
    Home, Detail, Cart, Orders, SyncOffline, SyncDone;

    companion object {
        fun fromValue(value: String?): MarketScenario =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: Home
    }
}

data class MarketProduct(
    val id: Int,
    val remoteId: String,
    val name: String,
    val category: String,
    val price: Int,
    val rating: Double,
    val stock: Int
)
data class CartLine(val product: MarketProduct, val quantity: Int)
data class MarketOrder(val id: String, val description: String, val total: Int, val status: String)

val chapter9MarketProducts = listOf(
    MarketProduct(1, "api-android-kit", "Bộ kit Android", "Thiết bị", 420_000, 4.8, 12),
    MarketProduct(2, "api-compose-book", "Giáo trình Compose", "Sách", 180_000, 4.7, 30),
    MarketProduct(3, "api-online-headset", "Tai nghe học online", "Phụ kiện", 350_000, 4.6, 8)
)
val chapter9MarketOrders = listOf(
    MarketOrder("ICTU-001", "Bộ kit Android + Giáo trình Compose", 600_000, "Chờ đồng bộ")
)
fun sampleProducts(): List<MarketProduct> = chapter9MarketProducts
fun sampleOrders(): List<MarketOrder> = chapter9MarketOrders

data class IctuMarketState(
    val scenario: MarketScenario = MarketScenario.Home,
    val tab: MarketTab = MarketTab.Home,
    val loading: Boolean = false,
    val offline: Boolean = false,
    val selectedCategory: String = "Tất cả",
    val selectedProductId: Int = 1,
    val products: List<MarketProduct> = sampleProducts(),
    val cart: List<CartLine> = emptyList(),
    val orders: List<MarketOrder> = sampleOrders(),
    val syncLog: List<String> = listOf("Room cache là nguồn dữ liệu cục bộ"),
    val message: String = "Catalog đọc từ cache, đồng bộ khi có mạng"
) {
    val selectedProduct: MarketProduct get() = products.first { it.id == selectedProductId }
    val cartTotal: Int get() = cart.sumOf { it.product.price * it.quantity }
}

class IctuMarketViewModel(private val scenario: MarketScenario) : ViewModel() {
    private val _uiState = MutableStateFlow(IctuMarketState(scenario = scenario))
    val state: StateFlow<IctuMarketState> = _uiState.asStateFlow()

    init { applyScenario() }

    fun selectTab(tab: MarketTab) = _uiState.update { it.copy(tab = tab) }
    fun openProduct(id: Int) = _uiState.update {
        it.copy(selectedProductId = id, tab = MarketTab.Detail, message = "Navigation mở chi tiết sản phẩm id=$id")
    }
    fun addSelectedToCart() = _uiState.update { state ->
        state.copy(cart = listOf(CartLine(state.selectedProduct, 1)), tab = MarketTab.Cart)
    }
    fun createOrder() = _uiState.update { state ->
        if (state.cart.isEmpty()) state
        else state.copy(
            cart = emptyList(),
            orders = state.orders + MarketOrder(
                id = "ICTU-${(state.orders.size + 1).toString().padStart(3, '0')}",
                description = "${state.cart.size} sản phẩm từ giỏ hàng",
                total = state.cartTotal,
                status = if (state.offline) "Chờ đồng bộ" else "Đã lưu cục bộ"
            ),
            tab = MarketTab.Orders,
            message = "Đơn hàng đã được lưu vào Room"
        )
    }
    fun setOffline(value: Boolean) = _uiState.update {
        it.copy(
            offline = value,
            tab = if (value) MarketTab.Sync else it.tab,
            message = if (value) "Đang offline, tiếp tục đọc Room cache" else "Đã có mạng"
        )
    }
    fun syncNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, tab = MarketTab.Sync) }
            delay(700)
            _uiState.update { state ->
                state.copy(
                    loading = false,
                    offline = false,
                    orders = state.orders.map { it.copy(status = "Đã đồng bộ") },
                    syncLog = state.syncLog + "Đồng bộ 1 đơn hàng lên API"
                )
            }
        }
    }

    private fun applyScenario() {
        val product = chapter9MarketProducts.first()
        when (scenario) {
            MarketScenario.Home -> Unit
            MarketScenario.Detail -> _uiState.update {
                it.copy(tab = MarketTab.Detail, message = "Navigation mở chi tiết sản phẩm id=1")
            }
            MarketScenario.Cart -> _uiState.update {
                it.copy(tab = MarketTab.Cart, cart = listOf(CartLine(product, 1)))
            }
            MarketScenario.Orders -> _uiState.update { it.copy(tab = MarketTab.Orders) }
            MarketScenario.SyncOffline -> _uiState.update {
                it.copy(
                    tab = MarketTab.Sync,
                    offline = true,
                    syncLog = listOf(
                        "Không có mạng: giữ đơn ICTU-001 trong Room",
                        "Trạng thái: Chờ đồng bộ"
                    )
                )
            }
            MarketScenario.SyncDone -> _uiState.update {
                it.copy(
                    tab = MarketTab.Sync,
                    orders = it.orders.map { order -> order.copy(status = "Đã đồng bộ") },
                    syncLog = listOf(
                        "Có mạng trở lại",
                        "Đồng bộ 1 đơn hàng lên API",
                        "Room và API đã nhất quán"
                    )
                )
            }
        }
    }
}

class IctuMarketViewModelFactory(private val scenario: MarketScenario) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return IctuMarketViewModel(scenario) as T
    }
}

class IctuMarketDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scenario = MarketScenario.fromValue(intent.getStringExtra("demo_state"))
        setContent {
            MobileProgrammingDemoTheme {
                val vm: IctuMarketViewModel = viewModel(factory = IctuMarketViewModelFactory(scenario))
                MarketScreen(vm)
            }
        }
    }
}

@Composable
private fun MarketScreen(vm: IctuMarketViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 18.dp),
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DemoHeader(
                "ICTU Market",
                "Catalog, chi tiết, giỏ hàng, đơn hàng và đồng bộ offline-first",
                "tab=${state.tab.label}; cart=${state.cart.size}; offline=${state.offline}"
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                MarketTab.entries.forEach { tab ->
                    FilterChip(
                        selected = state.tab == tab,
                        onClick = { vm.selectTab(tab) },
                        label = { Text(tab.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        when (state.tab) {
            MarketTab.Home -> {
                item { StatusPanel(state.message, StatusKind.Success) }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ vm.setOffline(!state.offline) }, Modifier.weight(1f)) {
                            Text(if (state.offline) "Online" else "Offline")
                        }
                        Button(vm::syncNow, Modifier.weight(1f)) { Text("Đồng bộ") }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tất cả", "Thiết bị", "Sách", "Phụ kiện").forEach { category ->
                            FilterChip(
                                selected = state.selectedCategory == category,
                                onClick = {},
                                label = { Text(category) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                items(state.products, key = MarketProduct::id) { product ->
                    ProductCard(product) { vm.openProduct(product.id) }
                }
            }
            MarketTab.Detail -> item {
                val product = state.selectedProduct
                StatusPanel(state.message)
                Spacer(Modifier.height(10.dp))
                DemoCard {
                    Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${product.category} • rating ${product.rating} • còn ${product.stock}", color = TextSecondary)
                    Text("${product.price / 1000}K", color = BrandBlueDark, fontWeight = FontWeight.Bold)
                    Text("remoteId=${product.remoteId}", color = TextSecondary)
                    Button(vm::addSelectedToCart, Modifier.fillMaxWidth()) { Text("Thêm vào giỏ") }
                }
            }
            MarketTab.Cart -> item {
                if (state.cart.isEmpty()) StatusPanel("Giỏ hàng đang trống", StatusKind.Warning)
                else {
                    state.cart.forEach { line ->
                        DemoCard {
                            Text(line.product.name, fontWeight = FontWeight.Bold)
                            Text("Số lượng ${line.quantity} • ${line.product.price / 1000}K", color = TextSecondary)
                        }
                    }
                    StatusPanel("Tổng tiền: ${state.cartTotal / 1000}K\nLưu giỏ nháp vào Room trước khi tạo đơn.", StatusKind.Success)
                    Button(vm::createOrder, Modifier.fillMaxWidth()) { Text("Tạo đơn hàng") }
                }
            }
            MarketTab.Orders -> items(state.orders, key = MarketOrder::id) { order ->
                DemoCard {
                    Text("Đơn ${order.id}", fontWeight = FontWeight.Bold)
                    Text(order.description, color = TextSecondary)
                    Text("${order.total / 1000}K • ${order.status}", color = BrandBlueDark, fontWeight = FontWeight.Bold)
                }
            }
            MarketTab.Sync -> item {
                StatusPanel(
                    if (state.offline) "Offline: tiếp tục dùng Room cache" else "Trạng thái đồng bộ",
                    if (state.offline) StatusKind.Warning else StatusKind.Success
                )
                Spacer(Modifier.height(10.dp))
                if (state.loading) StatusPanel("Đang đồng bộ dữ liệu…")
                else StatusPanel(state.syncLog.joinToString("\n"), StatusKind.Success)
                Spacer(Modifier.height(10.dp))
                state.orders.forEach { order ->
                    DemoCard {
                        Text("${order.id} • ${order.status}", fontWeight = FontWeight.Bold)
                        Text("${order.total / 1000}K", color = TextSecondary)
                    }
                }
                Button(vm::syncNow, Modifier.fillMaxWidth(), enabled = !state.offline) { Text("Đồng bộ ngay") }
            }
        }
        item { Spacer(Modifier.height(4.dp)) }
    }
}

@Composable
private fun ProductCard(product: MarketProduct, onOpen: () -> Unit) {
    DemoCard(Modifier.clickable(onClick = onOpen)) {
        Text(product.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text("${product.category} • rating ${product.rating} • tồn ${product.stock}", color = TextSecondary)
        Text("${product.price / 1000}K • ${product.remoteId}", color = BrandBlueDark, fontWeight = FontWeight.Bold)
    }
}
