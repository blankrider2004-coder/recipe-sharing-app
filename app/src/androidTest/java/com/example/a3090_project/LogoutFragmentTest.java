package com.example.a3090_project;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// Checking logout function and the delete button

@RunWith(AndroidJUnit4.class)
public class LogoutFragmentTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Before
    public void loginIfNeeded() throws Exception {
        try {

            onView(withId(R.id.login_username_edt)).check(matches(isDisplayed()));

            onView(withId(R.id.login_username_edt)).perform(typeText("test"), closeSoftKeyboard());
            onView(withId(R.id.login_password_edt)).perform(typeText("test"), closeSoftKeyboard());
            onView(withId(R.id.login_login_btn)).perform(click());

            Thread.sleep(3000);
        } catch (Exception ignored) {
        }
    }


    @Test
    public void testLogoutButtonNavigatesToLogin() throws Exception {

        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        Thread.sleep(600);

        onView(withId(R.id.nav_logout)).perform(click());
        Thread.sleep(800);

        onView(withId(R.id.btnLogout)).perform(click());

        Thread.sleep(1500);

        onView(withId(R.id.login_username_edt))
                .check(matches(isDisplayed()));

        onView(withId(R.id.login_password_edt))
                .check(matches(isDisplayed()));
    }


    @Test
    public void testDeleteAccountButtonVisible() throws Exception {

        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        Thread.sleep(600);

        onView(withId(R.id.nav_logout)).perform(click());
        Thread.sleep(800);

        onView(withId(R.id.btnDeleteAccount))
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnDeleteAccount)).perform(click());
    }
}
