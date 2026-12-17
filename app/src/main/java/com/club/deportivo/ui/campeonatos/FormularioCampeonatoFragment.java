package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentFormularioCampeonatoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.util.AppExecutors;

import java.time.LocalDate;

public class FormularioCampeonatoFragment extends Fragment {

    private FragmentFormularioCampeonatoBinding b;
    private CampeonatoDao dao;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFormularioCampeonatoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new CampeonatoDao(requireContext());

        b.toolbar.setTitle(R.string.nuevo_campeonato);
        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        b.etAnio.setText(String.valueOf(LocalDate.now().getYear()));
        b.chipsEstadoCampeonato.check(R.id.chipAbierto);

        b.btnGuardarCampeonato.setOnClickListener(v -> guardar());
    }

    private void guardar() {
        b.tilDenominacion.setError(null);
        b.tilAnio.setError(null);

        String denom = texto(b.etDenominacion.getText());
        String temp = texto(b.etTemporada.getText());
        String anioStr = texto(b.etAnio.getText());

        if (denom.isEmpty()) {
            b.tilDenominacion.setError(getString(R.string.error_requerido));
            return;
        }

        int anio = LocalDate.now().getYear();
        try {
            if (!anioStr.isEmpty()) anio = Integer.parseInt(anioStr);
        } catch (NumberFormatException e) {
            b.tilAnio.setError(getString(R.string.error_requerido));
            return;
        }

        Campeonato c = new Campeonato();
        c.denominacion = denom;
        c.temporada = temp;
        c.anio = anio;
        c.estado = estadoElegido();

        b.btnGuardarCampeonato.setEnabled(false);
        AppExecutors.ejecutar(this, () -> dao.insertar(c), id -> {
            b.btnGuardarCampeonato.setEnabled(true);
            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
        }, e -> {
            b.btnGuardarCampeonato.setEnabled(true);
            Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
        });
    }

    private EstadoCampeonato estadoElegido() {
        int id = b.chipsEstadoCampeonato.getCheckedChipId();
        if (id == R.id.chipEnCurso) return EstadoCampeonato.EN_CURSO;
        if (id == R.id.chipFinalizado) return EstadoCampeonato.FINALIZADO;
        return EstadoCampeonato.ABIERTO;
    }

    private static String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
