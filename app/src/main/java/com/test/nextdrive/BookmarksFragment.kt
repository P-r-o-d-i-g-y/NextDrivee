package com.test.nextdrive

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class BookmarksFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Замените `R.layout.fragment_bookmarks` на ваш макет для закладок
        return inflater.inflate(R.layout.fragment_bookmark, container, false)
    }
}