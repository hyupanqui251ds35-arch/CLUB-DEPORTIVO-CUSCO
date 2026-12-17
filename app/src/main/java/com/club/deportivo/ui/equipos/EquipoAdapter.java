package com.club.deportivo.ui.equipos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.VH> {

    public interface OnEquipoClick { void alTocar(Equipo equipo); }

    private final List<Equipo> lista = new ArrayList<>();
    private final OnEquipoClick listener;
    private long seleccionadoid = 0;

    public EquipoAdapter(OnEquipoClick listener) {
        this.listener = listener;
    }

    public void setLista(List<Equipo> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    public void setSeleccionado(long id) {
        seleccionadoid = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemEquipoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        h.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemEquipoBinding b;

        VH(ItemEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Equipo e) {
            Context ctx = b.getRoot().getContext();
            b.tvNombreEquipo.setText(e.nombre);
            String del = e.delegadoNombre != null ? e.delegadoNombre : "Sin delegado asignado";
            b.tvDelegadoEquipo.setText("Delegado: " + del);
            boolean activo = e.estado == EstadoEquipo.ACTIVO;
            b.tvEstadoEquipo.setText(activo ? R.string.estado_activo : R.string.estado_inactivo);
            b.tvEstadoEquipo.setTextColor(ContextCompat.getColor(ctx,
                    activo ? R.color.club_primary : R.color.club_error));

            FotoUtils.cargar(b.ivLogoEquipo, e.logotipoUrl, 96);

            if (seleccionadoid != 0 && e.id == seleccionadoid) {
                b.getRoot().setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.club_primary_container));
                b.getRoot().setStrokeColor(ContextCompat.getColor(ctx, R.color.club_primary));
            } else {
                b.getRoot().setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.club_surface));
                b.getRoot().setStrokeColor(ContextCompat.getColor(ctx, R.color.club_outline));
            }

            b.getRoot().setOnClickListener(v -> listener.alTocar(e));
        }
    }
}
