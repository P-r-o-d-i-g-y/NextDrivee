package com.test.nextdrive

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class OnboardingFragment1: Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Подключаем макет фрагмента (создайте соответствующий XML-файл, например fragment_onboarding_1.xml)
        return inflater.inflate(R.layout.activity_onboarding1, container, false)
    }
}