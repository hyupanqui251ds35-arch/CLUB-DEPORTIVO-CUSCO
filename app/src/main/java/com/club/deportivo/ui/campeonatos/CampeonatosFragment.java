package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentCampeonatosBinding;
import com.club.deportivo.ui.inscripcion.InscripcionEquipoFragment;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

public class CampeonatosFragment extends Fragment {

    private FragmentCampeonatosBinding b;
    private CampeonatoAdapter adapter;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentCampeonatosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());

        adapter = new CampeonatoAdapter(c -> {
            Bundle args = new Bundle();
            args.putLong(InscripcionEquipoFragment.ARG_CAMPEONATO_ID, c.id);
            NavHostFragment.findNavController(this).navigate(R.id.inscripcionEquipoFragment, args);
        });
        b.rvCampeonatos.setAdapter(adapter);
        b.swipe.setOnRefreshListener(this::cargar);

        // Solo el Administrador puede crear nuevos campeonatos
        b.fabNuevoCampeonato.setVisibility(sesion.esAdmin() ? View.VISIBLE : View.GONE);
        b.fabNuevoCampeonato.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.formularioCampeonatoFragment));
        cargar();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        if (b == null) return;
        CampeonatoDao dao = new CampeonatoDao(requireContext());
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
