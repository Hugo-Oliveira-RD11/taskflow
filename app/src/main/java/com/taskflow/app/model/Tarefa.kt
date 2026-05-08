package com.taskflow.app.model

// DATA CLASS: tipo especial do Kotlin criado para guardar dados.
// O compilador gera automaticamente equals(), hashCode(), toString() e copy(),
// sem precisar escrever esses metodos manualmente.

// ENTIDADE: representa o objeto principal do sistema.
// Cada instancia de Tarefa corresponde a uma tarefa real criada pelo usuario.
data class Tarefa(

    // Identificador unico gerado pelo repositorio. Nunca muda apos a criacao.
    val id: Int,

    // 'var' permite que o campo seja alterado depois que o objeto foi criado.
    // Isso e necessario para que o usuario possa editar o titulo da tarefa.
    var titulo: String,

    // Descricao com mais detalhes sobre o que precisa ser feito.
    // Tambem usa 'var' para permitir edicao posterior.
    var descricao: String,

    // Indica se a tarefa foi concluida.
    // O valor padrao e false: toda tarefa nova comeca como pendente.
    var concluida: Boolean = false
)
