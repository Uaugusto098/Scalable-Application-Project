package com.example.skeletonapp.plexus.view.Widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeletonapp.Model.Projetor.StatusProjetor
import com.example.skeletonapp.R



import com.example.skeletonapp.plexus.viewmodel.ProjetorUi
import kotlinx.coroutines.delay




@Composable
fun LogoPlexusAnimada(modifier: Modifier = Modifier) {

    // 1) Entrada: vai de 0 (invisível e menor) até 1 (normal), uma vez ao abrir a tela
    val entrada = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrada.animateTo(1f, tween(DuracaoEntrada, easing = FastOutSlowInEasing))
    }

    val infinita = rememberInfiniteTransition(label = "logoPlexus")

    // 2) Pulso: 0 -> 1 -> 0 sem parar, bem devagar (aura + leve "respiração" da logo)
    val pulso by infinita.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(DuracaoPulso, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulso"
    )

    // 3) Reflexo: posição da faixa de luz, da esquerda (-0.5) até passar da direita (1.5)
    val faixa by infinita.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(DuracaoReflexo, delayMillis = PausaReflexo, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "faixa"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.drawBehind {
            // Aura roxa atrás da logo: acende junto com a entrada e depois pulsa
            val intensidade = entrada.value * (0.25f + 0.35f * pulso)
            val raio = size.maxDimension * 0.6f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CorAura.copy(alpha = intensidade), Color.Transparent),
                    center = center,
                    radius = raio
                ),
                radius = raio
            )
        }
    ) {
        Image(
            painter = painterResource(R.drawable.plexus),
            contentDescription = "Plexus",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()   // altura segue a proporção da imagem: sem espaço sobrando
                .graphicsLayer {
                    val e = entrada.value
                    val respiro = 1f + 0.02f * pulso          // cresce 2% e volta, devagar
                    alpha = e
                    scaleX = (0.85f + 0.15f * e) * respiro
                    scaleY = (0.85f + 0.15f * e) * respiro
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    if (entrada.value < 1f) return@drawWithContent  // reflexo só depois da entrada
                    val largura = size.width * 0.25f
                    val x = size.width * faixa
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            start = Offset(x - largura, 0f),
                            end = Offset(x + largura, size.height)
                        ),
                        blendMode = BlendMode.SrcAtop  // pinta só por cima da logo, não do fundo
                    )
                }
        )
    }
}

@Composable
fun TextLightPlexus(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.width(150.dp).height(46.dp),
        placeholder = { Text(text = label, fontSize = 7.sp) },
        singleLine = true,
        textStyle = TextStyle(fontSize = 7.sp),
        leadingIcon = { Icon(Icons.Outlined.Router, contentDescription = null) },
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            // fundo: preto translúcido, um pouco mais fechado quando em foco
            focusedContainerColor   = Preto.copy(alpha = 0.80f),
            unfocusedContainerColor = Preto.copy(alpha = 0.60f),

            // borda: roxo forte em foco, roxo apagado parado
            focusedBorderColor   = Roxo,
            unfocusedBorderColor = Roxo.copy(alpha = 0.45f),

            // texto digitado: branco
            focusedTextColor   = Branco,
            unfocusedTextColor = Branco,
            cursorColor        = RoxoClaro,

            // ícone
            focusedLeadingIconColor   = RoxoClaro,
            unfocusedLeadingIconColor = Lavanda.copy(alpha = 0.7f),

            // placeholder: branco suave, para não competir com o texto digitado
            focusedPlaceholderColor   = Branco.copy(alpha = 0.45f),
            unfocusedPlaceholderColor = Branco.copy(alpha = 0.65f),


            focusedLabelColor   = RoxoClaro,
            unfocusedLabelColor = Lavanda
        )
    )
}

 fun textoDoStatus(p: ProjetorUi): String = when {
    !p.temIp -> "CONFIGURE O IP"
    p.ocupado -> "ENVIANDO..."
    else -> p.status.texto.uppercase()
}
 fun corDoStatus(p: ProjetorUi): Color = when {
    !p.temIp -> Amarelo
    p.ocupado -> Lavanda
    else -> when (p.status) {
        StatusProjetor.LIGADO -> Verde
        StatusProjetor.AQUECENDO, StatusProjetor.RESFRIANDO -> Amarelo
        StatusProjetor.OFFLINE -> Vermelho
        else -> TextoSuave
    }
}

@Composable
 fun BotaoPower(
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
@Composable
 fun Assinatura() {

    // Começa quando a logo está quase terminando de entrar
    val progresso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((DuracaoEntrada * 0.6f).toLong())
        progresso.animateTo(1f, tween(DuracaoAssinatura, easing = FastOutSlowInEasing))
    }
    val p = progresso.value

    // Letras "abrem" de 2sp até o espaçamento final
    val espacamento = (2f + (EspacamentoLetras - 2f) * p).sp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.graphicsLayer {
            alpha = p
            translationY = (1f - p) * 10.dp.toPx()   // sobe 10dp enquanto aparece
        }
    ) {
        // Linha da esquerda: some na ponta de fora, roxa perto do texto
        Box(
            Modifier
                .width(LarguraLinha * p)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Color.Transparent, CorAura)))
        )

        Text(
            text = TextoAssinatura,
            style = TextStyle(
                brush = Brush.horizontalGradient(listOf(Color.White, Lavanda)),
                fontSize = TamanhoTextoAssinatura,
                fontWeight = FontWeight.Light,
                letterSpacing = espacamento
            ),
            // o espaçamento também entra depois da última letra: compensa para ficar centralizado
            modifier = Modifier.padding(start = espacamento.value.dp)
        )

        // Linha da direita: espelho da esquerda
        Box(
            Modifier
                .width(LarguraLinha * p)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(CorAura, Color.Transparent)))
        )
    }
}