package com.club.deportivo.ui.inscripcion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemInscripcionBinding;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.VH> {

    public interface OnEliminarInscripcion { void alEliminar(InscripcionEquipo inscripcion); }

    private final List<InscripcionEquipo> lista = new ArrayList<>();
    private final OnEliminarInscripcion listener;
    private boolean esAdmin = false;

    public InscripcionAdapter(OnEliminarInscripcion listener) {
        this.listener = listener;
    }

    public void setEsAdmin(boolean esAdmin) {
        this.esAdmin = esAdmin;
    }

    public void setLista(List<InscripcionEquipo> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemInscripcionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemInscripcionBinding b;

        VH(ItemInscripcionBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(InscripcionEquipo ie) {
            b.tvEquipoInscrito.setText(ie.equipoNombre);
            String del = ie.delegadoNombre != null ? ie.delegadoNombre : "Sin delegado";
            String reg = ie.registradoPorEmail != null ? ie.registradoPorEmail : "Admin";
            b.tvInscritoDetalle.setText("Delegado: " + del + " · Registrado por: " + reg);

            b.btnEliminarInscripcion.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
            b.btnEliminarInscripcion.setOnClickListener(v -> listener.alEliminar(ie));
        }
    }
}
