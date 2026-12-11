package com.smartbooking.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smartbooking.app.R;
import com.smartbooking.app.data.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.ViewHolder> {

    public interface OnCambiarEstadoListener {
        void onCambiarEstado(Usuario usuario);
    }

    public interface OnCambiarRolListener {
        void onCambiarRol(Usuario usuario);
    }

    private final List<Usuario> usuarios = new ArrayList<>();
    private final OnCambiarEstadoListener listenerEstado;
    private final OnCambiarRolListener listenerRol;

    public UsuariosAdapter(OnCambiarEstadoListener listenerEstado,
                           OnCambiarRolListener listenerRol) {
        this.listenerEstado = listenerEstado;
        this.listenerRol = listenerRol;
    }

    public void setUsuarios(List<Usuario> nuevos) {
        usuarios.clear();
        usuarios.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario usuario = usuarios.get(position);
        Context contexto = holder.itemView.getContext();

        holder.tvNombre.setText(usuario.getNombreCompleto());
        holder.tvEmail.setText(usuario.getEmail());

        String rol = usuario.esAdmin() ? "Administrador" : "Usuario";
        String estado = contexto.getString(
                usuario.isActive() ? R.string.usuario_activo : R.string.usuario_inactivo);
        holder.tvDetalle.setText(rol + " · " + estado);

        // Activar / desactivar
        holder.btnEstado.setText(
                usuario.isActive() ? R.string.usuario_desactivar : R.string.usuario_activar);
        holder.btnEstado.setContentDescription(contexto.getString(
                usuario.isActive() ? R.string.usuario_desactivar_a : R.string.usuario_activar_a,
                usuario.getEmail()));
        holder.btnEstado.setOnClickListener(v -> listenerEstado.onCambiarEstado(usuario));

        // Cambiar rol
        holder.btnRol.setText(
                usuario.esAdmin() ? R.string.usuario_hacer_usuario : R.string.usuario_hacer_admin);
        holder.btnRol.setContentDescription(contexto.getString(
                usuario.esAdmin() ? R.string.usuario_hacer_usuario_a : R.string.usuario_hacer_admin_a,
                usuario.getEmail()));
        holder.btnRol.setOnClickListener(v -> listenerRol.onCambiarRol(usuario));
    }

    @Override
    public int getItemCount() {
        return usuarios.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre, tvEmail, tvDetalle;
        final Button btnEstado, btnRol;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
            btnEstado = itemView.findViewById(R.id.btnEstado);
            btnRol = itemView.findViewById(R.id.btnRol);
        }
    }
}