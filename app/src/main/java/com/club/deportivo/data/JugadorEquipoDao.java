package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.JugadorEquipoT;
import com.club.deportivo.model.JugadorEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Posicion;

import java.util.ArrayList;
import java.util.List;

public class JugadorEquipoDao {

    private final DbHelper helper;

    public JugadorEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public void agregarJugador(long equipoId, long personaId, int dorsal) {
        ContentValues v = new ContentValues();
        v.put(JugadorEquipoT.EQUIPO_ID, equipoId);
        v.put(JugadorEquipoT.PERSONA_ID, personaId);
        v.put(JugadorEquipoT.DORSAL, dorsal);
        helper.getWritableDatabase().insertOrThrow(JugadorEquipoT.TABLA, null, v);
    }

    public void removerJugador(long equipoId, long personaId) {
        helper.getWritableDatabase().delete(JugadorEquipoT.TABLA,
                JugadorEquipoT.EQUIPO_ID + " = ? AND " + JugadorEquipoT.PERSONA_ID + " = ?",
                new String[]{String.valueOf(equipoId), String.valueOf(personaId)});
    }

    public List<JugadorEquipo> listarPlantilla(long equipoId) {
        String sql =
                "SELECT je.*, (p.nombre || ' ' || p.apellidos) AS jugador_nombre, " +
                "p.dni AS jugador_dni, p.posicion AS jugador_posicion, p.foto AS jugador_foto " +
                "FROM jugador_equipo je " +
                "INNER JOIN persona p ON p.id = je.persona_id " +
                "WHERE je.equipo_id = ? " +
                "ORDER BY je.dorsal ASC, p.apellidos COLLATE NOCASE";

        List<JugadorEquipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(equipoId)})) {
            int iEqId = c.getColumnIndexOrThrow(JugadorEquipoT.EQUIPO_ID);
            int iPerId = c.getColumnIndexOrThrow(JugadorEquipoT.PERSONA_ID);
            int iDor = c.getColumnIndexOrThrow(JugadorEquipoT.DORSAL);
            int iReg = c.getColumnIndexOrThrow(JugadorEquipoT.FECHA_REGISTRO);
            int iNom = c.getColumnIndexOrThrow("jugador_nombre");
            int iDni = c.getColumnIndexOrThrow("jugador_dni");
            int iPos = c.getColumnIndexOrThrow("jugador_posicion");
            int iFoto = c.getColumnIndexOrThrow("jugador_foto");

            while (c.moveToNext()) {
                JugadorEquipo je = new JugadorEquipo();
                je.equipoId = c.getLong(iEqId);
                je.personaId = c.getLong(iPerId);
                je.dorsal = c.getInt(iDor);
                je.fechaRegistro = c.getString(iReg);
                je.jugadorNombre = c.getString(iNom);
                je.jugadorDni = c.getString(iDni);
                je.jugadorPosicion = Posicion.desdeBd(c.getString(iPos));
                je.jugadorFoto = c.getString(iFoto);
                lista.add(je);
            }
        }
        return lista;
    }

    /** Lista personas que son jugadores activos y que AÚN NO pertenecen a este equipo. */
    public List<Persona> listarJugadoresDisponiblesParaEquipo(long equipoId, String texto) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, 0 AS tiene_acceso FROM persona p WHERE p.activo = 1 AND p.es_jugador = 1 AND NOT EXISTS (" +
                "SELECT 1 FROM jugador_equipo je WHERE je.equipo_id = ? AND je.persona_id = p.id)");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(equipoId));

        String t = texto == null ? "" : texto.trim();
        if (!t.isEmpty()) {
            sql.append(" AND (p.dni LIKE ? OR (p.nombre || ' ' || p.apellidos) LIKE ?)");
            String param = "%" + t + "%";
            args.add(param);
            args.add(param);
        }

        sql.append(" ORDER BY p.apellidos COLLATE NOCASE LIMIT 30");

        List<Persona> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            int iId = c.getColumnIndexOrThrow("id");
            int iDni = c.getColumnIndexOrThrow("dni");
            int iNombre = c.getColumnIndexOrThrow("nombre");
            int iApellidos = c.getColumnIndexOrThrow("apellidos");
            int iFecha = c.getColumnIndexOrThrow("fecha_nacimiento");
            int iPos = c.getColumnIndexOrThrow("posicion");
            int iFoto = c.getColumnIndexOrThrow("foto");

            while (c.moveToNext()) {
                Persona p = new Persona();
                p.id = c.getLong(iId);
                p.dni = c.getString(iDni);
                p.nombre = c.getString(iNombre);
                p.apellidos = c.getString(iApellidos);
                p.fechaNacimiento = c.getString(iFecha);
                p.esJugador = true;
                p.posicion = Posicion.desdeBd(c.getString(iPos));
                p.foto = c.getString(iFoto);
                lista.add(p);
            }
        }
        return lista;
    }
}
