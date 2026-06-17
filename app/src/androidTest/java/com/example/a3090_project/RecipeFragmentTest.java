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
public class RecipeFragmentTest {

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
    public void testOpenRecipe() throws InterruptedException {

        //wait for calls for recipe
        Thread.sleep(2000);

        //load recipe 1
        onView(withId(R.id.recipe_RecyclerView))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        //wait for page to load
        Thread.sleep(2000);

        //check values on page
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_instruction)).check(matches(isDisplayed()));
        onView(withId(R.id.ingredientRecyclerView_recipePage)).check(matches(isDisplayed()));
        onView(withId(R.id.Recipe_rating_bar)).check(matches(isDisplayed()));
        onView(withId(R.id.new_review_button)).check(matches(isDisplayed()));
    }


    @Test
    public void testReviewCreation() throws InterruptedException {

        //wait for calls for recipe
        Thread.sleep(2000);

        //load recipe 1
        onView(withId(R.id.recipe_RecyclerView))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        //wait for page to load
        Thread.sleep(2000);

        //check values on page
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_instruction)).check(matches(isDisplayed()));
        onView(withId(R.id.ingredientRecyclerView_recipePage)).check(matches(isDisplayed()));
        onView(withId(R.id.Recipe_rating_bar)).check(matches(isDisplayed()));
        onView(withId(R.id.new_review_button)).check(matches(isDisplayed()));

        //verify that the review dialog functions
        onView(withId(R.id.new_review_button)).perform(scrollTo(), click());

        Thread.sleep(2000);

        //check review ui elements
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));
        onView(withId(R.id.meal_Review)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_rating_bar)).check(matches(isDisplayed()));
        onView(withId(R.id.sendReview)).check(matches(isDisplayed()));

        onView(withId(R.id.meal_Review)).perform(typeText("test revie"), closeSoftKeyboard());
        onView(withId(R.id.sendReview)).perform(click());

        Thread.sleep(500);

        //verify review element is gone
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));
    }


}
