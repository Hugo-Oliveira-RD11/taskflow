package com.taskflow.app.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.taskflow.app.R
import com.taskflow.app.model.Tarefa

// ADAPTER DO RECYCLERVIEW
// O Adapter e a peca que conecta a lista de dados (List<Tarefa>) aos itens visuais
// exibidos na tela. Para cada posicao da lista, o Adapter infla um layout XML
// e preenche as views com os dados do objeto Tarefa correspondente.
//
// Este Adapter recebe tres funcoes (callbacks) como parametro:
//   onConcluir -> chamada quando o usuario marca/desmarca o checkbox
//   onExcluir  -> chamada quando o usuario toca no botao X
//   onEditar   -> chamada quando o usuario toca no botao de lapis
class TarefaAdapter(
    private var lista: MutableList<Tarefa>,
    private val onConcluir: (Tarefa) -> Unit,
    private val onExcluir: (Tarefa) -> Unit,
    private val onEditar: (Tarefa) -> Unit
) : RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder>() {

    // VIEWHOLDER: guarda referencias para as views de um unico item da lista.
    // Em vez de chamar findViewById toda vez que um item aparece na tela,
    // o RecyclerView reutiliza o ViewHolder ja criado, economizando processamento.
    class TarefaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkConcluida: CheckBox   = itemView.findViewById(R.id.checkConcluida)
        val txtTitulo: TextView        = itemView.findViewById(R.id.txtTitulo)
        val txtDescricao: TextView     = itemView.findViewById(R.id.txtDescricao)
        val btnEditar: ImageButton     = itemView.findViewById(R.id.btnEditar)
        val btnExcluir: ImageButton    = itemView.findViewById(R.id.btnExcluir)
    }

    // onCreateViewHolder: chamado pelo RecyclerView quando precisa criar um novo item visual.
    // Infla o arquivo item_tarefa.xml e devolve um ViewHolder com as referencias das views.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarefaViewHolder {
        // LayoutInflater transforma o arquivo XML em um objeto View utilizavel.
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarefa, parent, false)
        return TarefaViewHolder(view)
    }

    // onBindViewHolder: chamado para preencher os dados de um item especifico.
    // 'position' indica qual indice da lista deve ser exibido neste ViewHolder.
    override fun onBindViewHolder(holder: TarefaViewHolder, position: Int) {
        // Pega o objeto Tarefa na posicao correta da lista.
        val tarefa = lista[position]

        // Preenche o titulo e a descricao nas views de texto do card.
        holder.txtTitulo.text    = tarefa.titulo
        holder.txtDescricao.text = tarefa.descricao

        // Remove o listener antes de setar o estado do checkbox.
        // Isso evita que o evento seja disparado desnecessariamente ao popular o item.
        holder.checkConcluida.setOnCheckedChangeListener(null)
        holder.checkConcluida.isChecked = tarefa.concluida

        // Aplica o efeito de texto tachado no titulo se a tarefa estiver concluida,
        // dando um feedback visual claro ao usuario.
        if (tarefa.concluida) {
            // Adiciona a flag STRIKE_THRU com operador OR bit a bit.
            holder.txtTitulo.paintFlags = holder.txtTitulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            // Remove a flag STRIKE_THRU com operador AND e inversao de bits.
            holder.txtTitulo.paintFlags = holder.txtTitulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Registra o listener do checkbox. Quando o estado muda, chama o callback onConcluir
        // passando a tarefa correspondente para que o Fragment decida o que fazer.
        holder.checkConcluida.setOnCheckedChangeListener { _, _ ->
            onConcluir(tarefa)
        }

        // Ao tocar no botao de lapis, chama o callback onEditar com a tarefa.
        // O Fragment vai abrir a EditarTarefaActivity com o id desta tarefa.
        holder.btnEditar.setOnClickListener {
            onEditar(tarefa)
        }

        // Ao tocar no botao X, chama o callback onExcluir com a tarefa.
        // O Fragment vai mostrar um dialogo de confirmacao antes de excluir.
        holder.btnExcluir.setOnClickListener {
            onExcluir(tarefa)
        }
    }

    // Retorna quantos itens a lista possui.
    // O RecyclerView usa esse numero para saber quantas posicoes existem.
    override fun getItemCount(): Int = lista.size

    // Atualiza o conteudo da lista e notifica o RecyclerView para redesenhar todos os itens.
    // Chamado sempre que os dados mudam (apos adicionar, excluir, concluir ou editar).
    fun atualizarLista(novaLista: List<Tarefa>) {
        lista.clear()
        lista.addAll(novaLista)
        // notifyDataSetChanged avisa o RecyclerView que os dados mudaram
        // e que ele deve redesenhar a lista inteira.
        notifyDataSetChanged()
    }
}
