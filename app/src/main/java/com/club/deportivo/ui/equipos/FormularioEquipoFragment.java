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
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.data.UsuarioDao;
import com.club.deportivo.databinding.FragmentFormularioEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.FiltroPersonas;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Usuario;
import com.club.deportivo.ui.personas.PersonaAdapter;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

public class FormularioEquipoFragment extends Fragment {

    private FragmentFormularioEquipoBinding b;
    private EquipoDao equipoDao;
    private PersonaDao personaDao;
    private SessionManager sesion;
    private PersonaAdapter personaAdapter;
    private Persona delegadoSeleccionado;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable buscar = this::buscarDelegados;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFormularioEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        equipoDao = new EquipoDao(requireContext());
        personaDao = new PersonaDao(requireContext());
        sesion = new SessionManager(requireContext());

        b.toolbar.setTitle(R.string.nuevo_equipo);
        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        personaAdapter = new PersonaAdapter(p -> {
            delegadoSeleccionado = p;
            personaAdapter.setSeleccionada(p.id);
            b.tilBuscarDelegado.setHelperText("Delegado: " + p.nombreCompleto());
        });
        b.rvDelegados.setAdapter(personaAdapter);

        if (sesion.esDelegado()) {
            // El delegado se auto-asigna a su propio equipo
            long uid = sesion.getUsuarioId();
            UsuarioDao uDao = new UsuarioDao(requireContext());
            AppExecutors.ejecutar(this, () -> {
                Usuario u = uDao.obtener(uid);
                if (u != null && u.personaId != null) {
                    return personaDao.obtener(u.personaId);
                }
                return null;
            }, p -> {
                if (p != null) {
                    delegadoSeleccionado = p;
                    b.tilBuscarDelegado.setHelperText("Delegado: " + p.nombreCompleto());
                    b.tilBuscarDelegado.setEnabled(false);
                    b.rvDelegados.setVisibility(View.GONE);
                }
            }, null);
            b.swActivoEquipo.setEnabled(false);
        } else {
            b.etBuscarDelegado.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
                @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
                @Override public void afterTextChanged(Editable s) {
                    handler.removeCallbacks(buscar);
                    handler.postDelayed(buscar, 300);
                }
            });
            buscarDelegados();
        }

        b.btnGuardarEquipo.setOnClickListener(v -> guardar());
    }

    private void buscarDelegados() {
        if (b == null) return;
        String t = texto(b.etBuscarDelegado.getText());
        FiltroPersonas f = new FiltroPersonas();
        f.texto = t;
        f.tipo = FiltroPersonas.TIPO_DELEGADOS;
        AppExecutors.ejecutar(this, () -> personaDao.listar(f), lista -> personaAdapter.setLista(lista), null);
    }

    private void guardar() {
        b.tilNombreEquipo.setError(null);
        String nombre = texto(b.etNombreEquipo.getText());

        if (nombre.isEmpty()) {
            b.tilNombreEquipo.setError(getString(R.string.error_requerido));
            return;
        }

        if (delegadoSeleccionado == null) {
            Toast.makeText(requireContext(), "Debe seleccionar un delegado para el equipo", Toast.LENGTH_SHORT).show();
            return;
        }

        Equipo e = new Equipo();
        e.nombre = nombre;
        e.dniDelegado = delegadoSeleccionado.dni;
        e.estado = b.swActivoEquipo.isChecked() ? EstadoEquipo.ACTIVO : EstadoEquipo.INACTIVO;

        b.btnGuardarEquipo.setEnabled(false);
        AppExecutors.ejecutar(this, () -> {
            if (equipoDao.existeNombre(nombre, 0)) return -1L;
            if (equipoDao.existeDelegado(e.dniDelegado, 0)) return -2L;
            return equipoDao.insertar(e);
        }, res -> {
            b.btnGuardarEquipo.setEnabled(true);
            if (res == -1L) {
                b.tilNombreEquipo.setError("Ya existe un equipo con este nombre");
                return;
            }
            if (res == -2L) {
                Toast.makeText(requireContext(), "El delegado ya representa a otro equipo", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
        }, error -> {
            b.btnGuardarEquipo.setEnabled(true);
            Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
        });
    }

    private static String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(buscar);
        b = null;
    }
}
