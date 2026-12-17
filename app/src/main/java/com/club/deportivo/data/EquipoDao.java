package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoDao {

    private static final String SELECT_BASE =
            "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
            "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado ";

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Equipo> listar() {
        String sql = SELECT_BASE + "ORDER BY e.nombre COLLATE NOCASE";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Equipo obtener(long id) {
        String sql = SELECT_BASE + "WHERE e.id = ?";
        List<Equipo> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    @Nullable
    public Equipo obtenerPorDelegado(String dniDelegado) {
        String sql = SELECT_BASE + "WHERE e.dni_delegado = ?";
        List<Equipo> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado}));
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean existeNombre(String nombre, long excluirId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM equipo WHERE nombre = ? COLLATE NOCASE AND id <> ? LIMIT 1",
                new String[]{nombre.trim(), String.valueOf(excluirId)})) {
            return c.moveToFirst();
        }
    }

    public boolean existeDelegado(String dniDelegado, long excluirId) {
        if (dniDelegado == null || dniDelegado.isEmpty()) return false;
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM equipo WHERE dni_delegado = ? AND id <> ? LIMIT 1",
                new String[]{dniDelegado, String.valueOf(excluirId)})) {
            return c.moveToFirst();
        }
    }

    public long insertar(Equipo e) {
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, aValores(e));
    }

    public void actualizar(Equipo e) {
        helper.getWritableDatabase().update(EquipoT.TABLA, aValores(e),
                EquipoT.ID + " = ?", new String[]{String.valueOf(e.id)});
    }

    private ContentValues aValores(Equipo e) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, e.dniDelegado);
        v.put(EquipoT.NOMBRE, e.nombre == null ? "" : e.nombre.trim());
        v.put(EquipoT.LOGOTIPO_URL, e.logotipoUrl);
        v.put(EquipoT.ESTADO, e.estado != null ? e.estado.name() : EstadoEquipo.ACTIVO.name());
        return v;
    }

    private List<Equipo> leerLista(Cursor c) {
        List<Equipo> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDniDelegado = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iDelegadoNombre = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.id = c.getLong(iId);
                e.dniDelegado = c.getString(iDniDelegado);
                e.nombre = c.getString(iNombre);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = EstadoEquipo.desdeBd(c.getString(iEstado));
                e.delegadoNombre = c.getString(iDelegadoNombre);
                lista.add(e);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
