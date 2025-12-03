package com.example.rpgapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rpgapp.data.AppDatabase
import com.example.rpgapp.data.entity.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FichaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val fichaDao = database.fichaDao()
    private val periciaDao = database.periciaDao()
    private val itemDao = database.itemDao()
    private val habilidadeDao = database.habilidadeDao()
    private val magiaDao = database.magiaDao()

    val ficha: StateFlow<FichaEntity?> = fichaDao.getFicha()
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _fichaId = MutableStateFlow(0L)
    val fichaId: StateFlow<Long> = _fichaId

    val pericias: StateFlow<List<PericiaEntity>> = fichaId
        .flatMapLatest { id ->
            if (id > 0) periciaDao.getPericiasFromFicha(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val itens: StateFlow<List<ItemEntity>> = fichaId
        .flatMapLatest { id ->
            if (id > 0) itemDao.getItensFromFicha(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val habilidades: StateFlow<List<HabilidadeEntity>> = fichaId
        .flatMapLatest { id ->
            if (id > 0) habilidadeDao.getHabilidadesFromFicha(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val magias: StateFlow<List<MagiaEntity>> = fichaId
        .flatMapLatest { id ->
            if (id > 0) magiaDao.getMagiasFromFicha(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Calcula bônus totais dos itens automaticamente
    val bonusTotalDefesa: StateFlow<Int> = itens
        .map { lista -> lista.sumOf { it.bonusDefesa } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val bonusTotalFortitude: StateFlow<Int> = itens
        .map { lista -> lista.sumOf { it.bonusFortitude } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val bonusTotalReflexos: StateFlow<Int> = itens
        .map { lista -> lista.sumOf { it.bonusReflexos } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val bonusTotalVontade: StateFlow<Int> = itens
        .map { lista -> lista.sumOf { it.bonusVontade } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    init {
        viewModelScope.launch {
            ficha.collect { fichaAtual ->
                if (fichaAtual != null) {
                    _fichaId.value = fichaAtual.id
                } else {
                    val novaFichaId = fichaDao.insertFicha(FichaEntity())
                    _fichaId.value = novaFichaId
                }
            }
        }
    }

    fun salvarFichaCompleta(
        nome: String,
        forca: String,
        destreza: String,
        constituicao: String,
        inteligencia: String,
        sabedoria: String,
        carisma: String,
        nivel: String,
        xp: String,
        vidaAtual: String,
        vidaMax: String,
        manaAtual: String,
        manaMax: String,
        deslocamento: String,
        tamanho: String,
        dinheiro: String
    ) {
        viewModelScope.launch {
            val fichaAtual = ficha.value ?: FichaEntity()
            fichaDao.updateFicha(
                fichaAtual.copy(
                    nome = nome,
                    forca = forca.toIntOrNull() ?: 10,
                    destreza = destreza.toIntOrNull() ?: 10,
                    constituicao = constituicao.toIntOrNull() ?: 10,
                    inteligencia = inteligencia.toIntOrNull() ?: 10,
                    sabedoria = sabedoria.toIntOrNull() ?: 10,
                    carisma = carisma.toIntOrNull() ?: 10,
                    nivel = nivel.toIntOrNull() ?: 1,
                    xp = xp.toIntOrNull() ?: 0,
                    vidaAtual = vidaAtual.toIntOrNull() ?: 0,
                    vidaMax = vidaMax.toIntOrNull() ?: 0,
                    manaAtual = manaAtual.toIntOrNull() ?: 0,
                    manaMax = manaMax.toIntOrNull() ?: 0,
                    deslocamento = deslocamento,
                    tamanho = tamanho,
                    dinheiro = dinheiro
                )
            )
        }
    }

    fun atualizarDefesas(
        bonusDefesa: Int,
        bonusFortitude: Int,
        bonusReflexos: Int,
        bonusVontade: Int
    ) {
        viewModelScope.launch {
            val fichaAtual = ficha.value ?: return@launch
            fichaDao.updateFicha(
                fichaAtual.copy(
                    bonusDefesa = bonusDefesa,
                    bonusFortitude = bonusFortitude,
                    bonusReflexos = bonusReflexos,
                    bonusVontade = bonusVontade
                )
            )
        }
    }

    fun salvarDescricao(
        nome: String,
        jogador: String,
        raca: String,
        origem: String,
        divindade: String,
        classes: String,
        aparencia: String,
        personalidade: String,
        historia: String,
        anotacoes: String
    ) {
        viewModelScope.launch {
            val fichaAtual = ficha.value ?: return@launch
            fichaDao.updateFicha(
                fichaAtual.copy(
                    nome = nome,
                    jogador = jogador,
                    raca = raca,
                    origem = origem,
                    divindade = divindade,
                    classes = classes,
                    aparencia = aparencia,
                    personalidade = personalidade,
                    historia = historia,
                    anotacoes = anotacoes
                )
            )
        }
    }

    fun adicionarPericia(nome: String, atributo: String) {
        viewModelScope.launch {
            periciaDao.insertPericia(
                PericiaEntity(
                    fichaId = fichaId.value,
                    nome = nome,
                    atributo = atributo
                )
            )
        }
    }

    fun adicionarPericiaPadrao() {
        val periciasPadrao = listOf(
            PericiaEntity(fichaId = fichaId.value, nome = "Acrobacia", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Adestramento", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Atletismo", atributo = "FOR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Atuação", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Cavalgar", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Conhecimento", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Cura", atributo = "SAB"),
            PericiaEntity(fichaId = fichaId.value, nome = "Diplomacia", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Enganação", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Furtividade", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Guerra", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Iniciativa", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Intimidação", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Intuição", atributo = "SAB"),
            PericiaEntity(fichaId = fichaId.value, nome = "Investigação", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Jogatina", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Ladinagem", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Luta", atributo = "FOR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Misticismo", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Nobreza", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Obter Informação", atributo = "CAR"),
            PericiaEntity(fichaId = fichaId.value, nome = "Ofício", atributo = "INT"),
            PericiaEntity(fichaId = fichaId.value, nome = "Percepção", atributo = "SAB"),
            PericiaEntity(fichaId = fichaId.value, nome = "Pontaria", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Reflexos", atributo = "DES"),
            PericiaEntity(fichaId = fichaId.value, nome = "Religião", atributo = "SAB"),
            PericiaEntity(fichaId = fichaId.value, nome = "Sobrevivência", atributo = "SAB"),
            PericiaEntity(fichaId = fichaId.value, nome = "Vontade", atributo = "SAB")
        )

        viewModelScope.launch {
            periciasPadrao.forEach { pericia ->
                periciaDao.insertPericia(pericia)
            }
        }
    }

    fun atualizarPericia(pericia: PericiaEntity) {
        viewModelScope.launch {
            periciaDao.updatePericia(pericia)
        }
    }

    fun deletarPericia(pericia: PericiaEntity) {
        viewModelScope.launch {
            periciaDao.deletePericia(pericia)
        }
    }

    fun adicionarItem(
        nome: String,
        quantidade: String,
        descricao: String,
        slots: Int,
        bonusDefesa: Int,
        bonusFortitude: Int,
        bonusReflexos: Int,
        bonusVontade: Int,
        bonusAtributo: String,
        tipo: String,
        acerto: String,
        dano: String
    ) {
        viewModelScope.launch {
            itemDao.insertItem(
                ItemEntity(
                    fichaId = fichaId.value,
                    nome = nome,
                    quantidade = quantidade,
                    descricao = descricao,
                    slots = slots,
                    bonusDefesa = bonusDefesa,
                    bonusFortitude = bonusFortitude,
                    bonusReflexos = bonusReflexos,
                    bonusVontade = bonusVontade,
                    bonusAtributo = bonusAtributo,
                    tipo = tipo,
                    acerto = acerto,
                    dano = dano
                )
            )
        }
    }

    fun atualizarItem(item: ItemEntity) {
        viewModelScope.launch {
            itemDao.updateItem(item)
        }
    }

    fun deletarItem(item: ItemEntity) {
        viewModelScope.launch {
            itemDao.deleteItem(item)
        }
    }

    fun adicionarHabilidade(
        nome: String,
        categoria: String,
        descricao: String,
        custoPM: Int,
        requisitos: String,
        acao: String,
        alcance: String,
        duracao: String,
        acerto: String,
        dano: String
    ) {
        viewModelScope.launch {
            habilidadeDao.insertHabilidade(
                HabilidadeEntity(
                    fichaId = fichaId.value,
                    nome = nome,
                    categoria = categoria,
                    descricao = descricao,
                    custoPM = custoPM,
                    requisitos = requisitos,
                    acao = acao,
                    alcance = alcance,
                    duracao = duracao,
                    acerto = acerto,
                    dano = dano
                )
            )
        }
    }

    fun atualizarHabilidade(habilidade: HabilidadeEntity) {
        viewModelScope.launch {
            habilidadeDao.updateHabilidade(habilidade)
        }
    }

    fun deletarHabilidade(habilidade: HabilidadeEntity) {
        viewModelScope.launch {
            habilidadeDao.deleteHabilidade(habilidade)
        }
    }

    fun adicionarMagia(
        nome: String,
        escola: String,
        circulo: Int,
        execucao: String,
        alcance: String,
        area: String,
        duracao: String,
        resistencia: String,
        atributoChave: String,
        efeito: String,
        componentes: String,
        acerto: String,
        dano: String
    ) {
        viewModelScope.launch {
            magiaDao.insertMagia(
                MagiaEntity(
                    fichaId = fichaId.value,
                    nome = nome,
                    escola = escola,
                    circulo = circulo,
                    execucao = execucao,
                    alcance = alcance,
                    area = area,
                    duracao = duracao,
                    resistencia = resistencia,
                    atributoChave = atributoChave,
                    efeito = efeito,
                    componentes = componentes,
                    acerto = acerto,
                    dano = dano
                )
            )
        }
    }

    fun atualizarMagia(magia: MagiaEntity) {
        viewModelScope.launch {
            magiaDao.updateMagia(magia)
        }
    }

    fun deletarMagia(magia: MagiaEntity) {
        viewModelScope.launch {
            magiaDao.deleteMagia(magia)
        }
    }
}