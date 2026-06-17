package com.example.a3090_project;
import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.espresso.contrib.NavigationViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.instanceOf;
import androidx.test.espresso.matcher.RootMatchers;




@RunWith(AndroidJUnit4.class)
public class GaganSystemTest {

    @Rule
    public ActivityScenarioRule<MainActivity> rule =
            new ActivityScenarioRule<>(MainActivity.class);



    // TEST 1: Navigating to the search screen

    @Test
    public void testNavigationToSearchScreen() {


        onView(withId(R.id.drawer_layout))
                .perform(DrawerActions.open());


        onView(withId(R.id.nav_view))
                .perform(NavigationViewActions.navigateTo(R.id.nav_slideshow));


        onView(withId(R.id.etFoodName))
                .check(matches(isDisplayed()));
        onView(withId(R.id.btnSearch))
                .check(matches(isDisplayed()));
        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }



    // TEST 2: testing if it is able to search by food name

    @Test
    public void testSearchUpdatesRecyclerView() {


        onView(withId(R.id.drawer_layout))
                .perform(DrawerActions.open());
        onView(withId(R.id.nav_view))
                .perform(NavigationViewActions.navigateTo(R.id.nav_slideshow));


        onView(withId(R.id.etFoodName))
                .perform(typeText("Pizza"), closeSoftKeyboard());


        onView(withId(R.id.btnSearch)).perform(click());


        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }



    // TEST 3: checking the vegetarian check box function

    @Test
    public void testIngredientAndVegFilter() {


        onView(withId(R.id.drawer_layout))
                .perform(DrawerActions.open());
        onView(withId(R.id.nav_view))
                .perform(NavigationViewActions.navigateTo(R.id.nav_slideshow));

        onView(withId(R.id.cbVegetarian))
                .perform(click());


        onView(withId(R.id.btnSearch)).perform(click());

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }



    // TEST 4: testing for the Sorting by recipe filter


    @Test
    public void testSortByRating() throws InterruptedException {


        onView(withId(R.id.drawer_layout))
                .perform(DrawerActions.open());


        onView(withId(R.id.nav_view))
                .perform(NavigationViewActions.navigateTo(R.id.nav_slideshow));


        Thread.sleep(1500);


        onView(withId(R.id.spinnerSortRating))
                .perform(click());


        onData(allOf(is(instanceOf(String.class)), is("Sort by Rating (High → Low)")))
                .inRoot(RootMatchers.isPlatformPopup())
                .perform(click());

        Thread.sleep(2000);


        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }
}
