package com.smartbooking.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.isInternal;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.not;

import android.app.Activity;
import android.app.Instrumentation;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.accessibility.AccessibilityChecks;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.smartbooking.app.ui.ContactoActivity;
import com.smartbooking.app.ui.LoginActivity;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AccesibilidadTest {

    @BeforeClass
    public static void activarChequeos() {
        // Desde acá, cada acción de Espresso revisa toda la pantalla:
        // tamaño de toque, etiquetas para TalkBack y contraste
        AccessibilityChecks.enable().setRunChecksFromRootView(true);
    }

    // ACC-01: la pantalla de login cumple los chequeos automáticos
    @Test
    public void login_cumpleChequeosDeAccesibilidad() {
        try (ActivityScenario<LoginActivity> escenario =
                     ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.btnIngresar)).perform(click());
        }
    }

    // ACC-02: la pantalla de contacto cumple los chequeos automáticos
    @Test
    public void contacto_cumpleChequeosDeAccesibilidad() {
        Intents.init();
        intending(not(isInternal()))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, null));
        try (ActivityScenario<ContactoActivity> escenario =
                     ActivityScenario.launch(ContactoActivity.class)) {
            onView(withId(R.id.btnTelefono)).perform(click());
        } finally {
            Intents.release();
        }
    }
}