package com.example.rpgapp.data.dao

import androidx.room.*
import com.example.rpgapp.data.entity.HabilidadeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabilidadeDao {

    // ========== CONSULTAS ==========

    /**
     * Obtém todas as habilidades de uma ficha, ordenadas por categoria e nome
     */
    @Query("SELECT * FROM habilidades WHERE fichaId = :fichaId ORDER BY categoria, nome")
    fun getHabilidadesFromFicha(fichaId: Long): Flow<List<HabilidadeEntity>>

    /**
     * Obtém habilidades por categoria específica
     */
    @Query("SELECT * FROM habilidades WHERE fichaId = :fichaId AND categoria = :categoria ORDER BY nome")
    fun getHabilidadesPorCategoria(fichaId: Long, categoria: String): Flow<List<HabilidadeEntity>>

    /**
     * Obtém apenas poderes (habilidades com custo de PM > 0)
     */
    @Query("SELECT * FROM habilidades WHERE fichaId = :fichaId AND custoPM > 0 ORDER BY nome")
    fun getPoderes(fichaId: Long): Flow<List<HabilidadeEntity>>

    /**
     * Obtém apenas habilidades passivas (sem custo de PM)
     */
    @Query("SELECT * FROM habilidades WHERE fichaId = :fichaId AND custoPM = 0 ORDER BY categoria, nome")
    fun getHabilidadesPassivas(fichaId: Long): Flow<List<HabilidadeEntity>>

    /**
     * Busca habilidades por nome
     */
    @Query("SELECT * FROM habilidades WHERE fichaId = :fichaId AND nome LIKE '%' || :busca || '%' ORDER BY nome")
    fun buscarHabilidades(fichaId: Long, busca: String): Flow<List<HabilidadeEntity>>

    /**
     * Conta total de habilidades
     */
    @Query("SELECT COUNT(*) FROM habilidades WHERE fichaId = :fichaId")
    fun contarHabilidades(fichaId: Long): Flow<Int>

    // ========== INSERÇÃO ==========

    /**
     * Insere uma nova habilidade
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabilidade(habilidade: HabilidadeEntity): Long

    /**
     * Insere múltiplas habilidades de uma vez
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabilidades(habilidades: List<HabilidadeEntity>)

    // ========== ATUALIZAÇÃO ==========

    /**
     * Atualiza uma habilidade existente
     */
    @Update
    suspend fun updateHabilidade(habilidade: HabilidadeEntity)

    // ========== EXCLUSÃO ==========

    /**
     * Deleta uma habilidade específica
     */
    @Delete
    suspend fun deleteHabilidade(habilidade: HabilidadeEntity)

    /**
     * Deleta todas as habilidades de uma ficha
     */
    @Query("DELETE FROM habilidades WHERE fichaId = :fichaId")
    suspend fun deleteAllFromFicha(fichaId: Long)

    /**
     * Deleta todas as habilidades de uma categoria específica
     */
    @Query("DELETE FROM habilidades WHERE fichaId = :fichaId AND categoria = :categoria")
    suspend fun deleteCategoria(fichaId: Long, categoria: String)
}