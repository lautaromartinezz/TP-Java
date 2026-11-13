package entities;

public class Rol {
	private int id;
	private String nombre;
	private String descripcion;
	private int legajoDesde;
	private int legajoHasta;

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
	public String getDescripcion() {
		return descripcion;
	}
	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}
	public int getLegajoDesde() {
		return legajoDesde;
	}
	public void setLegajoDesde(int legajoDesde) {
		this.legajoDesde = legajoDesde;
	}
	public int getLegajoHasta() {
		return legajoHasta;
	}
	public void setLegajoHasta(int legajoHasta) {
		this.legajoHasta = legajoHasta;
	}

	@Override
	public String toString() {
		return "Rol [id=" + id + ", nombre=" + nombre + ", legajoDesde=" + legajoDesde + ", legajoHasta=" + legajoHasta + "]";
	}
}
