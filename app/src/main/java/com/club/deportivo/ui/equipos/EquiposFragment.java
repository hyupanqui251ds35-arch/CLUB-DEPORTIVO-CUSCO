package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.databinding.FragmentEquiposBinding;
import com.club.deportivo.util.AppExecutors;

public class EquiposFragment extends Fragment {

    private FragmentEquiposBinding b;
    private EquipoAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentEquiposBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new EquipoAdapter(eq -> {
            Bundle args = new Bundle();
            args.putLong(PlantillaEquipoFragment.ARG_EQUIPO_ID, eq.id);
            NavHostFragment.findNavController(this).navigate(R.id.plantillaEquipoFragment, args);
        });
        b.rvEquipos.setAdapter(adapter);
        b.swipe.setOnRefreshListener(this::cargar);
        b.fabNuevoEquipo.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.formularioEquipoFragment));
        cargar();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        if (b == null) return;
        EquipoDao dao = new EquipoDao(requireContext());
        AppExecutors.ejecutar(this, dao::listar, lista -> {
            b.swipe.setRefreshing(false);
            adapter.setLista(lista);
            b.tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
        }, e -> {
            b.swipe.setRefreshing(false);
            b.tvVacio.setText(R.string.error_titulo);
            b.tvVacio.setVisibility(View.VISIBLE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
