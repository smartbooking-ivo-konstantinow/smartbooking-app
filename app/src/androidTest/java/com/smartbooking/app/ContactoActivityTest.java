package com.smartbooking.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasData;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.intent.matcher.IntentMatchers.isInternal;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.net.Uri;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.smartbooking.app.ui.ContactoActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ContactoActivityTest {

    @Before
    public void interceptarIntents() {
        Intents.init();
        // Todo Intent hacia otra app se responde con un resultado falso:
        // así no se abren de verdad el marcador ni el correo
        intending(not(isInternal()))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, null));
    }

    @After
    public void liberarIntents() {
        Intents.release();
    }

    // AUT-SYS-01: el botón Llamar abre el marcador con el teléfono del coworking
    @Test
    public void llamar_lanzaElMarcadorConElTelefono() {
        try (ActivityScenario<ContactoActivity> escenario =
                     ActivityScenario.launch(ContactoActivity.class)) {
            onView(withId(R.id.btnTelefono)).perform(click());

            intended(allOf(
                    hasAction(Intent.ACTION_DIAL),
                    hasData(Uri.parse("tel:+543515550100"))));
        }
    }

    // AUT-SYS-02: el botón Email abre el correo con destinatario y asunto
    @Test
    public void email_lanzaElCorreoConDestinatarioYAsunto() {
        try (ActivityScenario<ContactoActivity> escenario =
                     ActivityScenario.launch(ContactoActivity.class)) {
            onView(withId(R.id.btnEmail)).perform(click());

            intended(allOf(
                    hasAction(Intent.ACTION_SENDTO),
                    hasData(Uri.parse("mailto:contacto@smartbooking.com")),
                    hasExtra(Intent.EXTRA_SUBJECT, "Consulta desde la app SmartBooking")));
        }
    }
}
