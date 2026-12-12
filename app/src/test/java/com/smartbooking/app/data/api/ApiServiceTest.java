package com.smartbooking.app.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.data.model.ReservaRequest;
import com.smartbooking.app.utils.ErroresApi;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.mockwebserver.SocketPolicy;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiServiceTest {

    private static final String POR_DEFECTO = "Error inesperado";

    private MockWebServer servidor;
    private ApiService api;

    @Before
    public void prepararServidorFalso() throws IOException {
        servidor = new MockWebServer();
        servidor.start();

        OkHttpClient cliente = new OkHttpClient.Builder()
                .readTimeout(1, TimeUnit.SECONDS)
                .build();

        api = new Retrofit.Builder()
                .baseUrl(servidor.url("/api/"))
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    @After
    public void apagarServidorFalso() throws IOException {
        servidor.shutdown();
    }

    // AUT-NET-01: una respuesta 200 se convierte en objetos Reserva
    @Test
    public void listarReservas_200_parseaLaLista() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(200).setBody(
                "[{\"id\": 7, \"usuario\": 2, \"fecha\": \"2026-12-15\","
                        + " \"hora_inicio\": \"09:00:00\", \"hora_fin\": \"10:00:00\", \"motivo\": \"Reunión\"}]"));

        Response<List<Reserva>> respuesta = api.getReservas().execute();

        assertTrue(respuesta.isSuccessful());
        Reserva reserva = respuesta.body().get(0);
        assertEquals(7, reserva.getId());
        assertEquals("09:00:00", reserva.getHoraInicio());
        assertEquals("Reunión", reserva.getMotivo());

        RecordedRequest pedido = servidor.takeRequest();
        assertEquals("GET", pedido.getMethod());
        assertEquals("/api/reservas/", pedido.getPath());
    }

    // AUT-NET-02: un 400 con error de validación (RN01) entrega el mensaje para el usuario
    @Test
    public void crearReserva_400_devuelveElMensajeDeValidacion() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(400).setBody(
                "{\"non_field_errors\": [\"La sala ya está reservada en esa franja horaria.\"]}"));

        Response<Reserva> respuesta = api.crearReserva(
                new ReservaRequest("2026-12-15", "09:00", "10:00", "")).execute();

        assertFalse(respuesta.isSuccessful());
        assertEquals(400, respuesta.code());
        assertEquals("La sala ya está reservada en esa franja horaria.",
                ErroresApi.primerMensaje(respuesta, POR_DEFECTO));
    }

    // AUT-NET-03: un 403 con formato {"detail": ...} también se lee bien
    @Test
    public void listarReservas_403_devuelveElDetalle() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(403).setBody(
                "{\"detail\": \"Solo el Administrador puede realizar esta acción.\"}"));

        Response<List<Reserva>> respuesta = api.getReservas().execute();

        assertEquals(403, respuesta.code());
        assertEquals("Solo el Administrador puede realizar esta acción.",
                ErroresApi.primerMensaje(respuesta, POR_DEFECTO));
    }

    // AUT-NET-04: un 401 llega como respuesta no exitosa, sin cuerpo convertido
    @Test
    public void listarReservas_401_noEsExitosa() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(401).setBody(
                "{\"detail\": \"Las credenciales de autenticación no se proveyeron.\"}"));

        Response<List<Reserva>> respuesta = api.getReservas().execute();

        assertFalse(respuesta.isSuccessful());
        assertEquals(401, respuesta.code());
        assertEquals(null, respuesta.body());
    }

    // AUT-NET-05: un 500 con una página HTML no rompe la app: se usa el mensaje por defecto
    @Test
    public void listarReservas_500ConHtml_usaElMensajePorDefecto() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(500).setBody(
                "<html><body>Server Error</body></html>"));

        Response<List<Reserva>> respuesta = api.getReservas().execute();

        assertEquals(500, respuesta.code());
        assertEquals(POR_DEFECTO, ErroresApi.primerMensaje(respuesta, POR_DEFECTO));
    }

    // AUT-NET-06: si el servidor no responde, la llamada falla por timeout (la app va a onFailure)
    @Test
    public void listarReservas_sinRespuesta_fallaPorTimeout() {
        servidor.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));

        assertThrows(IOException.class, () -> api.getReservas().execute());
    }
}