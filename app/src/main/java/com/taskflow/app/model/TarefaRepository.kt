package com.taskflow.app.model

import android.content.Context

// REPOSITORIO DE TAREFAS
// Objeto singleton responsavel por armazenar e gerenciar todas as tarefas do app.
// Por ser um 'object', existe apenas uma instancia durante toda a execucao do app,
// e todos os Fragments compartilham os mesmos dados.
//
// PERSISTENCIA: usa SharedPreferences para salvar as tarefas no dispositivo.
// Cada tarefa e convertida em uma String no formato: "id|titulo|descricao|concluida"
// A lista inteira e salva como um Set<String> no armazenamento do Android.
object TarefaRepository {

    // Nome do arquivo de preferencias que o Android cria no dispositivo.
    private const val PREFS_NAME = "taskflow_prefs"

    // Chave usada para salvar e recuperar a lista de tarefas.
    private const val KEY_TAREFAS = "tarefas"

    // Chave usada para salvar o proximo id disponivel, garantindo ids unicos.
    private const val KEY_PROXIMO_ID = "proximo_id"

    // Lista mutavel que fica em memoria enquanto o app esta aberto.
    // Todos os Fragments leem e escrevem nessa mesma lista.
    private val tarefas = mutableListOf<Tarefa>()

    // Contador que garante que cada tarefa receba um id unico e crescente.
    private var proximoId = 1

    // CARREGAR: le as tarefas salvas no SharedPreferences e popula a lista em memoria.
    // Deve ser chamado apenas uma vez, quando o app e iniciado (na MainActivity).
    fun carregar(context: Context) {
        // Abre o arquivo de preferencias no modo privado (so o app tem acesso).
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Recupera o valor do proximo id salvo. Se nao houver, comeca do 1.
        proximoId = prefs.getInt(KEY_PROXIMO_ID, 1)

        // Limpa a lista antes de carregar para evitar duplicatas.
        tarefas.clear()

        // Recupera o conjunto de strings salvo. Se nao existir, usa conjunto vazio.
        val salvas = prefs.getStringSet(KEY_TAREFAS, emptySet()) ?: emptySet()

        // Para cada string salva, separa as partes e reconstroi o objeto Tarefa.
        for (linha in salvas) {
            val partes = linha.split("|")

            // Verifica se a linha tem exatamente 4 partes (id, titulo, descricao, concluida).
            // Linhas mal formadas sao ignoradas.
            if (partes.size == 4) {
                tarefas.add(
                    Tarefa(
                        id       = partes[0].toInt(),
                        titulo   = partes[1],
                        descricao = partes[2],
                        concluida = partes[3].toBoolean()
                    )
                )
            }
        }

        // Se o app e aberto pela primeira vez (lista vazia), insere tarefas de exemplo
        // para que o usuario veja algo na tela logo ao abrir.
        if (tarefas.isEmpty()) {
            tarefas.addAll(listOf(
                Tarefa(proximoId++, "Estudar Kotlin", "Revisar data class e lambdas"),
                Tarefa(proximoId++, "Criar layout XML", "Montar o layout do RecyclerView"),
                Tarefa(proximoId++, "Gravar video", "Apresentar o projeto no YouTube", concluida = true)
            ))
            // Salva imediatamente para que as tarefas de exemplo sejam persistidas.
            salvar(context)
        }
    }

    // SALVAR: converte a lista em memoria para strings e persiste no SharedPreferences.
    // E chamado automaticamente apos cada operacao de escrita (adicionar, editar, etc).
    // 'private' porque nenhum outro arquivo precisa chamar esse metodo diretamente.
    private fun salvar(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Transforma cada Tarefa em uma string separada por pipe (|).
        val conjunto = tarefas.map { "${it.id}|${it.titulo}|${it.descricao}|${it.concluida}" }.toSet()

        // Salva os dados usando o editor de preferencias.
        // .apply() salva de forma assincrona, sem travar a interface.
        prefs.edit()
            .putStringSet(KEY_TAREFAS, conjunto)
            .putInt(KEY_PROXIMO_ID, proximoId)
            .apply()
    }

    // Retorna apenas as tarefas que ainda nao foram concluidas.
    // Usado pelo PendentesFragment para montar sua lista.
    fun getPendentes(): List<Tarefa> = tarefas.filter { !it.concluida }

    // Retorna apenas as tarefas que ja foram concluidas.
    // Usado pelo ConcluidasFragment para montar sua lista.
    fun getConcluidas(): List<Tarefa> = tarefas.filter { it.concluida }

    // Busca uma tarefa pelo seu id. Retorna null se nao encontrar.
    // Usado pela EditarTarefaActivity para carregar os dados da tarefa a editar.
    fun getById(id: Int): Tarefa? = tarefas.find { it.id == id }

    // ADICIONAR: cria uma nova Tarefa, incrementa o contador de id e salva.
    fun adicionar(context: Context, titulo: String, descricao: String) {
        // proximoId++ usa o valor atual como id e depois incrementa para o proximo uso.
        tarefas.add(Tarefa(proximoId++, titulo, descricao))
        salvar(context)
    }

    // EXCLUIR: remove da lista a tarefa com o id informado e salva.
    // removeAll percorre a lista e remove todos os elementos que satisfazem a condicao.
    fun excluir(context: Context, id: Int) {
        tarefas.removeAll { it.id == id }
        salvar(context)
    }

    // ALTERNAR CONCLUIDA: muda o status da tarefa de pendente para concluida, ou vice-versa.
    // Usado tanto para concluir uma tarefa (PendentesFragment) quanto para reabri-la (ConcluidasFragment).
    fun alternarConcluida(context: Context, id: Int) {
        val tarefa = tarefas.find { it.id == id }

        // O operador '?' evita erro caso a tarefa nao seja encontrada.
        // O '?: false' e o valor padrao caso tarefa seja null.
        tarefa?.concluida = !(tarefa?.concluida ?: false)
        salvar(context)
    }

    // EDITAR: atualiza o titulo e a descricao de uma tarefa existente e salva.
    fun editar(context: Context, id: Int, novoTitulo: String, novaDescricao: String) {
        val tarefa = tarefas.find { it.id == id }
        tarefa?.titulo    = novoTitulo
        tarefa?.descricao = novaDescricao
        salvar(context)
    }
}
