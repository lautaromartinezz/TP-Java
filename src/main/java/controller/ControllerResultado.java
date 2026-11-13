package controller;
import dto.AsignacionMonstruoDTO;
import java.util.List;

import java.util.LinkedList;

import data.DataResultado;
import entities.Resultado;

public class ControllerResultado {
	DataResultado dr = new DataResultado();

	public LinkedList<Resultado> GetAll() {
		return dr.GetAll();
	}

	public Resultado GetOne(int id) {
		return dr.GetOne(id);
	}

	public List<AsignacionMonstruoDTO> getHistorialSustos(int idMonster) {
		return new DataResultado().getHistorialSustos(idMonster);
	}

	public List<AsignacionMonstruoDTO> getTop3Historial(int idMonster) {
		return new DataResultado().getTop3Historial(idMonster);
	}

	public void Add(Resultado r) {
		dr.Add(r);
	}

	public void Update(Resultado r) {
		dr.Update(r);
	}

	public int sumarEnergiaTotal(int idMonster) {
		return new DataResultado().sumarEnergiaTotal(idMonster);
	}

	public int promedioEnergia(int idMonster) {
		return new DataResultado().promedioEnergia(idMonster);
	}

	public int promedioEnergiaPlanta() {
		return new DataResultado().promedioEnergiaPlanta();
	}

	public int sumarEnergiaHoy(java.sql.Date fecha) {
		return new DataResultado().sumarEnergiaHoy(fecha);
	}

	public java.util.List<java.util.Map<String, Object>> getEnergiaPorDia(java.sql.Date desde, java.sql.Date hasta) {
		return new DataResultado().getEnergiaPorDia(desde, hasta);
	}

	public void Delete(int id) {
		dr.Delete(id);
	}
}
