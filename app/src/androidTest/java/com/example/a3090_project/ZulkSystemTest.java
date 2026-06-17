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

import com.example.a3090_project.ui.recipe.NewRecipeFragment;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class ZulkSystemTest {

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

    //verifies if adding recipies is possible
    @Test
    public void testNewRecipeFragment() throws InterruptedException {

        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        onView(withId(R.id.nav_new_recipe)).perform(click());

        //input recipe name and description
        onView(withId(R.id.recipe_name_box)).perform(typeText("Test Recipe"), closeSoftKeyboard());
        onView(withId(R.id.recipe_description)).perform(typeText("This is a test description"), closeSoftKeyboard());

        //add ingredient
        onView(withId(R.id.addIngredientButton)).perform(click());

        //add allergen
        onView(withId(R.id.addAllergensButton)).perform(click());

        //toggle vegetarian switch
        onView(withId(R.id.veg_switch)).perform(click());



        //send recipe
        onView(withId(R.id.send_recipe_button)).perform(scrollTo(), click());


        //wait for app to return to home screen after sending recipe
        Thread.sleep(2000);

        //check that navigation went back to home fragment
        onView(withText("Popular")).check(matches(isDisplayed()));

    }

    //testing of the navigation drawer and that all options are possible
    @Test
    public void testNavigationDrawerItems() throws InterruptedException {

        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());


        int[] navItems = {R.id.nav_home, R.id.nav_gallery, R.id.nav_slideshow, R.id.nav_new_recipe, R.id.nav_rooms, R.id.nav_notification, R.id.nav_logout};

        for (int itemId : navItems) {
            onView(withId(itemId)).perform(click());
            Thread.sleep(200);

            onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        }
    }

    @Test
    public void testOpenRecipe() throws InterruptedException {

        //wait for calls for recipe
        Thread.sleep(5000);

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



        //verify edit recipe and delete recipe buttons on screen
        onView(withId(R.id.edit_recipe_button)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.delete_recipe_button)).perform(scrollTo()).check(matches(isDisplayed()));

        //verify that the review dialog functions
        onView(withId(R.id.new_review_button)).perform(scrollTo(), click());

        Thread.sleep(2000);

        //check review ui elements
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));
        onView(withId(R.id.meal_Review)).check(matches(isDisplayed()));
        onView(withId(R.id.recipe_rating_bar)).check(matches(isDisplayed()));
        onView(withId(R.id.sendReview)).check(matches(isDisplayed()));

        // Close the review dialog
        onView(isRoot()).perform(pressBack());

        Thread.sleep(500);

        //verify review element is gone
        onView(withId(R.id.recipe_name)).check(matches(isDisplayed()));

        //verify ingredients and allergens
        onView(withId(R.id.ingredientRecyclerView_recipePage)).perform(RecyclerViewActions.scrollToPosition(0));
    }


    @Test
    public void testRoomFragment() throws InterruptedException {

        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        onView(withId(R.id.nav_rooms)).perform(click());

        Thread.sleep(2000);


        onView(withId(R.id.rooms_recycler)).check(matches(isDisplayed()));

        //test with adding new room
        onView(withId(R.id.add_room)).perform(scrollTo(), click());

        onView(withClassName(Matchers.equalTo(EditText.class.getName()))).perform(typeText("Test Room"), closeSoftKeyboard());
        //create new room
        onView(withText("OK")).perform(click());

        Thread.sleep(2000);

        //enter a chat room
        onView(withId(R.id.rooms_recycler)).perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        Thread.sleep(1000);

        //verify chatroom elements
        onView(withId(R.id.chatroomrecycler)).check(matches(isDisplayed()));
        onView(withId(R.id.sendMessage)).check(matches(isDisplayed()));
    }




}



