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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.UiStateGeral
import com.example.skeletonapp.plexus.view.Widgets.TextLightPlexus


private val Preto = Color(0xFF07060D)
private val FundoBarra = Color(0xFF120A20)
private val FundoCard = Color(0xFF16102A)
private val Roxo = Color(0xFF7C3AED)
private val Lavanda = Color(0xFFC4B5FD)
private val Branco = Color.White
private val Verde = Color(0xFF22C55E)
private val Cinza = Color(0xFF6B7280)


// Cada aba = um projetor. Os endereços OSC são exemplos: troque pelos que o seu receptor espera.
private data class AbaBottom(
    val titulo: String,
    val icone: ImageVector,
    val oscLigar: String,
    val oscDesligar: String,
)

private val abasProjetores = listOf(
    AbaBottom("Projetor Esquerda", Icons.Filled.Videocam, "/projetor/esquerda/on", "/projetor/esquerda/off"),
    AbaBottom("Projetor Central", Icons.Filled.Videocam, "/projetor/central/on", "/projetor/central/off"),
    AbaBottom("Projetor Direita", Icons.Filled.Videocam, "/projetor/direita/on", "/projetor/direita/off"),
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenProjetores(
    state: UiStateGeral,
    OscClick: (String) -> Unit,
    onVoltar: () -> Unit,
    onIpChange: (String) -> Unit = {},
    onPortChange: (String) -> Unit = {},
) {
    val focusManager = LocalFocusManager.current
    var abaSelecionada by remember { mutableIntStateOf(0) }
    var InputsMode by remember { mutableStateOf(false) }

    val rotacaoEngrenagem by animateFloatAsState(
        targetValue = if (InputsMode) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotacaoEngrenagem"
    )

    var ipTeste by remember { mutableStateOf("") }
    var portTeste by remember { mutableStateOf("") }




























    // Estado ligado/desligado de cada projetor (um por aba)
    val ligados = remember { mutableStateListOf(*Array(abasProjetores.size) { false }) }


        Scaffold(
            containerColor = Preto,

            // ---------- BARRA DE CIMA: voltar + título + IP + PORTA ----------
            topBar = {
                Surface(color = FundoBarra) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        // Título centralizado de verdade (sem offset fixo)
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
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar",
                                    tint = Branco
                                )
                            }

                            Spacer(Modifier.weight(1f))


                            AnimatedVisibility(
                                visible = InputsMode,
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.width(180.dp)) {
                                        TextLightPlexus(
                                            value = portTeste,
                                            onValueChange = {portTeste=it},
                                            label = "IP",
                                            placeholder = "Digite o IP aqui"
                                        )
                                    }

                                    Box(Modifier.width(150.dp)) {
                                        TextLightPlexus(
                                            value = ipTeste,
                                            onValueChange = { ipTeste=it} ,
                                            label = "PORTA",
                                            placeholder = "Digite a porta aqui"
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                }
                            }


                            IconButton(onClick = {
                                InputsMode = !InputsMode
                                if (!InputsMode) focusManager.clearFocus()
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
            // ---------- BARRA DE BAIXO: os 3 projetores ----------
            bottomBar = {
                NavigationBar(containerColor = FundoBarra) {
                    abasProjetores.forEachIndexed { indice, aba ->
                        NavigationBarItem(
                            selected = abaSelecionada == indice,
                            onClick = {
                                abaSelecionada = indice
                                focusManager.clearFocus()
                            },
                            icon = {
                                // bolinha verde no ícone quando aquele projetor está ligado
                                BadgedBox(badge = { if (ligados[indice]) Badge(containerColor = Verde) }) {
                                    Icon(aba.icone, contentDescription = aba.titulo)
                                }
                            },
                            label = { Text(aba.titulo) },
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

            // ---------- CONTEÚDO: só o botão de power da aba atual ----------
            Crossfade(
                targetState = abaSelecionada,
                animationSpec = tween(250),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "trocaAba"
            ) { indice ->
                val aba = abasProjetores[indice]
                BotaoPower(
                    nome = aba.titulo,
                    ligado = ligados[indice],
                    onToggle = {
                        focusManager.clearFocus()
                        val novo = !ligados[indice]
                        ligados[indice] = novo
                        OscClick(if (novo) aba.oscLigar else aba.oscDesligar)
                    }
                )
            }
        }
    }



@Composable
private fun BotaoPower(
    nome: String,
    ligado: Boolean,
    onToggle: () -> Unit,
) {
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
    val corStatus by animateColorAsState(if (ligado) Verde else Cinza, tween(300), label = "corStatus")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            nome.uppercase(),
            color = Lavanda,
            fontWeight = FontWeight.Light,
            letterSpacing = 4.sp,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center) {
            // halo roxo que aparece quando está ligado
            Box(
                Modifier
                    .size(270.dp)
                    .graphicsLayer {
                        alpha = brilho
                        scaleX = escala
                        scaleY = escala
                    }
                    .background(
                        brush = Brush.radialGradient(
                            listOf(
                                Roxo.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // o botão em si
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
                        interactionSource = interacao,
                        indication = LocalIndication.current,
                        onClick = onToggle
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = if (ligado) "Desligar $nome" else "Ligar $nome",
                    tint = corIcone,
                    modifier = Modifier.size(110.dp)
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // status embaixo do botão
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(corStatus, CircleShape)
            )

            Spacer(Modifier.width(10.dp))
            Text(
                text = if (ligado) "LIGADO" else "DESLIGADO",
                color = corStatus,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 6.sp
            )
        }
    }
}


// Preview para ver no Android Studio sem rodar no tablet
@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun PreviewScreenProjetores() {
    ScreenProjetores(state = UiStateGeral(), OscClick = {}, onVoltar = {})
}