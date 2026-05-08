package com.taskflow.app.fragment

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.taskflow.app.EditarTarefaActivity
import com.taskflow.app.R
import com.taskflow.app.adapter.TarefaAdapter
import com.taskflow.app.model.TarefaRepository

// FRAGMENT DE TAREFAS PENDENTES
// Um Fragment e como uma "sub-tela" que vive dentro de uma Activity.
// Este Fragment exibe apenas as tarefas que ainda nao foram concluidas.
// Tambem oferece o botao flutuante para adicionar novas tarefas.
class PendentesFragment : Fragment() {

    // TAG para filtrar os logs desta classe no Logcat.
    private val TAG = "PendentesFragment"

    // 'lateinit' indica que o adapter sera inicializado mais tarde (em onViewCreated),
    // mas o Kotlin garante que nunca sera usado antes disso.
    private lateinit var adapter: TarefaAdapter

    // CICLO DE VIDA - onCreate: Fragment criado, mas a view ainda nao existe.
    // Bom lugar para inicializar dados que nao dependem da interface.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Fragment criado")
    }

    // CICLO DE VIDA - onCreateView: aqui inflamos o layout XML do Fragment.
    // Retorna a View raiz que sera exibida na tela.
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: inflando o layout fragment_pendentes")
        // inflate transforma o arquivo XML em um objeto View utilizavel.
        return inflater.inflate(R.layout.fragment_pendentes, container, false)
    }

    // CICLO DE VIDA - onViewCreated: a View ja foi criada e pode ser acessada com seguranca.
    // Aqui configuramos o RecyclerView, o Adapter e todos os listeners da tela.
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: configurando RecyclerView e Adapter")

        // Busca o RecyclerView no layout pelo seu id.
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerPendentes)

        // LinearLayoutManager organiza os itens em uma lista vertical, um abaixo do outro.
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Cria o Adapter passando a lista inicial e os tres callbacks de acao.
        adapter = TarefaAdapter(
            // Carrega apenas as tarefas pendentes do repositorio.
            lista = TarefaRepository.getPendentes().toMutableList(),

            // Callback chamado quando o usuario marca o checkbox de uma tarefa.
            onConcluir = { tarefa ->
                // Inverte o status 'concluida' da tarefa e salva no repositorio.
                TarefaRepository.alternarConcluida(requireContext(), tarefa.id)
                // Atualiza a lista na tela para refletir a mudanca.
                atualizarLista()
                Toast.makeText(requireContext(), "\"${tarefa.titulo}\" concluida!", Toast.LENGTH_SHORT).show()
            },

            // Callback chamado quando o usuario toca no botao X de uma tarefa.
            onExcluir = { tarefa ->
                // Mostra um dialogo de confirmacao antes de excluir.
                AlertDialog.Builder(requireContext())
                    .setTitle("Excluir tarefa")
                    .setMessage("Deseja excluir \"${tarefa.titulo}\"?")
                    .setPositiveButton("Excluir") { _, _ ->
                        // So exclui se o usuario confirmar.
                        TarefaRepository.excluir(requireContext(), tarefa.id)
                        atualizarLista()
                        Toast.makeText(requireContext(), "Tarefa excluida", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            },

            // Callback chamado quando o usuario toca no botao de lapis de uma tarefa.
            onEditar = { tarefa ->
                // Cria uma Intent para abrir a EditarTarefaActivity.
                val intent = Intent(requireContext(), EditarTarefaActivity::class.java)
                // Passa o id da tarefa como dado extra para a proxima Activity.
                // A EditarTarefaActivity vai usar esse id para buscar os dados no repositorio.
                intent.putExtra("tarefaId", tarefa.id)
                startActivity(intent)
            }
        )

        // Conecta o Adapter ao RecyclerView para que ele saiba de onde buscar os itens.
        recyclerView.adapter = adapter

        // Configura o botao flutuante (FAB) que fica no canto inferior direito.
        // Ao ser tocado, abre o dialogo para adicionar uma nova tarefa.
        view.findViewById<FloatingActionButton>(R.id.fabAdicionar).setOnClickListener {
            mostrarDialogAdicionar()
        }
    }

    // CICLO DE VIDA - onResume: Fragment voltou a ser visivel e esta em foco.
    // Chamado tambem ao retornar da EditarTarefaActivity, por isso atualizamos a lista aqui.
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Fragment em foco, atualizando lista")
        atualizarLista()
    }

    // CICLO DE VIDA - onPause: Fragment perdeu o foco (outra tela abriu na frente).
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: Fragment perdeu o foco")
    }

    // CICLO DE VIDA - onStop: Fragment nao esta mais visivel.
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: Fragment nao visivel")
    }

    // CICLO DE VIDA - onDestroyView: a View do Fragment sera destruida.
    // Acontece quando o usuario troca de aba no Bottom Navigation.
    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: View do Fragment destruida")
    }

    // Metodo auxiliar que pede ao Adapter para atualizar a lista exibida.
    // Sempre busca os dados mais recentes direto do repositorio.
    private fun atualizarLista() {
        adapter.atualizarLista(TarefaRepository.getPendentes())
    }

    // Exibe um dialogo com campos de texto para o usuario digitar os dados da nova tarefa.
    private fun mostrarDialogAdicionar() {
        // Infla o layout do dialogo (dialog_tarefa.xml) que contem os campos de texto.
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_tarefa, null)

        // Busca os campos de texto dentro do layout do dialogo.
        val edtTitulo    = dialogView.findViewById<EditText>(R.id.edtTitulo)
        val edtDescricao = dialogView.findViewById<EditText>(R.id.edtDescricao)

        AlertDialog.Builder(requireContext())
            .setTitle("Nova Tarefa")
            .setView(dialogView)
            .setPositiveButton("Adicionar") { _, _ ->
                // trim() remove espacos em branco desnecessarios no inicio e no fim do texto.
                val titulo    = edtTitulo.text.toString().trim()
                val descricao = edtDescricao.text.toString().trim()

                // Valida se o titulo foi preenchido. Nao e permitido criar tarefa sem titulo.
                if (titulo.isNotEmpty()) {
                    TarefaRepository.adicionar(requireContext(), titulo, descricao)
                    atualizarLista()
                    Toast.makeText(requireContext(), "Tarefa adicionada!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "O titulo nao pode estar vazio", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
