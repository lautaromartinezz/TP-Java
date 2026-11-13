package controller;

import java.util.LinkedList;

import data.DataNino;
import entities.Miedo;
import entities.Nino;
import entities.Puerta;

public class ControllerNino {
	private DataNino dn = new DataNino();

	public LinkedList<Nino> GetAll() {
		return dn.GetAll();
	}

	public Nino GetOne(int id) {
		return dn.GetOne(id);
	}

	public LinkedList<Puerta> GetPuertasLibres() {
		return dn.GetPuertasLibres();
	}

	public boolean PuertaDisponible(int idPuerta, int excludeId) {
		return !dn.ExistsPuertaOcupada(idPuerta, excludeId);
	}

	public void Add(Nino n) {
		dn.Add(n);
	}

	public void Update(Nino n) {
		dn.Update(n);
	}

	public void Delete(int id) {
		dn.Delete(id);
	}

	public LinkedList<Integer> getMiedosAsignados(int idNino) {
		return dn.getMiedosAsignados(idNino);
	}

	public LinkedList<Miedo> getMiedos(int idNino) {
		return dn.getMiedosNino(idNino);
	}

	public void actualizarMiedos(int idNino, String[] idMiedos) {
		dn.actualizarMiedos(idNino, idMiedos);
	}
}
