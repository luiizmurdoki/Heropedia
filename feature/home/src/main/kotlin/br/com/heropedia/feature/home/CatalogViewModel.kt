package br.com.heropedia.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.heropedia.core.data.CharacterRepository
import br.com.heropedia.core.data.loadable
import br.com.heropedia.core.model.Character
import br.com.heropedia.core.model.Loadable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class CatalogViewModel @Inject constructor(private val repository: CharacterRepository) : ViewModel() {
    private val _state = MutableStateFlow<Loadable<List<Character>>>(Loadable.Loading)
    val state: StateFlow<Loadable<List<Character>>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = Loadable.Loading
        viewModelScope.launch { _state.value = loadable { repository.all() } }
    }
}
