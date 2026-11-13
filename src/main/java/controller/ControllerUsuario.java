package controller;

import data.DataUsuario;
import entities.Usuario;

public class ControllerUsuario {
	private DataUsuario du = new DataUsuario();

	public Usuario login(int legajo, String password) {
		return du.login(legajo, password);
	}

	public Usuario GetByMonster(int idMonster) {
		return du.GetByMonster(idMonster);
	}
}
