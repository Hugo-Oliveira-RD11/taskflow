package com.taskflow.app

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.taskflow.app.model.TarefaRepository

// ACTIVITY DE EDICAO
// Tela separada que permite ao usuario alterar o titulo e a descricao de uma tarefa.
// E aberta a partir do PendentesFragment ou do ConcluidasFragment quando o usuario
// toca no botao de lapis de qualquer item da lista.
//
// Como recebe dados de outra tela? Via Intent.
// O Fragment passa o 'id' da tarefa como dado extra (putExtra) ao criar a Intent,
// e esta Activity recupera esse id (getIntExtra) para buscar a tarefa no repositorio.
class EditarTarefaActivity : AppCompatActivity() {

    // TAG para identificar os logs desta Activity no Logcat.
    private val TAG = "EditarTarefaActivity"

    // CICLO DE VIDA - onCreate: Activity criada. Aqui carregamos os dados e configuramos a tela.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Define o layout XML desta Activity.
        setContentView(R.layout.activity_editar_tarefa)
        Log.d(TAG, "onCreate: tela de edicao aberta")

        // Recupera o id da tarefa enviado pela Intent.
        // O segundo parametro (-1) e o valor padrao caso o extra nao tenha sido enviado.
        val tarefaId = intent.getIntExtra("tarefaId", -1)

        // Busca a tarefa no repositorio usando o id recebido.
        val tarefa = TarefaRepository.getById(tarefaId)

        // Validacao: se a tarefa nao foi encontrada, exibe uma mensagem e fecha a tela.
        // Isso evita erros caso o id seja invalido.
        if (tarefa == null) {
            Toast.makeText(this, "Tarefa nao encontrada", Toast.LENGTH_SHORT).show()
            // finish() encerra esta Activity e volta para a tela anterior.
            finish()
            return
        }

        // Busca as views pelo id definido no layout XML.
        val edtTitulo    = findViewById<EditText>(R.id.edtTitulo)
        val edtDescricao = findViewById<EditText>(R.id.edtDescricao)
        val btnSalvar    = findViewById<Button>(R.id.btnSalvar)
        val btnCancelar  = findViewById<Button>(R.id.btnCancelar)

        // Preenche os campos de texto com os dados atuais da tarefa.
        // O usuario vera os valores anteriores e podera modificar o que quiser.
        edtTitulo.setText(tarefa.titulo)
        edtDescricao.setText(tarefa.descricao)

        // Configura a barra de titulo da Activity e o botao de voltar na ActionBar.
        supportActionBar?.title = "Editar Tarefa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Listener do botao "Salvar": valida e salva as alteracoes.
        btnSalvar.setOnClickListener {
            // trim() remove espacos em branco extras nas bordas do texto digitado.
            val novoTitulo    = edtTitulo.text.toString().trim()
            val novaDescricao = edtDescricao.text.toString().trim()

            // Nao permite salvar uma tarefa com o titulo vazio.
            if (novoTitulo.isEmpty()) {
                Toast.makeText(this, "O titulo nao pode estar vazio", Toast.LENGTH_SHORT).show()
                // 'return@setOnClickListener' sai apenas do listener, sem fechar a Activity.
                return@setOnClickListener
            }

            // Chama o repositorio para atualizar os dados da tarefa e salvar no dispositivo.
            TarefaRepository.editar(this, tarefaId, novoTitulo, novaDescricao)
            Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "Tarefa $tarefaId editada com sucesso")

            // Fecha esta Activity e volta para o Fragment que a abriu.
            finish()
        }

        // Listener do botao "Cancelar": descarta qualquer alteracao e volta para a tela anterior.
        btnCancelar.setOnClickListener {
            finish()
        }
    }

    // Metodo chamado quando o usuario toca na seta de voltar da ActionBar.
    // Retorna true para indicar que o evento foi tratado por esta Activity.
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // CICLO DE VIDA - onDestroy: Activity destruida ao ser fechada.
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: tela de edicao fechada")
    }
}
