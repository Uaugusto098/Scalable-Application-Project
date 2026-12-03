package com.example.skeletonapp.plexus.view.Widgets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Router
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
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
import com.example.skeletonapp.R
import kotlinx.coroutines.delay


//PALETAS DO OUTLINEDTEXT
private val Preto       = Color(0xFF07060D)  // preto quase puro, com leve fundo violeta
private val Roxo        = Color(0xFF4C1D95)  // roxo principal, escuro (borda em foco)
private val RoxoClaro   = Color(0xFF7C3AED)  // destaques: cursor, ícone ativo
private val Lavanda     = Color(0xFF8B5CF6)  // detalhes suaves: ícone parado, label
private val Branco      = Color(0xFFFFFFFF)  // texto



//CONFIGURAÇÕES DO LOGO PLEXUS
 const val TamanhoLogo = 0.55f      // logo ocupa 55% da tela (em pé ou deitado)
private const val DuracaoEntrada = 1400    // ms da animação de entrada
private const val DuracaoPulso = 2800      // ms para a aura acender (e o mesmo para apagar)
private const val DuracaoReflexo = 3200    // ms para a faixa de luz atravessar a logo
private const val PausaReflexo = 1800      // ms de pausa entre um reflexo e outro
private val CorAura = Color(0xFF7C3AED)    // roxo do brilho atrás da logo


private const val TextoAssinatura = "NOELANDIA"
 val EspacoLogoTexto = 20.dp        // distância entre a logo e o texto
private val TamanhoTextoAssinatura = 16.sp
private const val EspacamentoLetras = 8f   // espaçamento final entre as letras (em sp)
private val LarguraLinha = 48.dp           // tamanho de cada linha ao lado do texto
private const val DuracaoAssinatura = 1100 // ms da animação do texto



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

            // label (se usar label = { ... })
            focusedLabelColor   = RoxoClaro,
            unfocusedLabelColor = Lavanda
        )
    )
}

@Composable
 fun AssinaturaNoelandia() {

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