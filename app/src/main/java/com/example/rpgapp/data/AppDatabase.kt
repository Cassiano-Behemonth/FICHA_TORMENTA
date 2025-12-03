package com.example.rpgapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.rpgapp.data.dao.*
import com.example.rpgapp.data.entity.*

@Database(
    entities = [
        FichaEntity::class,
        PericiaEntity::class,
        ItemEntity::class,
        HabilidadeEntity::class,
        MagiaEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fichaDao(): FichaDao
    abstract fun periciaDao(): PericiaDao
    abstract fun itemDao(): ItemDao
    abstract fun habilidadeDao(): HabilidadeDao
    abstract fun magiaDao(): MagiaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // ========== MIGRATION 1 -> 2 ==========
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // ===== ATUALIZAR TABELA FICHAS =====
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS fichas_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        forca INTEGER NOT NULL DEFAULT 10,
                        destreza INTEGER NOT NULL DEFAULT 10,
                        constituicao INTEGER NOT NULL DEFAULT 10,
                        inteligencia INTEGER NOT NULL DEFAULT 10,
                        sabedoria INTEGER NOT NULL DEFAULT 10,
                        carisma INTEGER NOT NULL DEFAULT 10,
                        vidaAtual INTEGER NOT NULL DEFAULT 0,
                        vidaMax INTEGER NOT NULL DEFAULT 0,
                        manaAtual INTEGER NOT NULL DEFAULT 0,
                        manaMax INTEGER NOT NULL DEFAULT 0,
                        nivel INTEGER NOT NULL DEFAULT 1,
                        xp INTEGER NOT NULL DEFAULT 0,
                        bonusDefesa INTEGER NOT NULL DEFAULT 0,
                        bonusFortitude INTEGER NOT NULL DEFAULT 0,
                        bonusReflexos INTEGER NOT NULL DEFAULT 0,
                        bonusVontade INTEGER NOT NULL DEFAULT 0,
                        deslocamento TEXT NOT NULL DEFAULT '9m',
                        tamanho TEXT NOT NULL DEFAULT 'Médio',
                        penalidade_armadura INTEGER NOT NULL DEFAULT 0,
                        limiteCargaBonus INTEGER NOT NULL DEFAULT 0,
                        nome TEXT NOT NULL DEFAULT '',
                        jogador TEXT NOT NULL DEFAULT '',
                        raca TEXT NOT NULL DEFAULT '',
                        origem TEXT NOT NULL DEFAULT '',
                        divindade TEXT NOT NULL DEFAULT '',
                        classes TEXT NOT NULL DEFAULT '',
                        aparencia TEXT NOT NULL DEFAULT '',
                        personalidade TEXT NOT NULL DEFAULT '',
                        historia TEXT NOT NULL DEFAULT '',
                        anotacoes TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())

                database.execSQL("""
                    INSERT INTO fichas_new 
                    (id, forca, destreza, carisma, vidaAtual, vidaMax, nivel, nome, jogador, origem, classes, aparencia, personalidade, historia, anotacoes)
                    SELECT 
                        id, 
                        forca,
                        agilidade as destreza,
                        presenca as carisma,
                        vidaAtual,
                        vidaMax,
                        nex as nivel,
                        nome,
                        jogador,
                        origem,
                        classe as classes,
                        aparencia,
                        personalidade,
                        historia,
                        anotacoes
                    FROM fichas
                """.trimIndent())

                database.execSQL("DROP TABLE fichas")
                database.execSQL("ALTER TABLE fichas_new RENAME TO fichas")

                // ===== ATUALIZAR TABELA PERICIAS =====
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS pericias_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fichaId INTEGER NOT NULL,
                        nome TEXT NOT NULL,
                        atributo TEXT NOT NULL,
                        treinada INTEGER NOT NULL DEFAULT 0,
                        vantagem INTEGER NOT NULL DEFAULT 0,
                        desvantagem INTEGER NOT NULL DEFAULT 0,
                        bonus INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())

                database.execSQL("""
                    INSERT INTO pericias_new (id, fichaId, nome, atributo, treinada, bonus)
                    SELECT id, fichaId, nome, atributo, treino as treinada, bonus
                    FROM pericias
                """.trimIndent())

                database.execSQL("DROP TABLE pericias")
                database.execSQL("ALTER TABLE pericias_new RENAME TO pericias")

                // ===== ATUALIZAR TABELA ITENS =====
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS itens_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fichaId INTEGER NOT NULL,
                        nome TEXT NOT NULL,
                        quantidade TEXT NOT NULL DEFAULT '1',
                        descricao TEXT NOT NULL DEFAULT '',
                        slots INTEGER NOT NULL DEFAULT 1,
                        bonusDefesa INTEGER NOT NULL DEFAULT 0,
                        bonusAtributo TEXT NOT NULL DEFAULT '',
                        tipo TEXT NOT NULL DEFAULT 'Geral',
                        dano TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())

                database.execSQL("""
                    INSERT INTO itens_new (id, fichaId, nome, quantidade, descricao)
                    SELECT id, fichaId, nome, quantidade, descricao
                    FROM itens
                """.trimIndent())

                database.execSQL("DROP TABLE itens")
                database.execSQL("ALTER TABLE itens_new RENAME TO itens")

                // ===== CRIAR TABELA HABILIDADES (NOVA) =====
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS habilidades (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fichaId INTEGER NOT NULL,
                        nome TEXT NOT NULL,
                        categoria TEXT NOT NULL,
                        descricao TEXT NOT NULL DEFAULT '',
                        custoPM INTEGER NOT NULL DEFAULT 0,
                        requisitos TEXT NOT NULL DEFAULT '',
                        acao TEXT NOT NULL DEFAULT '',
                        alcance TEXT NOT NULL DEFAULT '',
                        duracao TEXT NOT NULL DEFAULT '',
                        acerto TEXT NOT NULL DEFAULT '',
                        dano TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())

                // ===== CRIAR TABELA MAGIAS (NOVA) =====
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS magias (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        fichaId INTEGER NOT NULL,
                        nome TEXT NOT NULL,
                        escola TEXT NOT NULL DEFAULT '',
                        circulo INTEGER NOT NULL DEFAULT 1,
                        execucao TEXT NOT NULL DEFAULT '',
                        alcance TEXT NOT NULL DEFAULT '',
                        area TEXT NOT NULL DEFAULT '',
                        duracao TEXT NOT NULL DEFAULT '',
                        resistencia TEXT NOT NULL DEFAULT '',
                        atributoChave TEXT NOT NULL DEFAULT 'INT',
                        efeito TEXT NOT NULL DEFAULT '',
                        componentes TEXT NOT NULL DEFAULT '',
                        acerto TEXT NOT NULL DEFAULT '',
                        dano TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())
            }
        }

        // ========== MIGRATION 2 -> 3 ==========
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Adiciona campo dano na tabela itens
                database.execSQL("ALTER TABLE itens ADD COLUMN dano TEXT NOT NULL DEFAULT ''")

                // Adiciona campos acerto e dano na tabela habilidades
                database.execSQL("ALTER TABLE habilidades ADD COLUMN acerto TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE habilidades ADD COLUMN dano TEXT NOT NULL DEFAULT ''")

                // Adiciona campos acerto e dano na tabela magias
                database.execSQL("ALTER TABLE magias ADD COLUMN acerto TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE magias ADD COLUMN dano TEXT NOT NULL DEFAULT ''")
            }
        }

        // ========== MIGRATION 3 -> 4 ==========
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Já está tudo atualizado, apenas incrementa versão
            }
        }

        // ========== MIGRATION 4 -> 5 ==========
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Adiciona campo acerto na tabela itens
                database.execSQL("ALTER TABLE itens ADD COLUMN acerto TEXT NOT NULL DEFAULT ''")
            }
        }

        // ========== MIGRATION 5 -> 6 ==========
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Adiciona campo dinheiro na tabela fichas
                database.execSQL("ALTER TABLE fichas ADD COLUMN dinheiro TEXT NOT NULL DEFAULT '0'")
            }
        }

        // ========== MIGRATION 6 -> 7 ==========
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Adiciona campos de bônus para Fortitude, Reflexos e Vontade na tabela itens
                database.execSQL("ALTER TABLE itens ADD COLUMN bonusFortitude INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE itens ADD COLUMN bonusReflexos INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE itens ADD COLUMN bonusVontade INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rpg_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}