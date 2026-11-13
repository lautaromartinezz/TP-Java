package controller;

import java.util.LinkedList;

import data.DataMonster;
import dto.MonsterRankingDTO;
import entities.Miedo;
import entities.Monster;

public class ControllerMonster {
	private DataMonster dm = new DataMonster();

	public LinkedList<Monster> GetAll() {
		return dm.GetAll();
	}

	public LinkedList<Monster> GetRanking() {
		return dm.GetRanking();
	}

	public LinkedList<MonsterRankingDTO> GetRanking(String orderBy, java.sql.Date desde, java.sql.Date hasta) {
		return dm.GetRanking(orderBy, desde, hasta);
	}

	public Monster GetOne(int id) {
		return dm.GetOne(id);
	}

	public void Add(Monster m, String rol, String password) {
		dm.Add(m, rol, password);
	}

	public void Update(Monster m, String rol, String password) {
		dm.Update(m, rol, password);
	}

	public void Delete(int id) {
		dm.Delete(id);
	}

	public LinkedList<Integer> getMiedosAsignados(int idMonster) {
		return dm.getMiedosAsignados(idMonster);
	}

	public LinkedList<Miedo> getMiedos(int idMonster) {
		return dm.getMiedos(idMonster);
	}

	public void actualizarMiedos(int idMonster, String[] idMiedos) {
		dm.actualizarMiedos(idMonster, idMiedos);
	}
}
