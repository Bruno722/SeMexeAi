package br.edu.utfpr.semexeai.presentation.ui

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.mutableStateOf
import br.edu.utfpr.semexeai.R
import kotlinx.coroutines.*

class MotionViewModel {

    //fica de olho nos estados da UI
    val mensagem = mutableStateOf("Monitoramento parado")
    val ativo = mutableStateOf(false)
    val batimentos = mutableStateOf(0f)

    private var ultimaAtividade = System.currentTimeMillis()
    private var ultimoModulo = 0.0
    private var job: Job? = null

    private val LIMITE_MS = 30_000L //tempo máximo parado
    private val LIMIAR_VARIACAO = 0.3 //sensibilidade de movimento

    fun start(context: Context) {
        if (ativo.value) return
        ativo.value = true

        job = CoroutineScope(Dispatchers.Default).launch {
            while (isActive && ativo.value) {
                val tempoParado = System.currentTimeMillis() - ultimaAtividade

                if (tempoParado > LIMITE_MS) {
                    mensagem.value = context.getString(R.string.se_mexe_ai)
                    vibrar(context)
                    ultimaAtividade = System.currentTimeMillis()
                } else {
                    mensagem.value = "Parado há ${tempoParado / 1000}s"
                }

                delay(1000)
            }
        }
    }

    fun stop(context: Context) {
        ativo.value = false
        job?.cancel()
        mensagem.value = context.getString(R.string.monitoramento_parado)
    }

    fun onMovement(moduloAceleracao: Double) {
        val delta = kotlin.math.abs(moduloAceleracao - ultimoModulo)
        ultimoModulo = moduloAceleracao

        if (delta > LIMIAR_VARIACAO)
            ultimaAtividade = System.currentTimeMillis()
    }

    fun onHeartRate(value: Float) {
        batimentos.value = value
    }

    private fun vibrar(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(VibrationEffect.createOneShot(800, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
