package app.rep.gym.core.data

import android.content.Context
import androidx.room.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Entity(tableName = "routine_items")
data class RoutineItem(
    @PrimaryKey val id: Long,
    val routine: String,
    val name: String,
    val machine: String,
    val sets: Int,
    val reps: Int,
    val position: Int
)

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_items WHERE routine = :routine ORDER BY position, id")
    suspend fun load(routine: String): List<RoutineItem>

    @Upsert
    suspend fun save(items: List<RoutineItem>)
}

@Database(entities = [RoutineItem::class], version = 1)
abstract class RepDatabase : RoomDatabase() {
    abstract fun routines(): RoutineDao
}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): RepDatabase =
        Room.databaseBuilder(context, RepDatabase::class.java, "rep.db").build()

    @Provides
    fun routines(db: RepDatabase): RoutineDao = db.routines()
}
