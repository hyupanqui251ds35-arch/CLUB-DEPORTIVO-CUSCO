package com.club.deportivo.ui.campeonatos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.model.Campeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.VH> {

    public interface OnCampeonatoClick { void alTocar(Campeonato campeonato); }

    private final List<Campeonato> lista = new ArrayList<>();
    private final OnCampeonatoClick listener;

    public CampeonatoAdapter(OnCampeonatoClick listener) {
        this.listener = listener;
    }

    public void setLista(List<Campeonato> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCampeonatoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemCampeonatoBinding b;

        VH(ItemCampeonatoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Campeonato c) {
            Context ctx = b.getRoot().getContext();
            b.tvNombreCampeonato.setText(c.tituloCompleto());
            String eqTexto = c.totalEquiposInscritos + " equipo" + (c.totalEquiposInscritos == 1 ? "" : "s") + " inscrito" + (c.totalEquiposInscritos == 1 ? "" : "s");
            b.tvDetalleCampeonato.setText(eqTexto);

            b.chipEstadoCampeonato.setText(c.estado.etiqueta);
            int colorEstado;
            switch (c.estado) {
                case ABIERTO:
                    colorEstado = R.color.club_primary;
                    break;
                case EN_CURSO:
                    colorEstado = R.color.club_secondary;
                    break;
                default:
                    colorEstado = R.color.club_on_surface_variant;
                    break;
            }
            b.chipEstadoCampeonato.setTextColor(ContextCompat.getColor(ctx, colorEstado));

            b.getRoot().setOnClickListener(v -> listener.alTocar(c));
        }
    }
}
