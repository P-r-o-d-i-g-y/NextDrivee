package com.test.nextdrive
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter


class OnboardingPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    // Укажите количество страниц (например, 3 экрана онбординга)
    override fun getItemCount(): Int {
        return 3
    }

    // Создайте фрагменты для каждого экрана
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OnboardingFragment1() // Фрагмент для 1-го экрана онбординга
            1 -> OnboardingFragment2() // Фрагмент для 2-го экрана онбординга
            2 -> OnboardingFragment3() // Фрагмент для 3-го экрана онбординга
            else -> OnboardingFragment1() // Значение по умолчанию
        }
    }
}