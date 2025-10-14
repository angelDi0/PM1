

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inventory.data.InventoryDatabase
import com.example.inventory.data.ItemDao
import org.junit.runner.RunWith
import org.junit.runner.manipulation.Ordering
import org.junit.Assert.assertEquals

import androidx.room.Room
import com.example.inventory.data.Item
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOError
import kotlin.jvm.Throws

@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private lateinit var itemDao: ItemDao
    private lateinit var inventoryDatabase: InventoryDatabase

    private  var item1 = Item(1, "Manzanas", 10.00, 20)
    private  var item2 = Item(2, "Platanos", 15.00, 97)


    @Before
    fun createDB(){
        val context: Context = ApplicationProvider.getApplicationContext()
        inventoryDatabase = Room.inMemoryDatabaseBuilder(context, InventoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        itemDao = inventoryDatabase.itemDao()
    }

    @After
    @Throws(IOError::class)
    fun closeDb(){
        inventoryDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsItemIntoDb() = runBlocking {
        addOneItemDb()
        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0], item1)
    }

    @Test
    @Throws(Exception::class)
    fun doGetAllItems_returnAllItemsFromDB() = runBlocking {
        addTwoItemToDb()
        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0], item1)
        assertEquals(allItems[1], item2)
    }

    @Test
    @Throws(Exception::class)
    fun daoUpdateItems_udpateItemsDB() = runBlocking {
        addTwoItemToDb()
        itemDao.update(Item(1, "Manzanas", 15.0, 25))
        itemDao.update(Item(2, "Platanos", 5.0, 50))

        val allItems = itemDao.getAllItems().first()
        assertEquals(allItems[0], Item(1, "Manzanas", 15.0, 25))
        assertEquals(allItems[1], Item(2, "Platanos", 5.0, 50))
    }

    @Test
    @Throws(Exception::class)
    fun daoDeleteItems_deletesAllItemsFromDB() = runBlocking{
        addTwoItemToDb()
        itemDao.delete(item1)
        itemDao.delete(item2)

        val allItems = itemDao.getAllItems().first()
        assertTrue(allItems.isEmpty())
    }

    @Test
    @Throws(Exception::class)
    fun daoGetItem_returnItemFromDB() = runBlocking {
        addOneItemDb()
        val item = itemDao.getItem(1)
        assertEquals(item.first(), item1)
    }

    private suspend fun addOneItemDb(){
        itemDao.insert(item1)
    }

    private suspend fun addTwoItemToDb(){
        itemDao.insert(item1)
        itemDao.insert(item2)
    }
}
