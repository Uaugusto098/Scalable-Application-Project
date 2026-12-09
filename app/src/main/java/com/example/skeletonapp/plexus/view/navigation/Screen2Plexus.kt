package com.example.skeletonapp.plexus.view.navigation

import ProjetorUi
import ProjetorUiState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.Projetor.StatusProjetor
import com.example.skeletonapp.Model.api.ProjetoresDTO
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus



private val Preto = Color(0xFF07060D)
private val FundoBarra = Color(0xFF120A20)
private val FundoCard = Color(0xFF16102A)
private val Roxo = Color(0xFF7C3AED)
private val Lavanda = Color(0xFFC4B5FD)
private val Branco = Color.White
private val Verde = Color(0xFF22C55E)
private val Ambar = Color(0xFFF59E0B)
private val Vermelho = Color(0xFFEF4444)
private val Cinza = Color(0xFF6B7280)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenProjetores(
    state: ProjetorUiState,
    onVoltar: () -> Unit,
    onLigar: (String) -> Unit,
    onDesligar: (String) -> Unit,
    onLigarTodos: () -> Unit,
    onIpChange: (nome: String, ip: String) -> Unit,
    onSenhaChange: (nome: String, senha: String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var abaSelecionada by remember { mutableIntStateOf(0) }
    var inputsMode by remember { mutableStateOf(false) }

    // se a lista diminuir (JSON mudou), não deixa a aba apontar para um projetor que não existe
    val indice = abaSelecionada.coerceIn(0, (state.projetores.size - 1).coerceAtLeast(0))
    val selecionado = state.projetores.getOrNull(indice)

    val rotacaoEngrenagem by animateFloatAsState(
        targetValue = if (inputsMode) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotacaoEngrenagem"
    )

    // ---------- Snackbar: sucesso e erro dos comandos ----------
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.mensagem) {
        val msg = state.mensagem ?: return@LaunchedEffect
        snackbar.showSnackbar(msg.texto, duration = SnackbarDuration.Short)
    }

    Scaffold(
        containerColor = Preto,

        snackbarHost = {
            SnackbarHost(snackbar) { dados ->
                val ehErro = state.mensagem?.ehErro == true
                val forma = RoundedCornerShape(12.dp)
                Snackbar(
                    snackbarData = dados,
                    containerColor = if (ehErro) Color(0xFF2A0A12) else FundoCard,
                    contentColor = Branco,
                    shape = forma,
                    modifier = Modifier
                        .padding(16.dp)
                        .border(1.dp, (if (ehErro) Vermelho else Roxo).copy(alpha = 0.6f), forma)
                )
            }
        },

        // ---------- BARRA DE CIMA: voltar + título + ligar todos + IP/senha ----------
        topBar = {
            Surface(color = FundoBarra) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Text(
                        "PROJETORES",
                        color = Branco,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 6.sp,
                        fontSize = 20.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onVoltar) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Branco)
                        }

                        Spacer(Modifier.weight(1f))

                        // IP e senha do projetor da aba selecionada
                        AnimatedVisibility(
                            visible = inputsMode && selecionado != null,
                            enter = expandHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                expandFrom = Alignment.End
                            ) + slideInHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetX = { it / 3 }
                            ) + fadeIn(animationSpec = tween(durationMillis = 250, delayMillis = 50)),
                            exit = shrinkHorizontally(
                                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                                shrinkTowards = Alignment.End
                            ) + slideOutHorizontally(
                                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                                targetOffsetX = { it / 3 }
                            ) + fadeOut(animationSpec = tween(durationMillis = 150))
                        ) {
                            if (selecionado != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextLightPlexus(
                                        value = selecionado.dto.ip,
                                        onValueChange = { onIpChange(selecionado.dto.nome, it) },
                                        label = "IP",
                                        placeholder = "IP do ${selecionado.dto.nome}"
                                    )
                                    TextLightPlexus(
                                        value = selecionado.dto.senha.orEmpty(),
                                        onValueChange = { onSenhaChange(selecionado.dto.nome, it) },
                                        label = "SENHA",
                                        placeholder = "Senha PJLink (opcional)"
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                            }
                        }

                        IconButton(onClick = onLigarTodos) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Ligar todos", tint = Lavanda)
                        }

                        IconButton(onClick = {
                            inputsMode = !inputsMode
                            if (!inputsMode) focusManager.clearFocus()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = Branco,
                                modifier = Modifier.graphicsLayer { rotationZ = rotacaoEngrenagem }
                            )
                        }
                    }
                }
            }
        },

        // ---------- BARRA DE BAIXO: uma aba por projetor ----------
        bottomBar = {
            NavigationBar(containerColor = FundoBarra) {
                state.projetores.forEachIndexed { i, projetor ->
                    NavigationBarItem(
                        selected = indice == i,
                        onClick = {
                            abaSelecionada = i
                            focusManager.clearFocus()
                        },
                        icon = {
                            BadgedBox(badge = {
                                if (projetor.status == StatusProjetor.LIGADO) Badge(containerColor = Verde)
                            }) {
                                Icon(Icons.Filled.Videocam, contentDescription = projetor.dto.nome)
                            }
                        },
                        label = { Text(projetor.dto.nome) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Branco,
                            selectedTextColor = Branco,
                            indicatorColor = Roxo,
                            unselectedIconColor = Lavanda.copy(alpha = 0.6f),
                            unselectedTextColor = Lavanda.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        if (state.projetores.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhum projetor configurado", color = Lavanda)
            }
        } else {
            // ---------- CONTEÚDO: botão de power do projetor da aba ----------
            Crossfade(
                targetState = indice,
                animationSpec = tween(250),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "trocaAba"
            ) { i ->
                val projetor = state.projetores.getOrNull(i)
                if (projetor != null) {
                    BotaoPower(
                        projetor = projetor,
                        onToggle = {
                            focusManager.clearFocus()
                            if (projetor.ligado) onDesligar(projetor.dto.nome)
                            else onLigar(projetor.dto.nome)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun BotaoPower(
    projetor: ProjetorUi,
    onToggle: () -> Unit,
) {
    val ligado = projetor.status
    val emTransicao = projetor.ocupado ||
            projetor.status == StatusProjetor.AQUECENDO ||
            projetor.status == StatusProjetor.RESFRIANDO

    val interacao = remember { MutableInteractionSource() }
    val pressionado by interacao.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (pressionado) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "escala"
    )
    val brilho by animateFloatAsState(if (ligado) 1f else 0f, tween(400), label = "brilho")
    val corFundo by animateColorAsState(if (ligado) Roxo else FundoCard, tween(300), label = "corFundo")
    val corIcone by animateColorAsState(if (ligado) Branco else Cinza, tween(300), label = "corIcone")
    val corBorda by animateColorAsState(
        if (ligado) Lavanda else Cinza.copy(alpha = 0.4f), tween(300), label = "corBorda"
    )
    val corStatus by animateColorAsState(corDoStatus(projetor), tween(300), label = "corStatus")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            projetor.dto.nome.uppercase(),
            color = Lavanda,
            fontWeight = FontWeight.Light,
            letterSpacing = 4.sp,
            fontSize = 16.sp
        )
        if (projetor.dto.local.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(projetor.dto.local, color = Lavanda.copy(alpha = 0.6f), fontSize = 13.sp)
        }

        Spacer(Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center) {
            // halo roxo quando ligado
            Box(
                Modifier
                    .size(270.dp)
                    .graphicsLayer {
                        alpha = brilho
                        scaleX = escala
                        scaleY = escala
                    }
                    .background(
                        brush = Brush.radialGradient(listOf(Roxo.copy(alpha = 0.45f), Color.Transparent)),
                        shape = CircleShape
                    )
            )

            // anel girando enquanto envia, aquece ou resfria
            if (emTransicao) {
                CircularProgressIndicator(
                    modifier = Modifier.size(224.dp),
                    color = Lavanda,
                    strokeWidth = 3.dp
                )
            }

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .graphicsLayer {
                        scaleX = escala
                        scaleY = escala
                    }
                    .clip(CircleShape)
                    .background(corFundo)
                    .border(3.dp, corBorda, CircleShape)
                    .clickable(
                        enabled = !projetor.ocupado,
                        interactionSource = interacao,
                        indication = LocalIndication.current,
                        onClick = onToggle
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = if (ligado) "Desligar ${projetor.dto.nome}" else "Ligar ${projetor.dto.nome}",
                    tint = corIcone,
                    modifier = Modifier.size(110.dp)
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(corStatus, CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = textoDoStatus(projetor),
                color = corStatus,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 6.sp
            )
        }
    }
}

private fun textoDoStatus(p: ProjetorUi): String = when {
    !p.temIp -> "CONFIGURE O IP"
    p.ocupado -> "ENVIANDO..."
    else -> p.status.texto.uppercase()
}

private fun corDoStatus(p: ProjetorUi): Color = when {
    !p.temIp -> Ambar
    p.ocupado -> Lavanda
    else -> when (p.status) {
        StatusProjetor.LIGADO -> Verde
        StatusProjetor.AQUECENDO, StatusProjetor.RESFRIANDO -> Ambar
        StatusProjetor.OFFLINE -> Vermelho
        else -> Cinza
    }
}


// Preview com dados de exemplo
@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun PreviewScreenProjetores() {
    ScreenProjetores(
        state = ProjetorUiState(
            projetores = listOf(
                ProjetorUi(ProjetoresDTO("Projetor Esquerda", "192.168.50.31", "Fachada"), StatusProjetor.LIGADO),
                ProjetorUi(ProjetoresDTO("Projetor Central", "192.168.50.32"), StatusProjetor.AQUECENDO),
                ProjetorUi(ProjetoresDTO("Projetor Direita", ""), StatusProjetor.DESCONHECIDO),
            )
        ),
        onVoltar = {}, onLigar = {}, onDesligar = {}, onLigarTodos = {},
        onIpChange = { _, _ -> }, onSenhaChange = { _, _ -> }
    )
}