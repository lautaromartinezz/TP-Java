package dto;

public class MonsterRankingDTO {
    private int id;
    private String nombre;
    private int legajo;
    private String rolNombre;
    private int energiaTotal;
    private int cantidadSustos;
    private double promedioEnergia;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getLegajo() { return legajo; }
    public void setLegajo(int legajo) { this.legajo = legajo; }

    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }

    public int getEnergiaTotal() { return energiaTotal; }
    public void setEnergiaTotal(int energiaTotal) { this.energiaTotal = energiaTotal; }

    public int getCantidadSustos() { return cantidadSustos; }
    public void setCantidadSustos(int cantidadSustos) { this.cantidadSustos = cantidadSustos; }

    public double getPromedioEnergia() { return promedioEnergia; }
    public void setPromedioEnergia(double promedioEnergia) { this.promedioEnergia = promedioEnergia; }

    public String getIniciales() {
        if (nombre == null || nombre.trim().isEmpty()) { return "?"; }
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, 1).toUpperCase();
        }
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }
}
