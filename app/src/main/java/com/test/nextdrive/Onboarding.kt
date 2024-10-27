package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import androidx.viewpager2.widget.ViewPager2
import android.widget.ImageView


class Onboarding : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var indicators: Array<ImageView>
    private lateinit var buttonNext: Button
    private lateinit var skipButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(R.layout.activity_onboarding_0)
        // Ищем ViewPager2 и кнопку "Далее"
        viewPager = findViewById(R.id.viewPager) // Ищем ViewPager2
        buttonNext = findViewById(R.id.button_next)
        skipButton = findViewById(R.id.skip_text)

        // Массив с индикаторами (точки)
        indicators = arrayOf(
            findViewById(R.id.indicator1),
            findViewById(R.id.indicator2),
            findViewById(R.id.indicator3)
        )

        // Устанавливаем начальное состояние индикаторов
        setupIndicators(0)

        // Настраиваем адаптер
        val adapter = OnboardingPagerAdapter(this)
        viewPager.adapter = adapter

        // Отслеживаем изменение страницы
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                setupIndicators(position) // Обновляем индикаторы при смене страницы
                if (position == adapter.itemCount - 1) {
                    // Если это последняя страница, меняем текст кнопки на "Авторизация"
                    buttonNext.text = getString(R.string.go_on)
                } else {
                    // Если не последняя страница, текст кнопки "Далее"
                    buttonNext.text = getString(R.string.next)
                }
            }
        })

        // Устанавливаем обработчик нажатия для кнопки "Далее"
        buttonNext.setOnClickListener {
            // Проверяем, не является ли это последняя страница
            if (viewPager.currentItem < adapter.itemCount - 1) {
                // Переход на следующую страницу
                viewPager.currentItem = viewPager.currentItem + 1
            } else {
                // Если это последняя страница, выполняем переход на форму авторизации
                val intent = Intent(this, Authorization::class.java)
                startActivity(intent)
                finish() // Закрываем активность или делаем переход на главную активность
            }
        }
        skipButton.setOnClickListener {
            // Переход на форму регистрации
            val intent = Intent(this, Authorization::class.java)
            startActivity(intent)
        }
    }
        // Функция для обновления состояния индикаторов
        private fun setupIndicators(position: Int) {
            for (i in indicators.indices) {
                if (i == position) {
                    indicators[i].setImageResource(R.drawable.indicator_active)  // Активная точка
                } else {
                    indicators[i].setImageResource(R.drawable.indicator_inactive)  // Неактивная точка
                }
            }
        }
    }

