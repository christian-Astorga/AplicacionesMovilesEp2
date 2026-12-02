package cl.duoc.vitairos.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.VitairosApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuoteUiState(
    val loading: Boolean = false,
    val quote: String? = null,
    val author: String? = null,
    val error: String? = null,
    val syncLoading: Boolean = false,
    val syncMessage: String? = null
)

class WellnessQuoteViewModel(app: Application, private val repo: cl.duoc.vitairos.data.VitairosRepository) : AndroidViewModel(app) {
    constructor(app: Application) : this(app, (app as VitairosApp).repo)

    private val _ui = MutableStateFlow(QuoteUiState(loading = true))
    val ui = _ui.asStateFlow()

    init {
        refreshQuote()
    }

    fun refreshQuote() = viewModelScope.launch {
        _ui.update { it.copy(loading = true, error = null) }
        repo.fetchDailyQuote()
            .onSuccess { dto ->
                _ui.update { it.copy(loading = false, quote = dto.quote, author = dto.author, error = null) }
            }
            .onFailure {
                _ui.update {
                    it.copy(
                        loading = false, quote = null, author = null,
                        error = "No se pudo cargar la frase externa. Revisa tu conexión a internet."
                    )
                }
            }
    }

    fun syncWithBackend(uid: Int) = viewModelScope.launch {
        if (uid == 0) return@launch
        _ui.update { it.copy(syncLoading = true, syncMessage = null) }
        repo.syncWithBackend(uid)
            .onSuccess { msg ->
                _ui.update { it.copy(syncLoading = false, syncMessage = msg) }
            }
            .onFailure {
                _ui.update {
                    it.copy(
                        syncLoading = false,
                        syncMessage = "No se pudo sincronizar. Inicia Spring Boot en los puertos 8081, 8082 y 8083; los cambios requieren conexión."
                    )
                }
            }
    }
}
