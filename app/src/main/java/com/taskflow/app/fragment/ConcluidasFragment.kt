package com.taskflow.app.fragment

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.taskflow.app.EditarTarefaActivity
import com.taskflow.app.R
import com.taskflow.app.adapter.TarefaAdapter
import com.taskflow.app.model.TarefaRepository

// FRAGMENT DE TAREFAS CONCLUIDAS
// Exibe apenas as tarefas que ja foram marcadas como concluidas.
// O usuario pode reabrir uma tarefa (desmarcando o checkbox), editar ou excluir.
// Este Fragment nao possui o botao de adicionar, pois novas tarefas sempre
// comecam como pendentes.
class ConcluidasFragment : Fragment() {

    // TAG para identificar os logs desta classe no Logcat.
    private val TAG = "ConcluidasFragment"

    // Adapter inicializado posteriormente em onViewCreated.
    private lateinit var adapter: TarefaAdapter

    // CICLO DE VIDA - onCreate: Fragment criado, view ainda nao existe.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Fragment criado")
    }

    // CICLO DE VIDA - onCreateView: infla o layout XML do Fragment.
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: inflando o layout fragment_concluidas")
        return inflater.inflate(R.layout.fragment_concluidas, container, false)
    }

    // CICLO DE VIDA - onViewCreated: View pronta, configura RecyclerView e Adapter.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: configurando RecyclerView de concluidas")

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerConcluidas)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Cria o Adapter com a lista de tarefas concluidas e os callbacks de acao.
        adapter = TarefaAdapter(
            lista = TarefaRepository.getConcluidas().toMutableList(),

            // Callback do checkbox: neste Fragment, desmarcar a tarefa a reenvia para pendentes.
            onConcluir = { tarefa ->
                // alternarConcluida muda o status de true para false, devolvendo a tarefa.
                TarefaRepository.alternarConcluida(requireContext(), tarefa.id)
                atualizarLista()
                Toast.makeText(requireContext(), "\"${tarefa.titulo}\" voltou para pendentes", Toast.LENGTH_SHORT).show()
            },

            // Callback do botao X: mostra confirmacao e exclui a tarefa.
            onExcluir = { tarefa ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Excluir tarefa")
                    .setMessage("Deseja excluir \"${tarefa.titulo}\"?")
                    .setPositiveButton("Excluir") { _, _ ->
                        TarefaRepository.excluir(requireContext(), tarefa.id)
                        atualizarLista()
                        Toast.makeText(requireContext(), "Tarefa excluida", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            },

            // Callback do botao de lapis: abre a EditarTarefaActivity passando o id da tarefa.
            onEditar = { tarefa ->
                val intent = Intent(requireContext(), EditarTarefaActivity::class.java)
                intent.putExtra("tarefaId", tarefa.id)
                startActivity(intent)
            }
        )

        recyclerView.adapter = adapter
    }

    // CICLO DE VIDA - onResume: Fragment voltou ao foco.
    // Atualiza a lista para refletir mudancas feitas na EditarTarefaActivity.
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Fragment em foco, atualizando lista")
        atualizarLista()
    }

    // CICLO DE VIDA - onPause: Fragment perdeu o foco.
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: Fragment perdeu foco")
    }

    // CICLO DE VIDA - onStop: Fragment saiu da tela completamente.
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: Fragment nao visivel")
    }

    // CICLO DE VIDA - onDestroyView: View destruida ao trocar de aba.
    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: View do Fragment destruida")
    }

    // Pede ao Adapter para recarregar a lista com os dados mais atuais do repositorio.
    private fun atualizarLista() {
        adapter.atualizarLista(TarefaRepository.getConcluidas())
    }
}
