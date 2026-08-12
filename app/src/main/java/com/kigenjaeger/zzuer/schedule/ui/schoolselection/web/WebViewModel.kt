package com.kigenjaeger.zzuer.schedule.ui.schoolselection.web

import androidx.lifecycle.ViewModel
import com.kigenjaeger.zzuer.schedule.data.repository.CourseConversionRepository
import com.kigenjaeger.zzuer.schedule.data.repository.LoginCredentialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WebViewModel @Inject constructor(
    val courseConversionRepository: CourseConversionRepository,
    val loginCredentialRepository: LoginCredentialRepository
) : ViewModel()
