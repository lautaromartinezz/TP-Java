package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Rol;
import util.AppLogger;

public class DataRol {

	private Rol Map(ResultSet rs) throws SQLException {
		Rol r = new Rol();
		r.setId(rs.getInt("id"));
		r.setNombre(rs.getString("nombre"));
		r.setDescripcion(rs.getString("descripcion"));
		r.setLegajoDesde(rs.getInt("legajo_desde"));
		r.setLegajoHasta(rs.getInt("legajo_hasta"));
		return r;
	}

	public LinkedList<Rol> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Rol> roles = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery("select * from rol order by legajo_desde");
			while (rs != null && rs.next()) {
				roles.add(Map(rs));
			}
		} catch (SQLException e) {
			AppLogger.error(DataRol.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataRol.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return roles;
	}

	public Rol GetByNombre(String nombre) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Rol rol = new Rol();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement("select * from rol where nombre = ?");
			pstmt.setString(1, nombre);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				rol = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataRol.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataRol.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return rol;
	}
}
