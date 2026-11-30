// Limite da tela: criacao e calculo de orcamentos.
package br.edu.ifpe.projeto_final_print_flow.ui.screens.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifpe.projeto_final_print_flow.R
import br.edu.ifpe.projeto_final_print_flow.data.Cliente
import br.edu.ifpe.projeto_final_print_flow.data.Servico
import br.edu.ifpe.projeto_final_print_flow.data.repository.PrintFlowRepository
import br.edu.ifpe.projeto_final_print_flow.ui.components.PrintFlowButton
import br.edu.ifpe.projeto_final_print_flow.ui.components.PrintFlowTextField
import br.edu.ifpe.projeto_final_print_flow.ui.format.FormatUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { PrintFlowRepository(context) }
    val scope = rememberCoroutineScope()
    var cliente by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var servico by remember { mutableStateOf("") }
    var precoUnitario by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("") }
    var caracteristicas by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    var sugestoesClientes by remember { mutableStateOf<List<Cliente>>(emptyList()) }
    var sugestoesServicos by remember { mutableStateOf<List<Servico>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.new_budget_fab)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            PrintFlowTextField(
                value = cliente,
                onValueChange = { 
                    if (it.length <= 50) {
                        cliente = it
                        scope.launch { sugestoesClientes = repository.sugerirClientes(it) }
                    }
                },
                label = stringResource(id = R.string.client_name_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            if (sugestoesClientes.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    sugestoesClientes.forEach { sugerido ->
                        ListItem(
                            headlineContent = { Text(sugerido.nome) },
                            supportingContent = { Text(FormatUtils.formatPhone(sugerido.telefone)) },
                            modifier = Modifier.clickable {
                                cliente = sugerido.nome
                                telefone = FormatUtils.formatPhone(sugerido.telefone)
                                email = sugerido.email
                                sugestoesClientes = emptyList()
                            }
                        )
                    }
                }
            }

            PrintFlowTextField(
                value = telefone,
                onValueChange = { 
                    val unmasked = FormatUtils.unmask(it)
                    if (unmasked.length <= 11) {
                        telefone = FormatUtils.formatPhone(it)
                        sugestoesClientes = emptyList()
                    }
                },
                label = stringResource(id = R.string.client_phone_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )
            )
            PrintFlowTextField(
                value = email,
                onValueChange = { if (it.length <= 50) email = it.trim() },
                label = stringResource(id = R.string.client_email_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    autoCorrect = false
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            PrintFlowTextField(
                value = servico,
                onValueChange = { 
                    if (it.length <= 50) {
                        servico = it
                        scope.launch { sugestoesServicos = repository.sugerirServicos(it) }
                    }
                },
                label = stringResource(id = R.string.service_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
            if (sugestoesServicos.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    sugestoesServicos.forEach { sugerido ->
                        ListItem(
                            headlineContent = { Text(sugerido.nome) },
                            supportingContent = { Text(FormatUtils.formatCurrency(sugerido.precoUnitario)) },
                            modifier = Modifier.clickable {
                                servico = sugerido.nome
                                precoUnitario = FormatUtils.formatCurrency(sugerido.precoUnitario)
                                if (caracteristicas.isBlank()) caracteristicas = sugerido.descricao
                                sugestoesServicos = emptyList()
                            }
                        )
                    }
                }
            }
            PrintFlowTextField(
                value = precoUnitario,
                onValueChange = { input ->
                    val clean = FormatUtils.unmask(input)
                    if (clean.length <= 9) {
                        val doubleValue = clean.toDoubleOrNull() ?: 0.0
                        precoUnitario = if (clean.isEmpty()) "" else FormatUtils.formatCurrency(doubleValue / 100.0)
                    }
                },
                label = stringResource(id = R.string.unit_price_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
            PrintFlowTextField(
                value = quantidade,
                onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 6) quantidade = it },
                label = stringResource(id = R.string.quantity_label),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )
            PrintFlowTextField(
                value = caracteristicas,
                onValueChange = { if (it.length <= 200) caracteristicas = it },
                label = stringResource(id = R.string.characteristics_label),
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(24.dp))

            PrintFlowButton(
                text = stringResource(id = R.string.calculate_save_button),
                onClick = {
                    errorMessage = null
                    val clienteNome = cliente.trim()
                    val foneDesmascarado = FormatUtils.unmask(telefone)
                    val emailCliente = email.trim()
                    val nomeServico = servico.trim()
                    val caracteristicasTexto = caracteristicas.trim().ifBlank { nomeServico }

                    val quantidadeInt = quantidade.trim().toIntOrNull()
                    val preco = FormatUtils.parseCurrencyToDouble(precoUnitario)

                    if (clienteNome.isBlank() || foneDesmascarado.isBlank() || nomeServico.isBlank()) {
                        errorMessage = context.getString(R.string.error_fields_required)
                    } else if (foneDesmascarado.length < 10) {
                        errorMessage = context.getString(R.string.error_invalid_phone)
                    } else if (emailCliente.isNotEmpty() && !FormatUtils.isValidEmail(emailCliente)) {
                        errorMessage = context.getString(R.string.error_invalid_email)
                    } else if (quantidadeInt == null || quantidadeInt <= 0) {
                        errorMessage = context.getString(R.string.error_invalid_quantity)
                    } else if (preco <= 0.0) {
                        errorMessage = context.getString(R.string.error_invalid_price)
                    } else {
                        scope.launch {
                            val result = repository.salvarOrcamento(
                                clienteNome = clienteNome,
                                telefone = foneDesmascarado,
                                email = emailCliente,
                                nomeServico = nomeServico,
                                quantidade = quantidadeInt,
                                caracteristicas = caracteristicasTexto,
                                precoUnitario = preco
                            )
                            if (result.isSuccess) onSaveClick()
                            else errorMessage = context.getString(R.string.error_db)
                        }
                    }
                }
            )
        }
    }
}
