package com.smartbooking.app.data.api;

import com.smartbooking.app.data.model.LoginRequest;
import com.smartbooking.app.data.model.LoginResponse;
import com.smartbooking.app.data.model.LogoutRequest;
import com.smartbooking.app.data.model.PerfilResponse;
import com.smartbooking.app.data.model.RefreshRequest;
import com.smartbooking.app.data.model.RegistroRequest;
import com.smartbooking.app.data.model.Reserva;
import com.smartbooking.app.data.model.ReservaRequest;
import com.smartbooking.app.data.model.PerfilRequest;
import com.smartbooking.app.data.model.UsuarioEstadoRequest;
import com.smartbooking.app.data.model.Usuario;
import com.smartbooking.app.data.model.UsuarioRolRequest;


import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.DELETE;
import retrofit2.http.PUT;
import retrofit2.http.PATCH;

public interface ApiService {

    @POST("auth/login/")
    Call<LoginResponse> login(@Body LoginRequest request);
    @GET("perfil/")
    Call<PerfilResponse> getPerfil();

    @PUT("perfil/")
    Call<PerfilResponse> actualizarPerfil(@Body PerfilRequest request);

    @POST("auth/logout/")
    Call<Void> logout(@Body LogoutRequest request);

    @POST("auth/register/")
    Call<Void> registrar(@Body RegistroRequest request);

    @GET("reservas/")
    Call<List<Reserva>> getReservas();

    @DELETE("reservas/{id}/")
    Call<Void> eliminarReserva(@Path("id") int id);

    @POST("reservas/")
    Call<Reserva> crearReserva(@Body ReservaRequest request);

    @PUT("reservas/{id}/")
    Call<Reserva> actualizarReserva(@Path("id") int id, @Body ReservaRequest request);

    @GET("usuarios/")
    Call<List<Usuario>> getUsuarios();

    @PATCH("usuarios/{id}/")
    Call<Usuario> cambiarEstadoUsuario(@Path("id") int id, @Body UsuarioEstadoRequest request);

    @PATCH("usuarios/{id}/")
    Call<Usuario> cambiarRolUsuario(@Path("id") int id, @Body UsuarioRolRequest body);

    @POST("auth/refresh/")
    Call<LoginResponse> refresh(@Body RefreshRequest request);
}