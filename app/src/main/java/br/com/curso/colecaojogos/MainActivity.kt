package br.com.curso.colecaojogos

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.curso.colecaojogos.data.local.Jogo
import br.com.curso.colecaojogos.data.local.JogoDatabase
import kotlinx.coroutines.launch

class JogoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = JogoDatabase.getDatabase(application)
    private val dao = db.jogoDao()

    // Lista reativa que vigia o banco em tempo real
    val jogos = dao.listarTodos()

    fun salvar(nome: String, plataforma: String) {
        viewModelScope.launch {
            dao.inserir(Jogo(nome = nome, plataforma = plataforma))
        }
    }

    fun deletar(jogo: Jogo) {
        viewModelScope.launch {
            dao.deletar(jogo)
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GamerCollectionTheme {
                ColecaoApp()
            }
        }
    }
}

/**
 * Tema customizado Gamer para a listagem
 */
@Composable
fun GamerCollectionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF00E676),
            secondary = Color(0xFF00B0FF),
            background = Color(0xFF0A0A0A),
            surface = Color(0xFF1A1A1A)
        ),
        content = content
    )
}

@Composable
fun ColecaoApp(viewModel: JogoViewModel = viewModel()) {
    var nomeJogo by remember { mutableStateOf("") }
    var plataforma by remember { mutableStateOf("PC") }

    // Coleta o fluxo reativo convertendo em Estado do Compose
    val listaJogos by viewModel.jogos.collectAsState(initial = emptyList())

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E))
    )

    Box(modifier = Modifier.fillMaxSize().background(backgroundGradient)) {
        Column(modifier = Modifier.padding(20.dp).fillMaxSize()) {
            Text(
                text = "GAME BACKLOG",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 2.sp
            )

            Text(
                text = "GERENCIE SUA COLEÇÃO OFFLINE",
                fontSize = 12.sp,
                color = Color(0xFF00E676),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Formulário de Cadastro
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = nomeJogo,
                        onValueChange = { nomeJogo = it },
                        label = { Text("Nome do Jogo") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Gray,
                            focusedBorderColor = Color(0xFF00E676)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Chips Seletores de Plataforma
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("PC", "PS5", "XBOX", "SWITCH").forEach { p ->
                            FilterChip(
                                selected = plataforma == p,
                                onClick = { plataforma = p },
                                label = { Text(p) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF00B0FF),
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botão de Adição
                    Button(
                        onClick = {
                            if (nomeJogo.isNotEmpty()) {
                                viewModel.salvar(nomeJogo, plataforma)
                                nomeJogo = "" // Reseta o campo
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ADICIONAR À LISTA", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Lista Reciclável Otimizada (LazyColumn)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(listaJogos, key = { it.id }) { jogo ->
                    GameCard(jogo) { viewModel.deletar(jogo) }
                }
            }
        }
    }
}

/**
 * Cartão customizado de representação da Coleção
 */
@Composable
fun GameCard(jogo: Jogo, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.padding(vertical = 6.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(16.dp)
    ) {
        ListItem(
            headlineContent = {
                Text(jogo.nome, fontWeight = FontWeight.Bold, color = Color.White)
            },
            supportingContent = {
                Text(jogo.plataforma, color = Color.Gray, fontSize = 12.sp)
            },
            leadingContent = {
                // Ícone Condicional de acordo com o console
                val icon = when(jogo.plataforma) {
                    "PC" -> Icons.Default.Computer
                    "PS5" -> Icons.Default.Gamepad
                    "XBOX" -> Icons.Default.VideogameAsset
                    else -> Icons.Default.SportsEsports
                }
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFF00B0FF),
                    modifier = Modifier.size(32.dp)
                )
            },
            trailingContent = {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}
