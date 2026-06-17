package com.example.a3090_project;
import static androidx.test.espresso.Espresso.onView;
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

import com.example.a3090_project.ui.notification.NotificationFragment;
import com.example.a3090_project.ui.recipe.NewRecipeFragment;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class EditRecipeFragmentTest {


    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);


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
    public void testEditMealPageLoad() throws InterruptedException {
        Thread.sleep(2000);

        //load recipe 1
        onView(withId(R.id.recipe_RecyclerView))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        //wait for page to load
        Thread.sleep(2000);
        onView(withId(R.id.edit_recipe_button)).perform(scrollTo(), click());

        onView(withId(R.id.Recipe_name_desc)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_name_box)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_description_title)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_description)).check(matches(isDisplayed()));

        //if all visisble we are on the correct page
    }

    @Test
    public void testEditMealName() throws InterruptedException {
        Thread.sleep(2000);

        //load recipe 1
        onView(withId(R.id.recipe_RecyclerView))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        //wait for page to load
        Thread.sleep(2000);
        onView(withId(R.id.edit_recipe_button)).perform(scrollTo(), click());

        onView(withId(R.id.Recipe_name_desc)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_name_box)).check(matches(isDisplayed()));

        onView(withId(R.id.recipe_name_box)).perform(typeText("Test Enter"), closeSoftKeyboard());

        onView(withId(R.id.send_recipe_button)).perform(scrollTo(), click());
    }

}
