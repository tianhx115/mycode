package com.smartadmin.mobile.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.ui.teacher.TeacherGradeFragment
import com.smartadmin.mobile.ui.teacher.TeacherProfileFragment
import com.smartadmin.mobile.ui.teacher.TeacherPublishFragment
import com.smartadmin.mobile.ui.teacher.TeacherStatsFragment

class TeacherContainerActivity : AppCompatActivity() {
    private lateinit var bottomNavigation: BottomNavigationView
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_container)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        setupBottomNavigation()
        if (savedInstanceState == null) {
            showFragment(TeacherGradeFragment())
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_grade -> {
                    showFragment(TeacherGradeFragment())
                    true
                }
                R.id.nav_publish -> {
                    showFragment(TeacherPublishFragment())
                    true
                }
                R.id.nav_stats -> {
                    showFragment(TeacherStatsFragment())
                    true
                }
                R.id.nav_profile -> {
                    showFragment(TeacherProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun showFragment(fragment: Fragment) {
        val tag = fragment.javaClass.simpleName
        if (currentFragment?.javaClass == fragment.javaClass) return
        val transaction = supportFragmentManager.beginTransaction()
        currentFragment?.let { transaction.hide(it) }
        var existingFragment = supportFragmentManager.findFragmentByTag(tag)
        if (existingFragment == null) {
            existingFragment = fragment
            transaction.add(R.id.fragmentContainer, fragment, tag)
        } else {
            transaction.show(existingFragment)
        }
        currentFragment = existingFragment
        transaction.commit()
    }
}