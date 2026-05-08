package com.taskflow.app

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.taskflow.app.fragment.ConcluidasFragment
import com.taskflow.app.fragment.PendentesFragment
import com.taskflow.app.model.TarefaRepository

// ACTIVITY PRINCIPAL
// E o ponto de entrada do aplicativo. Todas as telas sao controladas a partir daqui
// Ela nao exibe conteudo diretamente: apenas gerencia o Bottom Navigation e decide
// qual Fragment deve aparecer no container central da tela
class MainActivity : AppCompatActivity() {

    // TAG usada para identificar os logs desta classe no Logcat
    // Permite filtrar as mensagens ao depurar o app
    private val TAG = "MainActivity"

    // CICLO DE VIDA - onCreate: primeiro metodo chamado quando a Activity e criada
    // Aqui definimos o layout, carregamos os dados e configuramos a navegacao
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Define qual arquivo XML sera usado como layout desta Activity
        setContentView(R.layout.activity_main)
        Log.d(TAG, "onCreate: Activity criada e layout definido")

        // Carrega as tarefas salvas no SharedPreferences para a memoria
        // Isso precisa ser feito uma unica vez, antes de qualquer Fragment ser exibido
        TarefaRepository.carregar(this)

        // Exibe o Fragment de tarefas pendentes como tela inicial do app
        carregarFragment(PendentesFragment())

        // Busca o componente BottomNavigationView pelo seu id no layout XML.
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        // Define o que acontece quando o usuario toca em um item do Bottom Navigation
        // Cada item tem um id unico definido no arquivo bottom_nav_menu.xml
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // Se o item selecionado for "Pendentes", carrega o PendentesFragment
                R.id.nav_pendentes  -> { carregarFragment(PendentesFragment()); true }

                // Se o item selecionado for "Concluidas", carrega o ConcluidasFragment
                R.id.nav_concluidas -> { carregarFragment(ConcluidasFragment()); true }

                // Para qualquer outro caso (nao esperado), retorna false (nao seleciona)
                else -> false
            }
        }
    }

    // Metodo auxiliar que substitui o Fragment exibido no container central.
    // O FragmentManager gerencia a pilha de Fragments e aplica a troca na tela.
    private fun carregarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            // replace substitui qualquer Fragment atual pelo novo recebido como parametro.
            .replace(R.id.fragmentContainer, fragment)
            // commit confirma e aplica a transacao de forma assincrona.
            .commit()
    }

    // CICLO DE VIDA - onStart: Activity ficou visivel na tela, mas ainda sem foco.
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: Activity visivel")
    }

    // CICLO DE VIDA - onResume: Activity esta em foco e o usuario pode interagir.
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Activity em foco, pronta para interacao")
    }

    // CICLO DE VIDA - onPause: Activity perdeu o foco (outra Activity esta na frente).
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause: Activity perdendo foco")
    }

    // CICLO DE VIDA - onStop: Activity nao esta mais visivel para o usuario.
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop: Activity fora da tela")
    }

    // CICLO DE VIDA - onDestroy: Activity sera destruida e removida da memoria.
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy: Activity destruida")
    }
}
