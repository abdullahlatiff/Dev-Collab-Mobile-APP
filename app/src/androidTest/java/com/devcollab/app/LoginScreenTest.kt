// UI test (Espresso): opens the login screen on an emulator and taps like a person would.
// It never reaches the server, because the form is checked first.
package com.devcollab.app

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.devcollab.app.ui.auth.AuthActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    // Opens AuthActivity before each test and closes it afterwards
    @get:Rule
    val activityRule = ActivityScenarioRule(AuthActivity::class.java)

    @Test
    fun emptyForm_showsErrorsUnderBothFields() {
        // Landing -> Login
        onView(withId(R.id.loginButton)).perform(click())
        // Press Log in with nothing typed
        onView(withId(R.id.loginButton)).perform(click())

        onView(withText("Enter your email or username")).check(matches(isDisplayed()))
        onView(withText("Enter your password")).check(matches(isDisplayed()))
    }
}
