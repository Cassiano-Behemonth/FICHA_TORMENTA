package com.example.rpgapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "itens")
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fichaId: Long = 0,

    val nome: String,
    val quantidade: String = "1",
    val descricao: String = "",
    val slots: Int = 1,
    val bonusDefesa: Int = 0,
    val bonusAtributo: String = "",
    val tipo: String = "Geral",
    val acerto: String = "",
    val dano: String = ""
) {
    fun slotsTotal(): Int {
        val qtd = quantidade.toIntOrNull() ?: 1
        return qtd * slots
    }

    fun temBonusDefesa(): Boolean = bonusDefesa != 0
    fun temBonusAtributo(): Boolean = bonusAtributo.isNotBlank()

    fun parseBonusAtributo(): Pair<String, Int>? {
        if (!temBonusAtributo()) return null
        val regex = Regex("(FOR|DES|CON|INT|SAB|CAR)([+\\-])(\\d+)")
        val match = regex.find(bonusAtributo) ?: return null
        val atributo = match.groupValues[1]
        val sinal = match.groupValues[2]
        val valor = match.groupValues[3].toIntOrNull() ?: 0
        val valorFinal = if (sinal == "-") -valor else valor
        return Pair(atributo, valorFinal)
    }

    fun formatarBonusAtributo(): String {
        val bonus = parseBonusAtributo() ?: return ""
        val (attr, valor) = bonus
        val sinal = if (valor >= 0) "+" else ""
        return "$attr $sinal$valor"
    }

    fun formatarBonusDefesa(): String {
        if (!temBonusDefesa()) return ""
        val sinal = if (bonusDefesa >= 0) "+" else ""
        return "Defesa $sinal$bonusDefesa"
    }

    fun formatarTodosBonus(): String {
        val bonus = mutableListOf<String>()
        if (temBonusDefesa()) bonus.add(formatarBonusDefesa())
        if (temBonusAtributo()) bonus.add(formatarBonusAtributo())
        return bonus.joinToString(", ")
    }
}