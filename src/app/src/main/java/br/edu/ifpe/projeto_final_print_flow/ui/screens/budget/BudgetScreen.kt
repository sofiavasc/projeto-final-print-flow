// Limite da tela: criacao e calculo de orcamentos.
package br.edu.ifpe.projeto_final_print_flow.ui.screens.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.edu.ifpe.projeto_final_print_flow.R
import br.edu.ifpe.projeto_final_print_flow.data.repository.PrintFlowRepository
import br.edu.ifpe.projeto_final_print_flow.ui.components.PrintFlowButton
import br.edu.ifpe.projeto_final_print_flow.ui.components.PrintFlowTextField
import br.edu.ifpe.projeto_final_print_flow.ui.format.FieldFormatters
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
    var precoCentavos by remember { mutableLongStateOf(0L) }
    var quantidade by remember { mutableStateOf("") }
    var caracteristicas by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                onValueChange = { cliente = it },
                label = stringResource(id = R.string.client_name_label)
            )
            PrintFlowTextField(
                value = FieldFormatters.formatPhone(telefone),
                onValueChange = { telefone = FieldFormatters.normalizePhone(it).take(11) },
                label = stringResource(id = R.string.client_phone_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                isError = telefone.isNotEmpty() && !FieldFormatters.isValidPhone(telefone)
            )
            PrintFlowTextField(
                value = email,
                onValueChange = { email = it.take(254).trimStart() },
                label = stringResource(id = R.string.client_email_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                isError = email.isNotBlank() && !FieldFormatters.isValidEmail(email)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            PrintFlowTextField(
                value = servico,
                onValueChange = { servico = it },
                label = stringResource(id = R.string.service_label)
            )
            PrintFlowTextField(
                value = FieldFormatters.formatCents(precoCentavos),
                onValueChange = { newValue ->
                    val digits = FieldFormatters.digitsOnly(newValue)
                    precoCentavos = FieldFormatters.centsFromDigits(digits)
                },
                label = stringResource(id = R.string.unit_price_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
            )
            PrintFlowTextField(
                value = quantidade,
                onValueChange = { quantidade = FieldFormatters.digitsOnly(it).take(9) },
                label = stringResource(id = R.string.quantity_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                isError = quantidade.isNotEmpty() && (quantidade.toIntOrNull() ?: 0) <= 0
            )
            PrintFlowTextField(
                value = caracteristicas,
                onValueChange = { caracteristicas = it },
                label = stringResource(id = R.string.characteristics_label)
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
                    val fone = FieldFormatters.normalizePhone(telefone)
                    val emailCliente = email.trim()
                    val nomeServico = servico.trim()
                    val caracteristicasTexto = caracteristicas.trim().ifBlank { nomeServico }

                    val quantidadeInt = quantidade.trim().toIntOrNull()
                    val preco = FieldFormatters.doubleFromCents(precoCentavos)

                    if (clienteNome.isBlank() || fone.isBlank() || nomeServico.isBlank()) {
                        errorMessage = context.getString(R.string.error_fields_required)
                    } else if (!FieldFormatters.isValidPhone(fone)) {
                        errorMessage = context.getString(R.string.error_invalid_phone)
                    } else if (emailCliente.isNotBlank() && !FieldFormatters.isValidEmail(emailCliente)) {
                        errorMessage = context.getString(R.string.error_invalid_email)
                    } else if (quantidadeInt == null || quantidadeInt <= 0) {
                        errorMessage = context.getString(R.string.error_invalid_quantity)
                    } else if (precoCentavos <= 0L) {
                        errorMessage = context.getString(R.string.error_invalid_price)
                    } else {
                        scope.launch {
                            val result = repository.salvarOrcamento(
                                clienteNome = clienteNome,
                                telefone = fone,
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
