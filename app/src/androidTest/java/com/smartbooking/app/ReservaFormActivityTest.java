package com.smartbooking.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.smartbooking.app.ui.ReservaFormActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ReservaFormActivityTest {

    @Rule
    public ActivityScenarioRule<ReservaFormActivity> regla =
            new ActivityScenarioRule<>(ReservaFormActivity.class);

    // AUT-UI-02: guardar sin completar la fecha muestra el error y no envía nada
    @Test
    public void guardar_sinFecha_muestraError() {
        onView(withId(R.id.btnGuardar)).perform(scrollTo(), click());

        onView(withText("Elegí una fecha")).check(matches(isDisplayed()));
    }

    // AUT-UI-03: una hora de fin anterior a la de inicio se rechaza en la app (RN03)
    @Test
    public void guardar_finAnteriorAInicio_muestraErrorRN03() {
        onView(withId(R.id.etFecha)).perform(replaceText("2030-01-15"));
        onView(withId(R.id.etHoraInicio)).perform(replaceText("12:00"));
        onView(withId(R.id.etHoraFin)).perform(replaceText("11:00"));
        onView(withId(R.id.btnGuardar)).perform(scrollTo(), click());

        onView(withText("La hora de fin debe ser posterior a la de inicio."))
                .check(matches(isDisplayed()));
    }
}