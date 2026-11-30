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
            if (u.isBlank() || e.isBlank() || s.isBlank()) {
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
            val clienteExistente = database.clienteDao().buscarPorNome(clienteNome)
            val clienteId = if (clienteExistente != null) {
                if (clienteExistente.telefone != telefone || clienteExistente.email != email) {
                    database.clienteDao().atualizar(clienteExistente.copy(telefone = telefone, email = email))
                }
                clienteExistente.id
            } else {
                database.clienteDao().inserir(
                    Cliente(nome = clienteNome, telefone = telefone, email = email)
                )
            }

            // Para simplicidade, vamos apenas buscar se o serviço com mesmo nome existe
            // Se existir e o preço for diferente, poderíamos atualizar ou criar novo. 
            // Seguindo o plano de reutilização:
            val servicosExistentes = database.servicoDao().sugerirServicos(nomeServico)
            val servicoExistente = servicosExistentes.find { it.nome.equals(nomeServico, ignoreCase = true) }
            
            val servicoId = if (servicoExistente != null) {
                servicoExistente.id
            } else {
                database.servicoDao().inserir(
                    Servico(
                        nome = nomeServico,
                        descricao = descricaoServico.ifBlank { caracteristicas },
                        precoUnitario = precoUnitario,
                        unidade = "unidade"
                    )
                )
            }

            val valor = precoUnitario * quantidade
            val orcamentoId = database.orcamentoDao().inserir(
                Orcamento(
                    cliente = clienteNome,
                    servico = nomeServico,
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

    suspend fun sugerirClientes(query: String): List<Cliente> {
        return if (query.length < 2) emptyList()
        else database.clienteDao().sugerirClientes(query)
    }

    suspend fun sugerirServicos(query: String): List<Servico> {
        return if (query.length < 2) emptyList()
        else database.servicoDao().sugerirServicos(query)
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
