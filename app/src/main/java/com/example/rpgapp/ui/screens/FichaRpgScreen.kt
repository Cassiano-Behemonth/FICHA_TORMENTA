package com.example.rpgapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.math.cos
import androidx.compose.ui.text.style.TextAlign
import com.example.rpgapp.utils.DiceRoller

@Composable
fun FichaRpgScreen(
    onSalvar: () -> Unit,
    onInventario: () -> Unit,
    onDescricao: () -> Unit,
    onPericias: () -> Unit,
    viewModel: com.example.rpgapp.viewmodel.FichaViewModel,
    onThemeChange: () -> Unit = {}
) {
    val ficha by viewModel.ficha.collectAsState()

    var nome by remember { mutableStateOf("") }
    var forca by remember { mutableStateOf("10") }
    var destreza by remember { mutableStateOf("10") }
    var constituicao by remember { mutableStateOf("10") }
    var inteligencia by remember { mutableStateOf("10") }
    var sabedoria by remember { mutableStateOf("10") }
    var carisma by remember { mutableStateOf("10") }
    var nivel by remember { mutableStateOf("1") }
    var xp by remember { mutableStateOf("0") }
    var vidaAtual by remember { mutableStateOf("") }
    var vidaMax by remember { mutableStateOf("") }
    var manaAtual by remember { mutableStateOf("") }
    var manaMax by remember { mutableStateOf("") }
    var deslocamento by remember { mutableStateOf("9m") }
    var tamanho by remember { mutableStateOf("Médio") }
    var dinheiro by remember { mutableStateOf("0") }

    // Coleta os bônus calculados automaticamente dos itens
    val bonusDefesa by viewModel.bonusTotalDefesa.collectAsState()
    val bonusFortitude by viewModel.bonusTotalFortitude.collectAsState()
    val bonusReflexos by viewModel.bonusTotalReflexos.collectAsState()
    val bonusVontade by viewModel.bonusTotalVontade.collectAsState()

    LaunchedEffect(ficha) {
        ficha?.let {
            nome = it.nome
            forca = it.forca.toString()
            destreza = it.destreza.toString()
            constituicao = it.constituicao.toString()
            inteligencia = it.inteligencia.toString()
            sabedoria = it.sabedoria.toString()
            carisma = it.carisma.toString()
            nivel = it.nivel.toString()
            xp = it.xp.toString()
            vidaAtual = it.vidaAtual.toString()
            vidaMax = it.vidaMax.toString()
            manaAtual = it.manaAtual.toString()
            manaMax = it.manaMax.toString()
            deslocamento = it.deslocamento
            tamanho = it.tamanho
            dinheiro = it.dinheiro
        }
    }

    LaunchedEffect(nome, forca, destreza, constituicao, inteligencia, sabedoria, carisma, nivel, xp, vidaAtual, vidaMax, manaAtual, manaMax, deslocamento, tamanho, dinheiro) {
        kotlinx.coroutines.delay(1000)
        viewModel.salvarFichaCompleta(
            nome, forca, destreza, constituicao, inteligencia, sabedoria, carisma,
            nivel, xp, vidaAtual, vidaMax, manaAtual, manaMax, deslocamento, tamanho, dinheiro
        )
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Ficha", "Perícias", "Inventário", "Habilidades", "Magias", "Descrição")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedTab) {
        pagerState.animateScrollToPage(selectedTab)
    }

    LaunchedEffect(pagerState.currentPage) {
        selectedTab = pagerState.currentPage
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> FichaTab(
                    nome, forca, destreza, constituicao, inteligencia, sabedoria, carisma,
                    nivel, xp, vidaAtual, vidaMax, manaAtual, manaMax, deslocamento, tamanho, dinheiro,
                    bonusDefesa, bonusFortitude, bonusReflexos, bonusVontade,
                    onNomeChange = { nome = it },
                    onForcaChange = { forca = it },
                    onDestrezaChange = { destreza = it },
                    onConstituicaoChange = { constituicao = it },
                    onInteligenciaChange = { inteligencia = it },
                    onSabedoriaChange = { sabedoria = it },
                    onCarismaChange = { carisma = it },
                    onNivelChange = { nivel = it },
                    onXpChange = { xp = it },
                    onVidaAtualChange = { vidaAtual = it },
                    onVidaMaxChange = { vidaMax = it },
                    onManaAtualChange = { manaAtual = it },
                    onManaMaxChange = { manaMax = it },
                    onDeslocamentoChange = { deslocamento = it },
                    onTamanhoChange = { tamanho = it },
                    onDinheiroChange = { dinheiro = it },
                    ficha = ficha,
                    viewModel = viewModel,
                    onThemeChange = onThemeChange
                )
                1 -> PericiasScreen(onBack = {}, viewModel = viewModel)
                2 -> InventarioScreen(onBack = {}, viewModel = viewModel)
                3 -> HabilidadesScreen(onBack = {}, viewModel = viewModel)
                4 -> MagiasScreen(onBack = {}, viewModel = viewModel)
                5 -> DescricaoScreen(onBack = {}, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FichaTab(
    nome: String, forca: String, destreza: String, constituicao: String,
    inteligencia: String, sabedoria: String, carisma: String,
    nivel: String, xp: String, vidaAtual: String, vidaMax: String,
    manaAtual: String, manaMax: String, deslocamento: String, tamanho: String, dinheiro: String,
    bonusDefesaCalculado: Int, bonusFortitudeCalculado: Int, bonusReflexosCalculado: Int, bonusVontadeCalculado: Int,
    onNomeChange: (String) -> Unit,
    onForcaChange: (String) -> Unit,
    onDestrezaChange: (String) -> Unit,
    onConstituicaoChange: (String) -> Unit,
    onInteligenciaChange: (String) -> Unit,
    onSabedoriaChange: (String) -> Unit,
    onCarismaChange: (String) -> Unit,
    onNivelChange: (String) -> Unit,
    onXpChange: (String) -> Unit,
    onVidaAtualChange: (String) -> Unit,
    onVidaMaxChange: (String) -> Unit,
    onManaAtualChange: (String) -> Unit,
    onManaMaxChange: (String) -> Unit,
    onDeslocamentoChange: (String) -> Unit,
    onTamanhoChange: (String) -> Unit,
    onDinheiroChange: (String) -> Unit,
    ficha: com.example.rpgapp.data.entity.FichaEntity?,
    viewModel: com.example.rpgapp.viewmodel.FichaViewModel,
    onThemeChange: () -> Unit
) {
    var historicoRolagens by remember { mutableStateOf<List<String>>(emptyList()) }
    var dadoCustom by remember { mutableStateOf("") }
    var showDiceAnimation by remember { mutableStateOf(false) }
    var diceResult by remember { mutableStateOf(0) }
    var diceFaces by remember { mutableStateOf(20) }

    // Calcula defesas com os bônus dos itens
    val defesaTotal = remember(ficha, bonusDefesaCalculado) {
        10 + (ficha?.modDestreza() ?: 0) + bonusDefesaCalculado
    }
    val fortitudeTotal = remember(ficha, bonusFortitudeCalculado) {
        10 + (ficha?.modConstituicao() ?: 0) + bonusFortitudeCalculado
    }
    val reflexosTotal = remember(ficha, bonusReflexosCalculado) {
        10 + (ficha?.modDestreza() ?: 0) + bonusReflexosCalculado
    }
    val vontadeTotal = remember(ficha, bonusVontadeCalculado) {
        10 + (ficha?.modSabedoria() ?: 0) + bonusVontadeCalculado
    }

    val defesaBonusIcon = if (bonusDefesaCalculado > 0) "🛡️ +$bonusDefesaCalculado" else ""
    val fortitudeBonusIcon = if (bonusFortitudeCalculado > 0) "💪 +$bonusFortitudeCalculado" else ""
    val reflexosBonusIcon = if (bonusReflexosCalculado > 0) "⚡ +$bonusReflexosCalculado" else ""
    val vontadeBonusIcon = if (bonusVontadeCalculado > 0) "🧠 +$bonusVontadeCalculado" else ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ PERSONAGEM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = nome,
                    onValueChange = onNomeChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Nome do personagem") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "💰",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    OutlinedTextField(
                        value = dinheiro,
                        onValueChange = onDinheiroChange,
                        label = { Text("Tibares (T$)", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("0") }
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ ATRIBUTOS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AtributoField("FOR", forca, onForcaChange, ficha?.modForca() ?: 0, Modifier.weight(1f))
                    AtributoField("DES", destreza, onDestrezaChange, ficha?.modDestreza() ?: 0, Modifier.weight(1f))
                    AtributoField("CON", constituicao, onConstituicaoChange, ficha?.modConstituicao() ?: 0, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AtributoField("INT", inteligencia, onInteligenciaChange, ficha?.modInteligencia() ?: 0, Modifier.weight(1f))
                    AtributoField("SAB", sabedoria, onSabedoriaChange, ficha?.modSabedoria() ?: 0, Modifier.weight(1f))
                    AtributoField("CAR", carisma, onCarismaChange, ficha?.modCarisma() ?: 0, Modifier.weight(1f))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ DEFESAS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DefesaDisplay("Defesa", defesaTotal, defesaBonusIcon, Modifier.weight(1f))
                    DefesaDisplay("Fort", fortitudeTotal, fortitudeBonusIcon, Modifier.weight(1f))
                    DefesaDisplay("Ref", reflexosTotal, reflexosBonusIcon, Modifier.weight(1f))
                    DefesaDisplay("Vont", vontadeTotal, vontadeBonusIcon, Modifier.weight(1f))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ RECURSOS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecursoField("PV Atual", vidaAtual, onVidaAtualChange, Modifier.weight(1f))
                    RecursoField("PV Máx", vidaMax, onVidaMaxChange, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecursoField("PM Atual", manaAtual, onManaAtualChange, Modifier.weight(1f))
                    RecursoField("PM Máx", manaMax, onManaMaxChange, Modifier.weight(1f))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ INFORMAÇÕES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecursoField("Nível", nivel, onNivelChange, Modifier.weight(1f))
                    RecursoField("XP", xp, onXpChange, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecursoField("Desloc.", deslocamento, onDeslocamentoChange, Modifier.weight(1f))
                    RecursoField("Tamanho", tamanho, onTamanhoChange, Modifier.weight(1f))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("▸ ROLAGEM DE DADOS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 6, 8, 10, 12, 20).forEach { faces ->
                        Button(onClick = {
                            diceFaces = faces
                            diceResult = (1..faces).random()
                            showDiceAnimation = true
                            historicoRolagens = listOf("d$faces = $diceResult") + historicoRolagens.take(4)
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                            Text("d$faces", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = dadoCustom, onValueChange = { dadoCustom = it }, label = { Text("Ex: 2d6+3", fontSize = 12.sp) }, modifier = Modifier.weight(1f), singleLine = true)
                    Button(onClick = {
                        val (resultado, texto) = DiceRoller.rolarCustom(dadoCustom)
                        if (resultado > 0) {
                            diceResult = resultado
                            diceFaces = 20
                            showDiceAnimation = true
                            historicoRolagens = listOf(texto) + historicoRolagens.take(4)
                        }
                    }) { Text("Rolar") }
                }
                if (historicoRolagens.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Últimas Rolagens:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    historicoRolagens.forEach { rolagem ->
                        Text("▹ $rolagem", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        OutlinedButton(onClick = onThemeChange, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
            Text("🎨 TROCAR TEMA", fontWeight = FontWeight.Bold)
        }
    }

    if (showDiceAnimation) {
        DiceRollAnimation(result = diceResult, faces = diceFaces, onDismiss = { showDiceAnimation = false })
    }
}

@Composable
fun AtributoField(label: String, value: String, onValueChange: (String) -> Unit, modificador: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(value = value, onValueChange = { if (it.length <= 2) onValueChange(it) }, modifier = Modifier.fillMaxWidth(), singleLine = true, textStyle = LocalTextStyle.current.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center))
        Text(text = if (modificador >= 0) "+$modificador" else "$modificador", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DefesaDisplay(label: String, valor: Int, bonusIcon: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = valor.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (bonusIcon.isNotEmpty()) {
                    Text(
                        text = bonusIcon,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun RecursoField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(value = value, onValueChange = { if (it.length <= 10) onValueChange(it) }, label = { Text(label, fontSize = 12.sp) }, modifier = modifier, singleLine = true, textStyle = LocalTextStyle.current.copy(fontSize = 16.sp))
}

@Composable
fun DiceRollAnimation(result: Int, faces: Int, onDismiss: () -> Unit) {
    var isAnimating by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1500)
        isAnimating = false
        delay(800)
        onDismiss()
    }
    Dialog(onDismissRequest = {}) {
        Card(modifier = Modifier.size(200.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (isAnimating) {
                    AnimatedDice(faces = faces)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(text = result.toString(), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "d$faces", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedDice(faces: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "dice")
    val rotation by infiniteTransition.animateFloat(initialValue = 0f, targetValue = 360f, animationSpec = infiniteRepeatable(animation = tween(800, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "rotation")
    Canvas(modifier = Modifier.size(100.dp)) {
        val radius = size.minDimension / 3
        rotate(rotation) {
            drawCircle(color = Color.Red, radius = radius, center = center)
            val dotRadius = radius / 8
            drawCircle(color = Color.White, radius = dotRadius, center = center)
        }
    }
}