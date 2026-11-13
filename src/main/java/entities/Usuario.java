package entities;

public class Usuario {
	private int id;
	private String username;
	private String password;
	private int idRol;
	private String rolNombre;
	private int idMonster;
	private String monsterNombre;
	private int legajo;

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public int getIdRol() {
		return idRol;
	}
	public void setIdRol(int idRol) {
		this.idRol = idRol;
	}
	public String getRolNombre() {
		return rolNombre;
	}
	public void setRolNombre(String rolNombre) {
		this.rolNombre = rolNombre;
	}
	public int getIdMonster() {
		return idMonster;
	}
	public void setIdMonster(int idMonster) {
		this.idMonster = idMonster;
	}
	public String getMonsterNombre() {
		return monsterNombre;
	}
	public void setMonsterNombre(String monsterNombre) {
		this.monsterNombre = monsterNombre;
	}
	public int getLegajo() {
		return legajo;
	}
	public void setLegajo(int legajo) {
		this.legajo = legajo;
	}

	@Override
	public String toString() {
		return "Usuario [id=" + id + ", username=" + username + ", idRol=" + idRol + ", idMonster=" + idMonster + "]";
	}
}
