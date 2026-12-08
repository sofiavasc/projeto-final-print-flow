// Limite do modulo: regra de negocio e acesso persistente centralizado.
package br.edu.ifpe.projeto_final_print_flow.data.repository

import android.content.Context
import br.edu.ifpe.projeto_final_print_flow.data.Cliente
import br.edu.ifpe.projeto_final_print_flow.data.Login
import br.edu.ifpe.projeto_final_print_flow.data.Orcamento
import br.edu.ifpe.projeto_final_print_flow.data.Pedido
import br.edu.ifpe.projeto_final_print_flow.data.PrintFlowDatabase
import br.edu.ifpe.projeto_final_print_flow.data.Servico
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import br.edu.ifpe.projeto_final_print_flow.ui.format.FieldFormatters

object PrintFlowStatus {
    const val PENDENTE = "Pendente"
    const val APROVADO = "Aprovado"
    const val EM_PRODUCAO = "Em produção"
    const val FINALIZADO = "Finalizado"
}

class PrintFlowRepository(context: Context) {
    private val database = PrintFlowDatabase.getInstance(context.applicationContext)

    fun observarOrcamentos(): Flow<List<Orcamento>> = database.orcamentoDao().observarTodos()
    fun observarOrcamento(id: Long): Flow<Orcamento?> = database.orcamentoDao().observarPorId(id)
    fun observarPedido(orcamentoId: Long): Flow<Pedido?> = database.pedidoDao().observarPorOrcamento(orcamentoId)
    fun buscarOrcamentos(texto: String): Flow<List<Orcamento>> {
        return if (texto.isBlank()) database.orcamentoDao().observarTodos()
        else database.orcamentoDao().buscarPorClienteOuServico(texto)
    }

    suspend fun inicializarLogin(): Result<Unit> {
        return try {
            val adminExistente = database.loginDao().buscarPorUsuario("admin")
            if (adminExistente == null) {
                database.loginDao().inserir(
                    Login(usuario = "admin", email = "admin@printflow.com", senha = "123456")
                )
            }
            Result.success(Unit)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun validarLogin(usuario: String, email: String, senha: String): Result<Boolean> {
        return try {
            val u = usuario.trim()
            val e = email.trim()
            val s = senha.trim()
            if (u.isBlank() || e.isBlank() || s.isBlank() || !FieldFormatters.isValidEmail(e)) {
                return Result.success(false)
            }
            val login = database.loginDao().validar(u, e, s)
            Result.success(login != null)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun cadastrarLogin(usuario: String, email: String, senha: String): Result<Boolean> {
        return try {
            val u = usuario.trim()
            val e = email.trim()
            val s = senha.trim()
            if (u.isBlank() || e.isBlank() || s.isBlank()) {
                return Result.failure(IllegalArgumentException("Preencha todos os campos obrigatórios."))
            }
            if (!FieldFormatters.isValidEmail(e)) {
                return Result.failure(IllegalArgumentException("Informe um e-mail válido."))
            }
            val existente = database.loginDao().buscarPorUsuarioOuEmail(u, e)
            if (existente != null) {
                return Result.failure(IllegalStateException("Usuário ou e-mail já cadastrado."))
            }
            val id = database.loginDao().inserir(Login(usuario = u, email = e, senha = s))
            if (id > 0) {
                Result.success(true)
            } else {
                Result.failure(IllegalStateException("Erro ao salvar login."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun salvarOrcamento(
        clienteNome: String,
        telefone: String,
        email: String,
        nomeServico: String,
        quantidade: Int,
        caracteristicas: String,
        precoUnitario: Double,
        descricaoServico: String = ""
    ): Result<Long> {
        return try {
            val nomeClienteNormalizado = clienteNome.trim()
            val telefoneNormalizado = FieldFormatters.normalizePhone(telefone)
            val emailNormalizado = email.trim()
            val nomeServicoNormalizado = nomeServico.trim()

            if (nomeClienteNormalizado.isBlank() || nomeServicoNormalizado.isBlank()) {
                return Result.failure(IllegalArgumentException("Preencha todos os campos obrigatórios."))
            }
            if (!FieldFormatters.isValidPhone(telefoneNormalizado)) {
                return Result.failure(IllegalArgumentException("Telefone inválido."))
            }
            if (emailNormalizado.isNotBlank() && !FieldFormatters.isValidEmail(emailNormalizado)) {
                return Result.failure(IllegalArgumentException("E-mail inválido."))
            }
            if (quantidade <= 0 || precoUnitario <= 0.0) {
                return Result.failure(IllegalArgumentException("Quantidade ou preço inválido."))
            }

            val clienteId = database.clienteDao().inserir(
                Cliente(nome = nomeClienteNormalizado, telefone = telefoneNormalizado, email = emailNormalizado)
            )
            val servicoId = database.servicoDao().inserir(
                Servico(
                    nome = nomeServicoNormalizado,
                    descricao = descricaoServico.ifBlank { caracteristicas },
                    precoUnitario = precoUnitario,
                    unidade = "unidade"
                )
            )
            val valor = precoUnitario * quantidade
            val orcamentoId = database.orcamentoDao().inserir(
                Orcamento(
                    cliente = nomeClienteNormalizado,
                    servico = nomeServicoNormalizado,
                    quantidade = quantidade,
                    caracteristicas = caracteristicas,
                    valor = valor,
                    status = PrintFlowStatus.PENDENTE
                )
            )
            if (clienteId <= 0 || servicoId <= 0 || orcamentoId <= 0) {
                Result.failure(IllegalStateException("Falha ao obter IDs persistidos"))
            } else {
                Result.success(orcamentoId)
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun aprovarOrcamento(orcamento: Orcamento): Result<Unit> {
        return try {
            val pedidoExistente = database.pedidoDao().buscarPorOrcamento(orcamento.id)
            if (pedidoExistente == null) {
                database.orcamentoDao().atualizar(
                    orcamento.copy(status = PrintFlowStatus.APROVADO)
                )
                database.pedidoDao().inserir(
                    Pedido(
                        orcamentoId = orcamento.id,
                        data = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                        status = PrintFlowStatus.EM_PRODUCAO
                    )
                )
            }
            Result.success(Unit)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun atualizarStatusPedido(pedido: Pedido, novoStatus: String): Result<Unit> {
        return try {
            database.pedidoDao().atualizar(pedido.copy(status = novoStatus))
            Result.success(Unit)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun buscarTelefoneDoCliente(nome: String): String? {
        return database.clienteDao().buscarPorNome(nome)?.telefone
    }

    suspend fun finalizarPedido(pedido: Pedido, orcamento: Orcamento): Result<Unit> {
        return try {
            database.pedidoDao().atualizar(pedido.copy(status = PrintFlowStatus.FINALIZADO))
            database.orcamentoDao().atualizar(orcamento.copy(status = PrintFlowStatus.FINALIZADO))
            Result.success(Unit)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
}
