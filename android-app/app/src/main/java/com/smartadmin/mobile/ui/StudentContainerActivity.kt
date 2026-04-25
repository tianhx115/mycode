package com.smartadmin.mobile.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.smartadmin.mobile.R
import com.smartadmin.mobile.ui.student.StudentHomeFragment
import com.smartadmin.mobile.ui.student.StudentProfileFragment
import com.smartadmin.mobile.ui.student.StudentSubmitFragment

class StudentContainerActivity : AppCompatActivity() {
    private lateinit var bottomNavigation: BottomNavigationView
    private var currentFragment: Fragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_container)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        setupBottomNavigation()
        if (savedInstanceState == null) {
            showFragment(StudentHomeFragment())
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showFragment(StudentHomeFragment())
                    true
                }
                R.id.nav_submit -> {
                    showFragment(StudentSubmitFragment())
                    true
                }
                R.id.nav_profile -> {
                    showFragment(StudentProfileFragment())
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