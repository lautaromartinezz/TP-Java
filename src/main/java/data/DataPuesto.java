package data;

import java.util.LinkedList;

import entities.Puesto;
import util.AppLogger;

import java.sql.*;

public class DataPuesto {

	public LinkedList<Puesto> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Puesto> puestos = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery("select * from puesto");
			if (rs != null) {
				while (rs.next()) {
					puestos.add(Map(rs));
				}
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuesto.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuesto.class, "Error de base de datos", e);
			}
		}
		return puestos;
	}

	public Puesto GetOne(int id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Puesto puesto = new Puesto();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement("select * from puesto where id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				puesto = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuesto.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuesto.class, "Error de base de datos", e);
			}
		}
		return puesto;
	}

	private Puesto Map(ResultSet rs) throws SQLException {
		Puesto p = new Puesto();
		p.setId(rs.getInt("id"));
		p.setNombre(rs.getString("nombre"));
		p.setDescripcion(rs.getString("descripcion"));
		p.setUbicacion(rs.getString("ubicacion"));
		return p;
	}

	public void Add(Puesto p) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into puesto (nombre, descripcion, ubicacion) values (?, ?, ?)");
			pstmt.setString(1, p.getNombre());
			pstmt.setString(2, p.getDescripcion());
			pstmt.setString(3, p.getUbicacion());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataPuesto.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuesto.class, "Error de base de datos", e);
			}
		}
	}

	public void Update(Puesto p) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update puesto set nombre = ?, descripcion = ?, ubicacion = ? where id = ?");
			pstmt.setString(1, p.getNombre());
			pstmt.setString(2, p.getDescripcion());
			pstmt.setString(3, p.getUbicacion());
			pstmt.setInt(4, p.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataPuesto.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuesto.class, "Error de base de datos", e);
			}
		}
	}

	public void Delete(int id) {
		PreparedStatement pstmtResultados = null;
		PreparedStatement pstmtPuertas = null;
		PreparedStatement pstmtAsignaciones = null;
		PreparedStatement pstmtPuesto = null;
		try {
			String qResultados = "DELETE FROM resultado WHERE id_puerta_asignada IN (SELECT id FROM puerta_asignada WHERE id_puesto_asignado IN (SELECT id FROM puesto_asignado WHERE id_puesto = ?))";
			pstmtResultados = DbConnector.getInstancia().getConn().prepareStatement(qResultados);
			pstmtResultados.setInt(1, id);
			pstmtResultados.executeUpdate();

			String qPuertas = "DELETE FROM puerta_asignada WHERE id_puesto_asignado IN (SELECT id FROM puesto_asignado WHERE id_puesto = ?)";
			pstmtPuertas = DbConnector.getInstancia().getConn().prepareStatement(qPuertas);
			pstmtPuertas.setInt(1, id);
			pstmtPuertas.executeUpdate();

			String qAsignaciones = "DELETE FROM puesto_asignado WHERE id_puesto = ?";
			pstmtAsignaciones = DbConnector.getInstancia().getConn().prepareStatement(qAsignaciones);
			pstmtAsignaciones.setInt(1, id);
			pstmtAsignaciones.executeUpdate();

			pstmtPuesto = DbConnector.getInstancia().getConn().prepareStatement("DELETE FROM puesto WHERE id = ?");
			pstmtPuesto.setInt(1, id);
			pstmtPuesto.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataPuesto.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmtResultados != null) pstmtResultados.close();
				if (pstmtPuertas != null) pstmtPuertas.close();
				if (pstmtAsignaciones != null) pstmtAsignaciones.close();
				if (pstmtPuesto != null) pstmtPuesto.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuesto.class, "Error de base de datos", e);
			}
		}
	}
}
