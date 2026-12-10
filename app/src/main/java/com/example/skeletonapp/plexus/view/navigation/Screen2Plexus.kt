package com.example.skeletonapp.plexus.view.navigation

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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.Projetor.StatusProjetor
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus
import com.example.skeletonapp.plexus.viewmodel.ProjetorUi
import com.example.skeletonapp.plexus.viewmodel.ProjetorUiState



private val FundoTopo = Color(0xFF3A1560)
private val FundoMeio = Color(0xFF1A1422)
private val FundoBase = Color(0xFF111014)
private val Vidro = Color(0xFF2A2731)
private val BordaVidro = Color(0x2EFFFFFF)
private val Pilula = Color(0xFF46434E)
private val BordaPilula = Color(0x52FFFFFF)
private val Magenta = Color(0xFFC8109E)
private val Violeta = Color(0xFF8A2BE2)
private val Lavanda = Color(0xFFC4B5FD)
private val Branco = Color.White
private val TextoSuave = Color(0xFFB8B5C1)
private val Verde = Color(0xFF34D399)
private val Amarelo = Color(0xFFFFD43B)
private val Vermelho = Color(0xFFF87171)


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


    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.mensagem) {
        val msg = state.mensagem ?: return@LaunchedEffect
        snackbar.showSnackbar(msg.texto, duration = SnackbarDuration.Short)
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to FundoTopo,
                    0.4f to FundoMeio,
                    1f to FundoBase
                )
            )
            .drawBehind {
                val centro = Offset(size.width / 2f, 0f)
                val raio = size.width * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x4D9D4EDD), Color.Transparent),
                        center = centro,
                        radius = raio
                    ),
                    radius = raio,
                    center = centro
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,

            snackbarHost = {
                SnackbarHost(snackbar) { dados ->
                    val ehErro = state.mensagem?.ehErro == true
                    val forma = RoundedCornerShape(20.dp)
                    Snackbar(
                        snackbarData = dados,
                        containerColor = Vidro,
                        contentColor = Branco,
                        shape = forma,
                        modifier = Modifier
                            .padding(16.dp)
                            .border(1.dp, if (ehErro) Vermelho else Lavanda.copy(alpha = 0.6f), forma)
                    )
                }
            },


            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onVoltar) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Branco)
                        }

                        Spacer(Modifier.weight(1f))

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
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Ligar todos", tint = Branco)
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
            },


            bottomBar = {
                val formaBarra = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                NavigationBar(
                    containerColor = Vidro.copy(alpha = 0.92f),
                    modifier = Modifier
                        .clip(formaBarra)
                        .border(1.dp, BordaVidro, formaBarra)
                ) {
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
                                indicatorColor = Magenta.copy(alpha = 0.55f),
                                unselectedIconColor = TextoSuave,
                                unselectedTextColor = TextoSuave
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
                    Text("Nenhum projetor configurado", color = TextoSuave)
                }
            } else {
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
}


@Composable
private fun BotaoPower(
    projetor: ProjetorUi,
    onToggle: () -> Unit,
) {
    val ligado = projetor.ligado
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
    val corIcone by animateColorAsState(if (ligado) Branco else TextoSuave, tween(300), label = "corIcone")
    val corBorda by animateColorAsState(
        if (ligado) Color(0x80FFFFFF) else BordaPilula, tween(300), label = "corBorda"
    )
    val corStatus by animateColorAsState(corDoStatus(projetor), tween(300), label = "corStatus")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            projetor.dto.nome,
            color = Branco,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp
        )
        if (projetor.dto.local.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(projetor.dto.local, color = TextoSuave, fontSize = 15.sp)
        }

        Spacer(Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center) {

            Box(
                Modifier
                    .size(280.dp)
                    .graphicsLayer {
                        alpha = brilho
                        scaleX = escala
                        scaleY = escala
                    }
                    .background(
                        brush = Brush.radialGradient(listOf(Magenta.copy(alpha = 0.40f), Color.Transparent)),
                        shape = CircleShape
                    )
            )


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
                    .shadow((24 * brilho).dp, CircleShape, ambientColor = Magenta, spotColor = Magenta)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Pilula, Vidro)))
                    .border(1.5.dp, corBorda, CircleShape)
                    .clickable(
                        enabled = !projetor.ocupado,
                        interactionSource = interacao,
                        indication = LocalIndication.current,
                        onClick = onToggle
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = brilho }
                        .background(Brush.linearGradient(listOf(Magenta, Violeta)))
                )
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
    !p.temIp -> Amarelo
    p.ocupado -> Lavanda
    else -> when (p.status) {
        StatusProjetor.LIGADO -> Verde
        StatusProjetor.AQUECENDO, StatusProjetor.RESFRIANDO -> Amarelo
        StatusProjetor.OFFLINE -> Vermelho
        else -> TextoSuave
    }
}