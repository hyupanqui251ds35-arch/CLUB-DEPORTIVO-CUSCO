package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoDao {

    private static final String SELECT_BASE =
            "SELECT c.*, " +
            "(SELECT COUNT(*) FROM inscripcion_equipo ie WHERE ie.campeonato_id = c.id) AS total_equipos " +
            "FROM campeonato c ";

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = SELECT_BASE + "ORDER BY c.anio DESC, c.denominacion COLLATE NOCASE";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Campeonato obtener(long id) {
        String sql = SELECT_BASE + "WHERE c.id = ?";
        List<Campeonato> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    public long insertar(Campeonato c) {
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, aValores(c));
    }

    public void actualizar(Campeonato c) {
        helper.getWritableDatabase().update(CampeonatoT.TABLA, aValores(c),
                CampeonatoT.ID + " = ?", new String[]{String.valueOf(c.id)});
    }

    private ContentValues aValores(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion == null ? "" : c.denominacion.trim());
        v.put(CampeonatoT.TEMPORADA, c.temporada);
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, c.puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado != null ? c.estado.name() : EstadoCampeonato.ABIERTO.name());
        return v;
    }

    private List<Campeonato> leerLista(Cursor c) {
        List<Campeonato> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iPVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iPEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEstado = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);
            int iTotal = c.getColumnIndexOrThrow("total_equipos");

            while (c.moveToNext()) {
                Campeonato camp = new Campeonato();
                camp.id = c.getLong(iId);
                camp.denominacion = c.getString(iDenom);
                camp.temporada = c.getString(iTemp);
                camp.anio = c.getInt(iAnio);
                camp.fechaInicio = c.getString(iInicio);
                camp.fechaFin = c.getString(iFin);
                camp.puntosVictoria = c.getInt(iPVic);
                camp.puntosEmpate = c.getInt(iPEmp);
                camp.estado = EstadoCampeonato.desdeBd(c.getString(iEstado));
                camp.totalEquiposInscritos = c.getInt(iTotal);
                lista.add(camp);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
