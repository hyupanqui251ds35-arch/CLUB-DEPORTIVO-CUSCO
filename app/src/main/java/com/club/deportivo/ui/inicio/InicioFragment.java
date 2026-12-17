package com.club.deportivo.ui.inicio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.data.UsuarioDao;
import com.club.deportivo.databinding.FragmentInicioBinding;
import com.club.deportivo.model.Rol;
import com.club.deportivo.model.ResumenInicio;
import com.club.deportivo.model.Usuario;
import com.club.deportivo.ui.main.MainActivity;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Inicio (ADMIN y DELEGADO): saludo y totales de personas activas.
 */
public class InicioFragment extends Fragment {

    private FragmentInicioBinding b;

    private static class Datos {
        ResumenInicio resumen;
        Usuario usuario;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInicioBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        b.toolbar.setOnMenuItemClickListener(this::alElegirMenuToolbar);

        View.OnClickListener irAPersonas = v -> {
            BottomNavigationView barra = requireActivity().findViewById(R.id.bottomNav);
            if (barra != null && barra.getMenu().findItem(R.id.nav_personas) != null) {
                barra.setSelectedItemId(R.id.nav_personas);
            }
        };
        b.cardJugadores.setOnClickListener(irAPersonas);
        b.cardDelegados.setOnClickListener(irAPersonas);
        b.cardMenores.setOnClickListener(irAPersonas);

        b.cardSinAcceso.setOnClickListener(v -> irAUsuarios());
        b.btnGestionUsuarios.setOnClickListener(v -> irAUsuarios());

        cargar();
    }

    private void irAUsuarios() {
        NavHostFragment.findNavController(this).navigate(R.id.nav_usuarios);
    }

    private boolean alElegirMenuToolbar(MenuItem item) {
        if (item.getItemId() == R.id.action_perfil) {
            BottomNavigationView barra = requireActivity().findViewById(R.id.bottomNav);
            if (barra != null && barra.getMenu().findItem(R.id.nav_perfil) != null) {
                barra.setSelectedItemId(R.id.nav_perfil);
            } else {
                NavHostFragment.findNavController(this).navigate(R.id.nav_perfil);
            }
            return true;
        }
        if (item.getItemId() == R.id.action_cerrar_sesion) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setMessage(R.string.confirmar_cerrar_sesion)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.menu_cerrar_sesion, (d, w) ->
                            ((MainActivity) requireActivity()).cerrarSesion())
                    .show();
            return true;
        }
        return false;
    }

    private void cargar() {
        PersonaDao personaDao = new PersonaDao(requireContext());
        UsuarioDao usuarioDao = new UsuarioDao(requireContext());
        long usuarioId = new SessionManager(requireContext()).getUsuarioId();

        AppExecutors.ejecutar(this, () -> {
            Datos d = new Datos();
            d.resumen = personaDao.resumen();
            d.usuario = usuarioDao.obtener(usuarioId);
            return d;
        }, d -> {
            String nombre = d.usuario == null ? ""
                    : d.usuario.personaNombre != null ? d.usuario.personaNombre : d.usuario.email;
            b.tvSaludo.setText(getString(R.string.inicio_saludo, nombre));
            b.tvTotalJugadores.setText(String.valueOf(d.resumen.jugadores));
            b.tvTotalDelegados.setText(String.valueOf(d.resumen.delegados));
            b.tvTotalMenores.setText(String.valueOf(d.resumen.menores));
            b.tvTotalSinAcceso.setText(String.valueOf(d.resumen.sinAcceso));

            boolean esAdmin = d.usuario != null && Rol.ADMIN.equals(d.usuario.rol);
            b.btnGestionUsuarios.setVisibility(esAdmin ? View.VISIBLE : View.GONE);
        }, e -> b.tvSaludo.setText(R.string.error_titulo));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
