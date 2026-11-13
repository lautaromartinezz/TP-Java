package entities;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedList;

public class Nino {
	private int id;
	private String nombre;
	private Date fechaNacimiento;
	private Puerta puerta;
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
	public Date getFechaNacimiento() {
		return fechaNacimiento;
	}
	public void setFechaNacimiento(Date fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}
	public Puerta getPuerta() {
		return puerta;
	}
	public void setPuerta(Puerta puerta) {
		this.puerta = puerta;
	}
	public LinkedList<Miedo> getMiedos() {
		return miedos;
	}
	public void setMiedos(LinkedList<Miedo> miedos) {
		this.miedos = miedos;
	}

	public String getFechaNacimientoFormateada() {
		if (fechaNacimiento == null) { return ""; }
		return new SimpleDateFormat("dd/MM/yyyy").format(fechaNacimiento);
	}

	public String getFechaNacimientoInput() {
		if (fechaNacimiento == null) { return ""; }
		return new SimpleDateFormat("yyyy-MM-dd").format(fechaNacimiento);
	}

	public int getEdad() {
		if (fechaNacimiento == null) { return 0; }
		LocalDate nacimiento = java.time.Instant.ofEpochMilli(fechaNacimiento.getTime())
				.atZone(ZoneId.systemDefault()).toLocalDate();
		return Math.max(0, Period.between(nacimiento, LocalDate.now()).getYears());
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
		return "\nNino [id=" + id + ", nombre=" + nombre + ", fechaNacimiento=" + fechaNacimiento + "]";
	}
}
