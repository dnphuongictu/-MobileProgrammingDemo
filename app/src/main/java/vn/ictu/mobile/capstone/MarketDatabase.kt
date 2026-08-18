package vn.ictu.mobile.capstone

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "market_products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val remoteId: String,
    val name: String,
    val category: String,
    val price: Int,
    val rating: Double,
    val stock: Int
)

@Entity(tableName = "market_cart_lines")
data class CartLineEntity(
    @PrimaryKey val productId: Int,
    val quantity: Int
)

@Entity(tableName = "market_orders")
data class OrderEntity(
    @PrimaryKey val localId: String,
    val remoteId: String?,
    val total: Int,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "market_order_lines", primaryKeys = ["localOrderId", "productId"])
data class OrderLineEntity(
    val localOrderId: String,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val unitPrice: Int
)

data class CartLineRecord(
    val productId: Int,
    val quantity: Int,
    val remoteId: String,
    val name: String,
    val category: String,
    val price: Int,
    val rating: Double,
    val stock: Int
)

@Dao
interface MarketDao {
    @Query("SELECT * FROM market_products ORDER BY id")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM market_products ORDER BY id")
    suspend fun getProducts(): List<ProductEntity>

    @Query("SELECT * FROM market_products WHERE id = :id LIMIT 1")
    suspend fun getProduct(id: Int): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query(
        """
        SELECT c.productId, c.quantity, p.remoteId, p.name, p.category,
               p.price, p.rating, p.stock
        FROM market_cart_lines c
        INNER JOIN market_products p ON p.id = c.productId
        ORDER BY p.name
        """
    )
    fun observeCart(): Flow<List<CartLineRecord>>

    @Query("SELECT * FROM market_cart_lines WHERE productId = :productId LIMIT 1")
    suspend fun getCartLine(productId: Int): CartLineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartLine(line: CartLineEntity)

    @Query("DELETE FROM market_cart_lines WHERE productId = :productId")
    suspend fun deleteCartLine(productId: Int)

    @Query("DELETE FROM market_cart_lines")
    suspend fun clearCart()

    @Query(
        """
        SELECT c.productId, c.quantity, p.remoteId, p.name, p.category,
               p.price, p.rating, p.stock
        FROM market_cart_lines c
        INNER JOIN market_products p ON p.id = c.productId
        ORDER BY p.name
        """
    )
    suspend fun getCart(): List<CartLineRecord>

    @Query("SELECT * FROM market_orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM market_orders WHERE status = :status ORDER BY createdAt")
    suspend fun getOrdersByStatus(status: String): List<OrderEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderLines(lines: List<OrderLineEntity>)

    @Query("SELECT * FROM market_order_lines WHERE localOrderId = :localOrderId ORDER BY productId")
    suspend fun getOrderLines(localOrderId: String): List<OrderLineEntity>

    @Query("UPDATE market_orders SET remoteId = :remoteId, status = :status WHERE localId = :localId")
    suspend fun markOrderSynced(localId: String, remoteId: String, status: String): Int
}

@Database(
    entities = [ProductEntity::class, CartLineEntity::class, OrderEntity::class, OrderLineEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MarketDatabase : RoomDatabase() {
    abstract fun marketDao(): MarketDao

    companion object {
        @Volatile
        private var instance: MarketDatabase? = null

        fun getInstance(context: Context): MarketDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarketDatabase::class.java,
                    "ictu-market.db"
                ).build().also { instance = it }
            }
    }
}
