package com.club.deportivo.ui.inscripcion;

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
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.InscripcionDao;
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.data.UsuarioDao;
import com.club.deportivo.databinding.FragmentInscripcionEquipoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Usuario;
import com.club.deportivo.ui.equipos.EquipoAdapter;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class InscripcionEquipoFragment extends Fragment {

    public static final String ARG_CAMPEONATO_ID = "campeonatoId";

    private FragmentInscripcionEquipoBinding b;
    private InscripcionDao inscripcionDao;
    private CampeonatoDao campeonatoDao;
    private SessionManager sesion;

    private EquipoAdapter adapterDisponibles;
    private InscripcionAdapter adapterInscritos;

    private long campeonatoId;
    private Campeonato campeonato;
    private Equipo equipoSeleccionado;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        inscripcionDao = new InscripcionDao(requireContext());
        campeonatoDao = new CampeonatoDao(requireContext());
        sesion = new SessionManager(requireContext());

        campeonatoId = getArguments() != null ? getArguments().getLong(ARG_CAMPEONATO_ID, 0) : 0;

        b.toolbar.setTitle(R.string.inscripciones_titulo);
        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        adapterDisponibles = new EquipoAdapter(e -> {
            equipoSeleccionado = e;
            adapterDisponibles.setSeleccionado(e.id);
        });
        b.rvEquiposDisponibles.setAdapter(adapterDisponibles);

        adapterInscritos = new InscripcionAdapter(ie -> desinscribir(ie.equipoId));
        adapterInscritos.setEsAdmin(sesion.esAdmin());
        b.rvEquiposInscritos.setAdapter(adapterInscritos);

        b.btnConfirmarInscripcion.setOnClickListener(v -> inscribir());

        cargar();
    }

    private void cargar() {
        if (b == null) return;
        AppExecutors.ejecutar(this, () -> {
            campeonato = campeonatoDao.obtener(campeonatoId);
            return inscripcionDao.listarInscripcionesPorCampeonato(campeonatoId);
        }, inscritos -> {
            if (campeonato != null) {
                b.tvNombreCampeonatoInscripcion.setText(campeonato.tituloCompleto());
            }
            adapterInscritos.setLista(inscritos);
            b.tvInscripcionesVacio.setVisibility(inscritos.isEmpty() ? View.VISIBLE : View.GONE);
            cargarDisponibles();
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void cargarDisponibles() {
        if (sesion.esDelegado()) {
            // Un delegado solo puede inscribir a su propio equipo
            long uid = sesion.getUsuarioId();
            UsuarioDao uDao = new UsuarioDao(requireContext());
            PersonaDao pDao = new PersonaDao(requireContext());
            EquipoDao eDao = new EquipoDao(requireContext());

            AppExecutors.ejecutar(this, () -> {
                Usuario u = uDao.obtener(uid);
                if (u != null && u.personaId != null) {
                    Persona p = pDao.obtener(u.personaId);
                    if (p != null) {
                        Equipo eq = eDao.obtenerPorDelegado(p.dni);
                        if (eq != null && !inscripcionDao.estaInscrito(campeonatoId, eq.id)) {
                            List<Equipo> soloMiEquipo = new ArrayList<>();
                            soloMiEquipo.add(eq);
                            return soloMiEquipo;
                        }
                    }
                }
                return new ArrayList<Equipo>();
            }, disponibles -> {
                adapterDisponibles.setLista(disponibles);
                b.tvSinEquiposDisponibles.setVisibility(disponibles.isEmpty() ? View.VISIBLE : View.GONE);
            }, null);
        } else {
            // El administrador puede inscribir cualquier equipo disponible
            AppExecutors.ejecutar(this, () -> inscripcionDao.listarEquiposDisponibles(campeonatoId), disponibles -> {
                adapterDisponibles.setLista(disponibles);
                b.tvSinEquiposDisponibles.setVisibility(disponibles.isEmpty() ? View.VISIBLE : View.GONE);
            }, null);
        }
    }

    private void inscribir() {
        if (equipoSeleccionado == null) {
            Toast.makeText(requireContext(), R.string.hint_equipo_elegir, Toast.LENGTH_SHORT).show();
            return;
        }

        long usuarioId = sesion.getUsuarioId();
        b.btnConfirmarInscripcion.setEnabled(false);

        AppExecutors.ejecutar(this, () -> {
            inscripcionDao.inscribir(campeonatoId, equipoSeleccionado.id, usuarioId);
            return true;
        }, ok -> {
            b.btnConfirmarInscripcion.setEnabled(true);
            equipoSeleccionado = null;
            adapterDisponibles.setSeleccionado(0);
            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
            cargar();
        }, e -> {
            b.btnConfirmarInscripcion.setEnabled(true);
            Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
        });
    }

    private void desinscribir(long equipoId) {
        if (!sesion.esAdmin()) return;
        AppExecutors.ejecutar(this, () -> {
            inscripcionDao.desinscribir(campeonatoId, equipoId);
            return true;
        }, ok -> cargar(), null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
