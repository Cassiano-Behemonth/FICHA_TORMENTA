package com.example.rpgapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fichas")
data class FichaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // ========== ATRIBUTOS (Tormenta 20) ==========
    val forca: Int = 10,
    val destreza: Int = 10,
    val constituicao: Int = 10,
    val inteligencia: Int = 10,
    val sabedoria: Int = 10,
    val carisma: Int = 10,

    // ========== RECURSOS ==========
    val vidaAtual: Int = 0,
    val vidaMax: Int = 0,
    val manaAtual: Int = 0,
    val manaMax: Int = 0,

    // ========== PROGRESSÃO ==========
    val nivel: Int = 1,
    val xp: Int = 0,

    // ========== DEFESAS (bônus adicionais) ==========
    val bonusDefesa: Int = 0,
    val bonusFortitude: Int = 0,
    val bonusReflexos: Int = 0,
    val bonusVontade: Int = 0,

    // ========== OUTROS ==========
    val deslocamento: String = "9m",
    val tamanho: String = "Médio",
    val penalidade_armadura: Int = 0,
    val limiteCargaBonus: Int = 0,

    // ========== INFORMAÇÕES DO PERSONAGEM ==========
    val nome: String = "",
    val jogador: String = "",
    val raca: String = "",
    val origem: String = "",
    val divindade: String = "",
    val classes: String = "", // Ex: "Guerreiro 5, Paladino 3"

    // ========== DESCRITIVOS ==========
    val aparencia: String = "",
    val personalidade: String = "",
    val historia: String = "",
    val anotacoes: String = ""
) {
    // ========== CÁLCULOS AUTOMÁTICOS ==========

    // Modificadores de atributos
    fun modForca(): Int = (forca - 10) / 2
    fun modDestreza(): Int = (destreza - 10) / 2
    fun modConstituicao(): Int = (constituicao - 10) / 2
    fun modInteligencia(): Int = (inteligencia - 10) / 2
    fun modSabedoria(): Int = (sabedoria - 10) / 2
    fun modCarisma(): Int = (carisma - 10) / 2

    // Defesas (10 + mod + bônus)
    fun defesa(): Int = 10 + modDestreza() + bonusDefesa
    fun fortitude(): Int = 10 + modConstituicao() + bonusFortitude
    fun reflexos(): Int = 10 + modDestreza() + bonusReflexos
    fun vontade(): Int = 10 + modSabedoria() + bonusVontade

    // Limite de carga (FOR + bônus)
    fun limiteCarga(): Int = forca + limiteCargaBonus

    // Formatar modificador com sinal (+/-)
    fun formatarMod(valor: Int): String {
        return if (valor >= 0) "+$valor" else "$valor"
    }
}