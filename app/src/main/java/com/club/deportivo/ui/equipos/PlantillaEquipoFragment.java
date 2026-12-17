package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.JugadorEquipoDao;
import com.club.deportivo.databinding.FragmentPlantillaEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.ui.personas.PersonaAdapter;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.FotoUtils;

public class PlantillaEquipoFragment extends Fragment {

    public static final String ARG_EQUIPO_ID = "equipoId";

    private FragmentPlantillaEquipoBinding b;
    private EquipoDao equipoDao;
    private JugadorEquipoDao jugadorEquipoDao;

    private PersonaAdapter adapterDisponibles;
    private PlantillaAdapter adapterPlantilla;

    private long equipoId;
    private Equipo equipo;
    private Persona jugadorSeleccionado;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable buscar = this::cargarDisponibles;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentPlantillaEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        equipoDao = new EquipoDao(requireContext());
        jugadorEquipoDao = new JugadorEquipoDao(requireContext());

        equipoId = getArguments() != null ? getArguments().getLong(ARG_EQUIPO_ID, 0) : 0;

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        adapterDisponibles = new PersonaAdapter(p -> {
            jugadorSeleccionado = p;
            adapterDisponibles.setSeleccionada(p.id);
            b.tilBuscarJugadorPlantilla.setHelperText("Seleccionado: " + p.nombreCompleto());
        });
        b.rvJugadoresDisponibles.setAdapter(adapterDisponibles);

        adapterPlantilla = new PlantillaAdapter(je -> removerJugador(je.personaId));
        b.rvPlantillaJugadores.setAdapter(adapterPlantilla);

        b.etBuscarJugadorPlantilla.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void afterTextChanged(Editable s) {
                handler.removeCallbacks(buscar);
                handler.postDelayed(buscar, 300);
            }
        });

        b.btnAgregarAEquipo.setOnClickListener(v -> agregarJugador());

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> {
            equipo = equipoDao.obtener(equipoId);
            return jugadorEquipoDao.listarPlantilla(equipoId);
        }, plantilla -> {
            if (equipo != null) {
                b.tvNombreEquipoPlantilla.setText(equipo.nombre);
                String del = equipo.delegadoNombre != null ? equipo.delegadoNombre : "Sin delegado";
                b.tvDelegadoPlantilla.setText("Delegado: " + del);
                FotoUtils.cargar(b.ivLogoEquipoPlantilla, equipo.logotipoUrl, 112);
            }
            adapterPlantilla.setLista(plantilla);
            b.tvPlantillaVacia.setVisibility(plantilla.isEmpty() ? View.VISIBLE : View.GONE);
            cargarDisponibles();
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void cargarDisponibles() {
        if (b == null) return;
        String t = b.etBuscarJugadorPlantilla.getText() == null ? "" : b.etBuscarJugadorPlantilla.getText().toString();
        AppExecutors.ejecutar(this, () -> jugadorEquipoDao.listarJugadoresDisponiblesParaEquipo(equipoId, t),
                disponibles -> adapterDisponibles.setLista(disponibles), null);
    }

    private void agregarJugador() {
        if (jugadorSeleccionado == null) {
            Toast.makeText(requireContext(), "Seleccione un jugador de la lista", Toast.LENGTH_SHORT).show();
            return;
        }

        String dorsalStr = b.etDorsal.getText() == null ? "" : b.etDorsal.getText().toString().trim();
        int dorsal = 0;
        try {
            if (!dorsalStr.isEmpty()) dorsal = Integer.parseInt(dorsalStr);
        } catch (NumberFormatException ignorado) { }

        long pid = jugadorSeleccionado.id;
        int d = dorsal;
        b.btnAgregarAEquipo.setEnabled(false);

        AppExecutors.ejecutar(this, () -> {
            jugadorEquipoDao.agregarJugador(equipoId, pid, d);
            return true;
        }, ok -> {
            b.btnAgregarAEquipo.setEnabled(true);
            jugadorSeleccionado = null;
            adapterDisponibles.setSeleccionada(0);
            b.etDorsal.setText("");
            b.tilBuscarJugadorPlantilla.setHelperText(null);
            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
            cargar();
        }, e -> {
            b.btnAgregarAEquipo.setEnabled(true);
            Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
        });
    }

    private void removerJugador(long personaId) {
        AppExecutors.ejecutar(this, () -> {
            jugadorEquipoDao.removerJugador(equipoId, personaId);
            return true;
        }, ok -> cargar(), null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(buscar);
        b = null;
    }
}
