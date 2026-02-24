package com.example.shoppingapp

import android.content.Context
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

fun ViewPager2.setSlowScrollSpeed(context: Context, duration: Int = 2000) {
    try {
        val recyclerViewField = ViewPager2::class.java.getDeclaredField("mRecyclerView")
        recyclerViewField.isAccessible = true
        val recyclerView = recyclerViewField.get(this) as RecyclerView

        val layoutManager = recyclerView.layoutManager
        if (layoutManager != null) {
            val scroller = object : LinearSmoothScroller(context) {
                override fun calculateTimeForScrolling(dx: Int): Int {
                    return duration // in ms (e.g., 800 = slower than default)
                }


            }

            val snapHelperField = ViewPager2::class.java.getDeclaredField("mScrollEventAdapter")
            snapHelperField.isAccessible = true
            val scrollEventAdapter = snapHelperField.get(this)
            val setScrollDurationMethod = scrollEventAdapter.javaClass.getDeclaredMethod("setScrollDuration", Int::class.java)
            setScrollDurationMethod.isAccessible = true
            setScrollDurationMethod.invoke(scrollEventAdapter, duration)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
