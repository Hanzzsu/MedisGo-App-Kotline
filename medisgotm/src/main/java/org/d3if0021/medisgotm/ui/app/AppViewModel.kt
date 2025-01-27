package org.d3if0021.medisgotm.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import org.d3if0021.medisgosh.util.SharedUtil

class AppViewModel : ViewModel() {
    val userFlow = SharedUtil.getUserFlow(viewModelScope)
}