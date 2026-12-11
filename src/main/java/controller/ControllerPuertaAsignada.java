package controller;
import dto.AsignacionMonstruoDTO;
import java.util.List;
import data.DataPuertaAsignada;
import java.util.LinkedList;
import entities.PuertaAsignada;

public class ControllerPuertaAsignada {
	DataPuertaAsignada dda = new DataPuertaAsignada();
	
	public LinkedList<PuertaAsignada> GetAll(){
		return dda.GetAll();
	}
	public int contarPuertasPendientes(int idMonster) {
	    return new DataPuertaAsignada().contarPuertasPendientes(idMonster);
	}
	public List<AsignacionMonstruoDTO> getAllAsignaciones(int idMonster) {
	    return new data.DataPuertaAsignada().getAllAsignaciones(idMonster);
	}

	public List<AsignacionMonstruoDTO> getTop3Pendientes(int idMonster) {
	    return new DataPuertaAsignada().getTop3Pendientes(idMonster);
	}

	public int contarPuertasAsignadasHoy(java.sql.Date fecha) {
		return new DataPuertaAsignada().contarPuertasAsignadasHoy(fecha);
	}

	public List<AsignacionMonstruoDTO> getUltimasAsignadasHoy(java.sql.Date fecha, int limite) {
		return new DataPuertaAsignada().getUltimasAsignadasHoy(fecha, limite);
	}
	public LinkedList<PuertaAsignada> GetByPuestoAsignado(int idPuestoAsignado){
		return dda.GetByPuestoAsignado(idPuestoAsignado);
	}
	
	public PuertaAsignada GetOne(int id){
		return dda.GetOne(id);
	}
	public void eliminarPuertasSinResultado(int idPuestoAsignado, java.util.Set<Integer> puertasMantener) {
		dda.eliminarPuertasSinResultado(idPuestoAsignado, puertasMantener);
	}

	public boolean existePuertaEnPuesto(int idPuestoAsignado, int idPuerta) {
		return dda.existePuertaEnPuesto(idPuestoAsignado, idPuerta);
	}

	public boolean AsignacionValida(PuertaAsignada da) {
		return !dda.Exists(da.getPuestoAsignado().getId(), da.getPuerta().getId(), da.getId());
	}
	public void DeleteByPuestoAsignado(int idPuestoAsignado) {
		dda.DeleteByPuestoAsignado(idPuestoAsignado); // Usa tu variable instanciada
	}

	public boolean perteneceAMonstruo(int idPuertaAsignada, int idMonster) {
	    return dda.perteneceAMonstruo(idPuertaAsignada, idMonster);
	}

	public void Add(PuertaAsignada da) {
		dda.Add(da);
	}
	public boolean esAsignacionDeHoy(int idPuertaAsignada) {
		return dda.esAsignacionDeHoy(idPuertaAsignada);
	}
	public void Update(PuertaAsignada da) {
		dda.Update(da);
	}
	
	public void Delete(int id) {
		dda.Delete(id);
	}
}
