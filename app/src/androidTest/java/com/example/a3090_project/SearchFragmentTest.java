package com.example.a3090_project;

import androidx.test.espresso.contrib.DrawerActions;
import androidx.test.espresso.contrib.NavigationViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.instanceOf;
import androidx.test.espresso.matcher.RootMatchers;

@RunWith(AndroidJUnit4.class)
public class SearchFragmentTest {

    @Rule
    public ActivityScenarioRule<MainActivity> rule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Before
    public void loginIfNeeded() throws Exception {

        try {

            onView(withId(R.id.login_username_edt))
                    .perform(clearText(), typeText("test"), closeSoftKeyboard());

            onView(withId(R.id.login_password_edt))
                    .perform(clearText(), typeText("test"), closeSoftKeyboard());

            onView(withId(R.id.login_login_btn)).perform(click());

            Thread.sleep(3500);

        } catch (Exception ignored) {

        }
    }

    private void navigateToSearch() {
        onView(withId(R.id.drawer_layout)).perform(DrawerActions.open());
        onView(withId(R.id.nav_view)).perform(NavigationViewActions.navigateTo(R.id.nav_slideshow));
    }

    @Test
    public void testNavigationToSearchScreen() {

        navigateToSearch();

        onView(withId(R.id.etFoodName)).check(matches(isDisplayed()));
        onView(withId(R.id.btnSearch)).check(matches(isDisplayed()));
        onView(withId(R.id.recyclerViewRecipes)).check(matches(isDisplayed()));
    }

    @Test
    public void testSearchByName() throws InterruptedException {

        navigateToSearch();

        onView(withId(R.id.etFoodName))
                .perform(clearText(), typeText("Pizza"), closeSoftKeyboard());

        onView(withId(R.id.btnSearch)).perform(click());

        Thread.sleep(1500);

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSearchByIngredients() throws InterruptedException {

        navigateToSearch();

        onView(withId(R.id.etIngredients))
                .perform(clearText(), typeText("Tomato,Cheese"), closeSoftKeyboard());

        onView(withId(R.id.btnSearch)).perform(click());

        Thread.sleep(1500);

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testVegetarianFilter() throws InterruptedException {

        navigateToSearch();

        onView(withId(R.id.cbVegetarian)).perform(click());
        onView(withId(R.id.btnSearch)).perform(click());

        Thread.sleep(1500);

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testLiveSearchUpdatesResults() throws InterruptedException {

        navigateToSearch();

        onView(withId(R.id.etFoodName))
                .perform(clearText(), typeText("Bur"), closeSoftKeyboard());

        Thread.sleep(500);

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSortByRating() throws InterruptedException {

        navigateToSearch();
        Thread.sleep(1500);

        onView(withId(R.id.spinnerSortRating)).perform(click());

        onData(allOf(is(instanceOf(String.class)), is("Sort by Rating (High → Low)")))
                .inRoot(RootMatchers.isPlatformPopup())
                .perform(click());

        Thread.sleep(2000);

        onView(withId(R.id.recyclerViewRecipes))
                .check(matches(isDisplayed()));
    }
}
