package com.club.deportivo.ui.equipos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.databinding.ItemPlantillaJugadorBinding;
import com.club.deportivo.model.JugadorEquipo;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class PlantillaAdapter extends RecyclerView.Adapter<PlantillaAdapter.VH> {

    public interface OnRemoverJugador { void alRemover(JugadorEquipo jugadorEquipo); }

    private final List<JugadorEquipo> lista = new ArrayList<>();
    private final OnRemoverJugador listener;

    public PlantillaAdapter(OnRemoverJugador listener) {
        this.listener = listener;
    }

    public void setLista(List<JugadorEquipo> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemPlantillaJugadorBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemPlantillaJugadorBinding b;

        VH(ItemPlantillaJugadorBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(JugadorEquipo je) {
            Context ctx = b.getRoot().getContext();
            b.tvDorsal.setText(je.dorsal > 0 ? "#" + je.dorsal : "#-");
            b.tvNombreJugadorPlantilla.setText(je.jugadorNombre);

            String pos = je.jugadorPosicion != null ? ctx.getString(je.jugadorPosicion.etiqueta) : "Sin posición";
            b.tvDetalleJugadorPlantilla.setText(pos + " · DNI " + je.jugadorDni);

            FotoUtils.cargar(b.ivAvatarJugador, je.jugadorFoto, 96);
            b.btnRemoverJugador.setOnClickListener(v -> listener.alRemover(je));
        }
    }
}
