package com.example.a3090_project;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// Tests for the Login page
@RunWith(AndroidJUnit4.class)
public class LoginFragmentTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);


    @Test
    public void testLoginEmptyFieldsStaysOnLogin() {

        onView(withId(R.id.login_username_edt))
                .check(matches(isDisplayed()));


        onView(withId(R.id.login_username_edt)).perform(clearText());
        onView(withId(R.id.login_password_edt)).perform(clearText(), closeSoftKeyboard());
        onView(withId(R.id.login_login_btn)).perform(click());


        onView(withId(R.id.login_title))
                .check(matches(withText("Welcome User!")));
        onView(withId(R.id.login_username_edt))
                .check(matches(isDisplayed()));
    }


    @Test
    public void testSignupButtonNavigatesToSignup() {

        onView(withId(R.id.login_signup_btn))
                .check(matches(isDisplayed()));


        onView(withId(R.id.login_signup_btn)).perform(click());


        onView(withId(R.id.signup_username_edt))
                .check(matches(isDisplayed()));
    }


    @Test
    public void testLoginSuccessNavigatesHome() throws InterruptedException {

        try {

            onView(withId(R.id.login_username_edt))
                    .check(matches(isDisplayed()));
        } catch (Exception e) {

            try {
                onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
                onView(withId(R.id.nav_logout)).perform(click());
                Thread.sleep(1500);
            } catch (Exception ignored) {

            }
        }


        onView(withId(R.id.login_username_edt))
                .perform(clearText(), typeText("test"), closeSoftKeyboard());

        onView(withId(R.id.login_password_edt))
                .perform(clearText(), typeText("test"), closeSoftKeyboard());

        onView(withId(R.id.login_login_btn)).perform(click());

        Thread.sleep(4000);

        onView(withText("Popular"))
                .check(matches(isDisplayed()));
    }
}
