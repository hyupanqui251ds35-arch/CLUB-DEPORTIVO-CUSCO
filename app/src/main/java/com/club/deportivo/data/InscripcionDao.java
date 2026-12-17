package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionDao {

    private final DbHelper helper;

    public InscripcionDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public boolean estaInscrito(long campeonatoId, long equipoId) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM inscripcion_equipo WHERE campeonato_id = ? AND equipo_id = ? LIMIT 1",
                new String[]{String.valueOf(campeonatoId), String.valueOf(equipoId)})) {
            return c.moveToFirst();
        }
    }

    public void inscribir(long campeonatoId, long equipoId, long usuarioId) {
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.CAMPEONATO_ID, campeonatoId);
        v.put(InscripcionEquipoT.EQUIPO_ID, equipoId);
        v.put(InscripcionEquipoT.REGISTRADO_POR, usuarioId);
        helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public void desinscribir(long campeonatoId, long equipoId) {
        helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                InscripcionEquipoT.CAMPEONATO_ID + " = ? AND " + InscripcionEquipoT.EQUIPO_ID + " = ?",
                new String[]{String.valueOf(campeonatoId), String.valueOf(equipoId)});
    }

    /** Lista todas las inscripciones para un campeonato con datos de equipo, campeonato y usuario. */
    public List<InscripcionEquipo> listarInscripcionesPorCampeonato(long campeonatoId) {
        String sql =
                "SELECT ie.*, c.denominacion AS campeonato_nombre, e.nombre AS equipo_nombre, " +
                "u.email AS usuario_email, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM inscripcion_equipo ie " +
                "INNER JOIN campeonato c ON c.id = ie.campeonato_id " +
                "INNER JOIN equipo e ON e.id = ie.equipo_id " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "LEFT JOIN usuario u ON u.id = ie.registrado_por " +
                "WHERE ie.campeonato_id = ? " +
                "ORDER BY e.nombre COLLATE NOCASE";

        List<InscripcionEquipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(campeonatoId)})) {
            int iCampId = c.getColumnIndexOrThrow(InscripcionEquipoT.CAMPEONATO_ID);
            int iEqId = c.getColumnIndexOrThrow(InscripcionEquipoT.EQUIPO_ID);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iRegPor = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iCampNom = c.getColumnIndexOrThrow("campeonato_nombre");
            int iEqNom = c.getColumnIndexOrThrow("equipo_nombre");
            int iEmail = c.getColumnIndexOrThrow("usuario_email");
            int iDelNom = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.campeonatoId = c.getLong(iCampId);
                ie.equipoId = c.getLong(iEqId);
                ie.fechaInscripcion = c.getString(iFecha);
                ie.registradoPor = c.getLong(iRegPor);
                ie.campeonatoNombre = c.getString(iCampNom);
                ie.equipoNombre = c.getString(iEqNom);
                ie.registradoPorEmail = c.getString(iEmail);
                ie.delegadoNombre = c.getString(iDelNom);
                lista.add(ie);
            }
        }
        return lista;
    }

    /** Lista equipos activos que AÚN NO están inscritos en el campeonato dado. */
    public List<Equipo> listarEquiposDisponibles(long campeonatoId) {
        String sql =
                "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
                "FROM equipo e " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE e.estado = 'ACTIVO' AND NOT EXISTS (" +
                "SELECT 1 FROM inscripcion_equipo ie WHERE ie.campeonato_id = ? AND ie.equipo_id = e.id" +
                ") ORDER BY e.nombre COLLATE NOCASE";

        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(campeonatoId)})) {
            int iId = c.getColumnIndexOrThrow("id");
            int iDni = c.getColumnIndexOrThrow("dni_delegado");
            int iNom = c.getColumnIndexOrThrow("nombre");
            int iLogo = c.getColumnIndexOrThrow("logotipo_url");
            int iDelNom = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.id = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNom);
                e.logotipoUrl = c.getString(iLogo);
                e.delegadoNombre = c.getString(iDelNom);
                lista.add(e);
            }
        }
        return lista;
    }
}
