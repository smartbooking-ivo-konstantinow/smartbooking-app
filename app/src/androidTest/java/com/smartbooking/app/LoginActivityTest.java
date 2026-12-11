package com.smartbooking.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.smartbooking.app.ui.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginActivityTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> regla = new ActivityScenarioRule<>(LoginActivity.class);

    // AUT-UI-01: intentar ingresar sin email muestra el error en el campo
    @Test
    public void ingresar_sinEmail_muestraError() {
        onView(withId(R.id.btnIngresar)).perform(click());

        onView(withText("Ingresá tu email")).check(matches(isDisplayed()));
    }
}