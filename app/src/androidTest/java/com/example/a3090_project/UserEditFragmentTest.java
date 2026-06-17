package com.example.a3090_project;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition;

import android.view.Gravity;
import android.widget.EditText;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.a3090_project.ui.recipe.NewRecipeFragment;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class UserEditFragmentTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    //I am unsure if this testing is needed
    @Before
    public void loginIfNeeded() {
        // Only run if your app requires login first
        try {
            onView(withId(R.id.login_username_edt)).perform(typeText("test"), closeSoftKeyboard());

            onView(withId(R.id.login_password_edt)).perform(typeText("test"), closeSoftKeyboard());

            onView(withId(R.id.login_login_btn)).perform(click());
        } catch (Exception ignored) {
            // Assume already logged in
        }
    }

    @Test
    public void testEditUserFragmentLoad() throws InterruptedException{
        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        onView(withId(R.id.nav_gallery)).perform(click());

        Thread.sleep(2000);

        onView(withId(R.id.EditUserButton)).perform(click());

        Thread.sleep(2000);

        onView(withId(R.id.Username)).check(matches(isDisplayed()));
        onView(withId(R.id.usernameEditBox)).check(matches(isDisplayed()));
        onView(withId(R.id.password)).check(matches(isDisplayed()));
        onView(withId(R.id.editPassword)).check(matches(isDisplayed()));

    }

    @Test
    public void testEditUser() throws InterruptedException{
        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        onView(withId(R.id.nav_gallery)).perform(click());

        Thread.sleep(2000);

        onView(withId(R.id.EditUserButton)).perform(click());

        Thread.sleep(2000);


        onView(withId(R.id.usernameEditBox)).perform(typeText("NewTest"), closeSoftKeyboard());

        onView(withId(R.id.confirmEditButton)).perform(click());


        onView(withId(R.id.userName)).check(matches(isDisplayed()));
        onView(withId(R.id.user_Image)).check(matches(isDisplayed()));
    }


}
