package com.example.quizperguntas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizperguntas.ui.theme.QuizPerguntasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                QuizApp()
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    QuizPerguntasTheme {
        Greeting("Android")
    }
}

// DADOS DAS PERGUNTAS
enum class NivelDificuldade {
    FACIL, MEDIO, DIFICIL
}

data class Pergunta(
    val texto: String,
    val opcoes: List<String>,
    val indiceRespostaCorreta: Int,
    val nivel: NivelDificuldade
)

val bancoDePerguntas = listOf(
    Pergunta("Qual é a capital do Brasil?", listOf("Rio de Janeiro", "São Paulo", "Brasília", "Salvador"), 2, NivelDificuldade.FACIL),
    Pergunta("Quantos dias tem uma semana?", listOf("5", "6", "7", "8"), 2, NivelDificuldade.FACIL),
    Pergunta("Qual é a cor do céu em um dia limpo?", listOf("Verde", "Azul", "Vermelho", "Amarelo"), 1, NivelDificuldade.FACIL),

    Pergunta("Quem pintou a Mona Lisa?", listOf("Van Gogh", "Picasso", "Da Vinci", "Michelangelo"), 2, NivelDificuldade.MEDIO),
    Pergunta("Qual o maior planeta do Sistema Solar?", listOf("Terra", "Marte", "Júpiter", "Saturno"), 2, NivelDificuldade.MEDIO),
    Pergunta("Quantos estados tem o Brasil?", listOf("25", "26", "27", "28"), 1, NivelDificuldade.MEDIO),

    Pergunta("De quem é a famosa frase 'Penso, logo existo'?", listOf("Platão", "Descartes", "Sócrates", "Aristóteles"), 1, NivelDificuldade.DIFICIL),
    Pergunta("Qual o elemento químico mais abundante no universo?", listOf("Oxigênio", "Carbono", "Hidrogênio", "Hélio"), 2, NivelDificuldade.DIFICIL),
    Pergunta("Em que ano o homem pisou na lua?", listOf("1965", "1969", "1971", "1973"), 1, NivelDificuldade.DIFICIL)
)

enum class EstadoTela {
    INICIO, QUIZ, RESULTADO
}

// FIM DOS DADOS DAS PERGUNTAS

//MOSTRAR AS TELAS
@Composable
fun QuizApp() {
    var estadoAtual by remember { mutableStateOf(EstadoTela.INICIO) }
    var nivelSelecionado by remember { mutableStateOf(NivelDificuldade.FACIL) }
    var pontuacaoFinal by remember { mutableIntStateOf(0) }
    var totalPerguntas by remember { mutableIntStateOf(0) }

    when (estadoAtual) {
        EstadoTela.INICIO -> {
            PrimeiraTela(
                onIniciarQuiz = { nivel ->
                    nivelSelecionado = nivel
                    estadoAtual = EstadoTela.QUIZ
                }
            )
        }
        EstadoTela.QUIZ -> {
            QuizTela(
                nivel = nivelSelecionado,
                perguntas = bancoDePerguntas,
                onFinalizarQuiz = { pontuacao, total ->
                    pontuacaoFinal = pontuacao
                    totalPerguntas = total
                    estadoAtual = EstadoTela.RESULTADO
                }
            )
        }
        EstadoTela.RESULTADO -> {
            TelaFim(
                pontuacao = pontuacaoFinal,
                total = totalPerguntas,
                onReiniciar = {
                    estadoAtual = EstadoTela.INICIO
                }
            )
        }
    }
}
//FIM DE MOSTRAR AS TELAS

// TELA INICIAL
@Composable
fun PrimeiraTela(onIniciarQuiz: (NivelDificuldade) -> Unit) {
    var nivelEscolhido by remember { mutableStateOf(NivelDificuldade.FACIL) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Super Quiz", fontSize = 32.sp, modifier = Modifier.padding(bottom = 32.dp))
        Text(text = "Escolha a dificuldade:", fontSize = 18.sp, modifier = Modifier.padding(bottom = 16.dp))

        NivelDificuldade.values().forEach { nivel ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
            ) {
                RadioButton(
                    selected = (nivelEscolhido == nivel),
                    onClick = { nivelEscolhido = nivel }
                )
                Text(text = nivel.name)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = { onIniciarQuiz(nivelEscolhido) }) {
            Text("Iniciar Quiz")
        }
    }
}

//FIM DA TELA INICIAL

// TELA DO QUIZ

@Composable
fun QuizTela(
    nivel: NivelDificuldade,
    perguntas: List<Pergunta>,
    onFinalizarQuiz: (pontuacao: Int, total: Int) -> Unit
) {
    val perguntasDoNivel = remember { perguntas.filter { it.nivel == nivel }.shuffled() }

    var indiceAtual by remember { mutableIntStateOf(0) }
    var pontuacao by remember { mutableIntStateOf(0) }
    var opcaoSelecionada by remember { mutableStateOf<Int?>(null) }
    var respostaConfirmada by remember { mutableStateOf(false) }

    val perguntaAtual = perguntasDoNivel[indiceAtual]
    val textoRespostaCorreta = remember(indiceAtual) {
        perguntaAtual.opcoes[perguntaAtual.indiceRespostaCorreta]
    }
    val opcoesEmbaralhadas = remember(indiceAtual) {
        perguntaAtual.opcoes.shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Nível: ${nivel.name}", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(text = "Pontuação: $pontuacao", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Pergunta ${indiceAtual + 1} de ${perguntasDoNivel.size}",
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = perguntaAtual.texto,
            fontSize = 22.sp,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        opcoesEmbaralhadas.forEachIndexed { index, opcao ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = (opcaoSelecionada == index),
                    onClick = {
                        if (!respostaConfirmada) opcaoSelecionada = index
                    }
                )
                Text(text = opcao)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        if (!respostaConfirmada) {
            Button(
                onClick = {
                    respostaConfirmada = true
                    if (opcoesEmbaralhadas[opcaoSelecionada!!] == textoRespostaCorreta) {
                        pontuacao++
                    }
                },
                enabled = opcaoSelecionada != null
            ) {
                Text("Confirmar Resposta")
            }
        } else {
            if (opcoesEmbaralhadas[opcaoSelecionada!!] == textoRespostaCorreta) {
                Text("Resposta Correta!", color = Color.Green, fontSize = 18.sp)
            } else {
                Text("Resposta Incorreta!", color = Color.Red, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (indiceAtual < perguntasDoNivel.size - 1) {
                    indiceAtual++
                    opcaoSelecionada = null
                    respostaConfirmada = false
                } else {
                    onFinalizarQuiz(pontuacao, perguntasDoNivel.size)
                }
            }) {
                Text(if (indiceAtual < perguntasDoNivel.size - 1) "Próxima Pergunta" else "Ver Resultado")
            }
        }
    }
}

// FIM DA TELA DO QUIZ

//TELA FINAL

@Composable
fun TelaFim(pontuacao: Int, total: Int, onReiniciar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Fim do Quiz!", fontSize = 32.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Sua pontuação final foi:", fontSize = 18.sp)
        Text(text = "$pontuacao de $total", fontSize = 48.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        val mensagem = if (pontuacao == total) "Parabéns, você acertou tudo!" else "Tente novamente para melhorar!"
        Text(text = mensagem, fontSize = 18.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onReiniciar) {
            Text("Jogar Novamente")
        }
    }
}

//FINAL DA TELA FINAL

@Preview
@Composable
fun PreviewListaProdutosScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        QuizApp()
    }
}