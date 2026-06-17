package com.example.a3090_project;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SignupFragmentTest {

    @Rule
    public ActivityScenarioRule<MainActivity> rule =
            new ActivityScenarioRule<>(MainActivity.class);

    // testing of the signup page
    @Test
    public void testNavigationToSignup() {
        onView(withId(R.id.login_signup_btn)).perform(click());


        onView(withId(R.id.signup_username_edt))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSignupMissingFields() {

        onView(withId(R.id.login_signup_btn)).perform(click());


        onView(withId(R.id.signup_username_edt))
                .perform(typeText("newuser"), closeSoftKeyboard());


        onView(withId(R.id.signup_signup_btn)).perform(click());

        onView(withId(R.id.signup_username_edt))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSignupPasswordMismatch() {

        onView(withId(R.id.login_signup_btn)).perform(click());

        onView(withId(R.id.signup_username_edt))
                .perform(clearText(), typeText("myUser"), closeSoftKeyboard());

        onView(withId(R.id.signup_password_edt))
                .perform(typeText("abc123"), closeSoftKeyboard());

        onView(withId(R.id.signup_confirm_edt))
                .perform(typeText("differentPass"), closeSoftKeyboard());

        onView(withId(R.id.signup_signup_btn)).perform(click());

        onView(withId(R.id.signup_signup_btn))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSignupSuccessNavigatesBackToLogin() throws InterruptedException {
        onView(withId(R.id.login_signup_btn)).perform(click());

        onView(withId(R.id.signup_username_edt))
                .perform(typeText("espressoUser"), closeSoftKeyboard());

        onView(withId(R.id.signup_password_edt))
                .perform(typeText("password"), closeSoftKeyboard());

        onView(withId(R.id.signup_confirm_edt))
                .perform(typeText("password"), closeSoftKeyboard());

        onView(withId(R.id.signup_signup_btn)).perform(click());

        Thread.sleep(2000); // allow navigation


        onView(withId(R.id.login_username_edt))
                .check(matches(isDisplayed()));
    }
}
