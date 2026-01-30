package com.malikstudios.best.display.flash.app.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.malikstudios.best.display.flash.app.data.FlashState
import com.malikstudios.best.display.flash.app.service.FlashOverlayService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FlashViewModel(application: Application) : AndroidViewModel(application) {

    private val _flashState = MutableStateFlow(FlashState())
    val flashState: StateFlow<FlashState> = _flashState.asStateFlow()

    fun toggleFlash() {
        val newState = _flashState.value.copy(isActive = !_flashState.value.isActive)
        _flashState.value = newState

        val intent = Intent(getApplication(), FlashOverlayService::class.java)
        if (newState.isActive) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getApplication<Application>().startForegroundService(intent)
            } else {
                getApplication<Application>().startService(intent)
            }
        } else {
            getApplication<Application>().stopService(intent)
        }
    }

    fun stopFlashFromOverlay() {
        _flashState.value = _flashState.value.copy(isActive = false)
    }
}
