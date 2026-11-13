package controller;

import java.util.LinkedList;

import data.DataMonster;
import data.DataPuerta;
import entities.Miedo;
import entities.Nino;
import entities.Puerta;

public class ControllerPuerta {
	private DataPuerta dp = new DataPuerta();

	public LinkedList<Puerta> GetAll() {
		return dp.GetAll();
	}

	public Puerta GetOne(int id) {
		return dp.GetOne(id);
	}

	public void Add(Puerta p) {
		dp.Add(p);
	}

	public void Update(Puerta p) {
		dp.Update(p);
	}

	public boolean Delete(int id) {
		return dp.Delete(id);
	}

	public int contarPuertasLibres() {
		return dp.contarPuertasLibres();
	}

	public boolean esCompatible(int idMonster, int idPuerta) {
		Puerta puerta = dp.GetOne(idPuerta);
		Nino nino = puerta.getNino();
		if (nino == null || nino.getMiedos() == null || nino.getMiedos().isEmpty()) {
			return false;
		}
		java.util.HashSet<Integer> miedosMonster = new java.util.HashSet<>();
		for (Integer idMiedo : new DataMonster().getMiedosAsignados(idMonster)) {
			miedosMonster.add(idMiedo);
		}
		for (Miedo m : nino.getMiedos()) {
			if (miedosMonster.contains(m.getId())) {
				return true;
			}
		}
		return false;
	}
}
