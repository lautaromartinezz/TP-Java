package controller;

import java.util.LinkedList;

import data.DataRol;
import entities.Rol;

public class ControllerRol {
	private DataRol dr = new DataRol();

	public LinkedList<Rol> GetAll() {
		return dr.GetAll();
	}

	public Rol GetByNombre(String nombre) {
		return dr.GetByNombre(nombre);
	}
}
