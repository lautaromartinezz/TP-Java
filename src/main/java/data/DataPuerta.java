package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Nino;
import entities.Puerta;
import util.AppLogger;

public class DataPuerta {

	private static final String SELECT_BASE =
		"select p.id, p.numero, n.id as id_nino, n.nombre as nino_nombre, n.fecha_nacimiento as nino_fecha "
		+ "from puerta p "
		+ "left join nino n on n.id_puerta = p.id ";

	private Puerta Map(ResultSet rs) throws SQLException {
		Puerta p = new Puerta();
		p.setId(rs.getInt("id"));
		p.setNumero(rs.getString("numero"));

		int idNino = rs.getInt("id_nino");
		if (!rs.wasNull()) {
			Nino n = new Nino();
			n.setId(idNino);
			n.setNombre(rs.getString("nino_nombre"));
			n.setFechaNacimiento(rs.getDate("nino_fecha"));
			p.setNino(n);
		}
		return p;
	}

	public LinkedList<Puerta> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Puerta> puertas = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by p.numero");
			while (rs != null && rs.next()) {
				puertas.add(Map(rs));
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
		for (Puerta p : puertas) {
			enrichNino(p);
		}
		return puertas;
	}

	private void enrichNino(Puerta p) {
		if (p != null && p.getNino() != null) {
			p.getNino().setMiedos(new DataNino().getMiedosNino(p.getNino().getId()));
		}
	}

	public Puerta GetOne(int id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Puerta puerta = new Puerta();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where p.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				puerta = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
		enrichNino(puerta);
		return puerta;
	}

	public void Add(Puerta p) {
		PreparedStatement pstmt = null;
		ResultSet keyResultSet = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into puerta (numero) values (?)",
				PreparedStatement.RETURN_GENERATED_KEYS);
			pstmt.setString(1, p.getNumero());
			pstmt.executeUpdate();
			keyResultSet = pstmt.getGeneratedKeys();
			if (keyResultSet != null && keyResultSet.next()) {
				p.setId(keyResultSet.getInt(1));
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (keyResultSet != null) keyResultSet.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void Update(Puerta p) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update puerta set numero = ? where id = ?");
			pstmt.setString(1, p.getNumero());
			pstmt.setInt(2, p.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public int contarPuertasLibres() {
		int total = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select count(*) as total from puerta p left join nino n on n.id_puerta = p.id where n.id is null");
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				total = rs.getInt("total");
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return total;
	}

	public boolean ExistsNino(int idPuerta) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		boolean exists = false;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select count(*) as total from nino where id_puerta = ?");
			pstmt.setInt(1, idPuerta);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				exists = rs.getInt("total") > 0;
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return exists;
	}

	public boolean Delete(int id) {
		if (ExistsNino(id)) {
			return false;
		}
		PreparedStatement pstmtResultados = null;
		PreparedStatement pstmtAsignadas = null;
		PreparedStatement pstmtPuerta = null;
		try {
			String qResultados = "delete from resultado where id_puerta_asignada in (select id from puerta_asignada where id_puerta = ?)";
			pstmtResultados = DbConnector.getInstancia().getConn().prepareStatement(qResultados);
			pstmtResultados.setInt(1, id);
			pstmtResultados.executeUpdate();

			String qAsignadas = "delete from puerta_asignada where id_puerta = ?";
			pstmtAsignadas = DbConnector.getInstancia().getConn().prepareStatement(qAsignadas);
			pstmtAsignadas.setInt(1, id);
			pstmtAsignadas.executeUpdate();

			pstmtPuerta = DbConnector.getInstancia().getConn().prepareStatement("delete from puerta where id = ?");
			pstmtPuerta.setInt(1, id);
			pstmtPuerta.executeUpdate();
			return true;
		} catch (SQLException e) {
			AppLogger.error(DataPuerta.class, "Error de base de datos", e);
			return false;
		} finally {
			try {
				if (pstmtResultados != null) pstmtResultados.close();
				if (pstmtAsignadas != null) pstmtAsignadas.close();
				if (pstmtPuerta != null) pstmtPuerta.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuerta.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}
}
