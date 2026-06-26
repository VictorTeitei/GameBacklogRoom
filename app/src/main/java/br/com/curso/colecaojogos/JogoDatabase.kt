package br.com.curso.colecaojogos.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. A TABELA (Entity)
@Entity(tableName = "jogos")
data class Jogo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val plataforma: String
)

// 2. O CONTROLE REMOTO (DAO)
@Dao
interface JogoDao {
    @Insert
    suspend fun inserir(jogo: Jogo)

    @Query("SELECT * FROM jogos ORDER BY id DESC")
    fun listarTodos(): Flow<List<Jogo>>

    @Delete
    suspend fun deletar(jogo: Jogo)
}

// 3. A CENTRAL (Database)
@Database(entities = [Jogo::class], version = 1)
abstract class JogoDatabase : RoomDatabase() {
    abstract fun jogoDao(): JogoDao

    companion object {
        @Volatile
        private var INSTANCE: JogoDatabase? = null

        fun getDatabase(context: Context): JogoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JogoDatabase::class.java,
                    "jogo_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
