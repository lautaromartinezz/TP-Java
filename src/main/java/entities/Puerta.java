package entities;

public class Puerta {
	private int id;
	private String numero;
	private Nino nino;

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNumero() {
		return numero;
	}
	public void setNumero(String numero) {
		this.numero = numero;
	}
	public Nino getNino() {
		return nino;
	}
	public void setNino(Nino nino) {
		this.nino = nino;
	}

	@Override
	public String toString() {
		return "\nPuerta [id=" + id + ", numero=" + numero + "]";
	}
}
