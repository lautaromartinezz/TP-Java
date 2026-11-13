package entities;

import java.util.LinkedList;

public class Monster {
	private int id;
	private String nombre;
	private int legajo;
	private String rolNombre;
	private int energiaTotal;
	private LinkedList<Miedo> miedos = new LinkedList<>();

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public int getLegajo() {
		return legajo;
	}
	public void setLegajo(int legajo) {
		this.legajo = legajo;
	}
	public String getRolNombre() {
		return rolNombre;
	}
	public void setRolNombre(String rolNombre) {
		this.rolNombre = rolNombre;
	}
	public int getEnergiaTotal() {
		return energiaTotal;
	}
	public void setEnergiaTotal(int energiaTotal) {
		this.energiaTotal = energiaTotal;
	}
	public LinkedList<Miedo> getMiedos() {
		return miedos;
	}
	public void setMiedos(LinkedList<Miedo> miedos) {
		this.miedos = miedos;
	}

	public boolean tieneMiedo(int idMiedo) {
		if (miedos == null) { return false; }
		for (Miedo m : miedos) {
			if (m.getId() == idMiedo) { return true; }
		}
		return false;
	}

	@Override
	public String toString() {
		return "\nMonster [id=" + id + ", nombre=" + nombre + ", legajo=" + legajo + ", energiaTotal=" + energiaTotal + "]";
	}
}
