package data;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Miedo;
import entities.Nino;
import entities.Puerta;
import util.AppLogger;

public class DataNino {

	private static final String SELECT_BASE =
		"select n.id, n.nombre, n.fecha_nacimiento, n.id_puerta, p.numero as puerta_numero "
		+ "from nino n "
		+ "inner join puerta p on p.id = n.id_puerta ";

	private Nino Map(ResultSet rs) throws SQLException {
		Nino n = new Nino();
		n.setId(rs.getInt("id"));
		n.setNombre(rs.getString("nombre"));
		n.setFechaNacimiento(rs.getDate("fecha_nacimiento"));

		Puerta p = new Puerta();
		p.setId(rs.getInt("id_puerta"));
		p.setNumero(rs.getString("puerta_numero"));
		n.setPuerta(p);
		return n;
	}

	public LinkedList<Nino> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Nino> ninos = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by n.nombre");
			while (rs != null && rs.next()) {
				ninos.add(Map(rs));
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
		for (Nino n : ninos) {
			n.setMiedos(getMiedosNino(n.getId()));
		}
		return ninos;
	}

	public Nino GetOne(int id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Nino nino = new Nino();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where n.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				nino = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
		if (nino.getId() != 0) {
			nino.setMiedos(getMiedosNino(nino.getId()));
		}
		return nino;
	}

	public LinkedList<Puerta> GetPuertasLibres() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Puerta> puertas = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(
				"select p.id, p.numero from puerta p "
				+ "left join nino n on n.id_puerta = p.id "
				+ "where n.id is null order by p.numero");
			while (rs != null && rs.next()) {
				Puerta p = new Puerta();
				p.setId(rs.getInt("id"));
				p.setNumero(rs.getString("numero"));
				puertas.add(p);
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return puertas;
	}

	public boolean ExistsPuertaOcupada(int idPuerta, int excludeId) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		boolean exists = false;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select count(*) as total from nino where id_puerta = ? and id <> ?");
			pstmt.setInt(1, idPuerta);
			pstmt.setInt(2, excludeId);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				exists = rs.getInt("total") > 0;
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return exists;
	}

	public void Add(Nino n) {
		PreparedStatement pstmt = null;
		ResultSet keyResultSet = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into nino (nombre, fecha_nacimiento, id_puerta) values (?, ?, ?)",
				PreparedStatement.RETURN_GENERATED_KEYS);
			pstmt.setString(1, n.getNombre());
			pstmt.setDate(2, new Date(n.getFechaNacimiento().getTime()));
			pstmt.setInt(3, n.getPuerta().getId());
			pstmt.executeUpdate();
			keyResultSet = pstmt.getGeneratedKeys();
			if (keyResultSet != null && keyResultSet.next()) {
				n.setId(keyResultSet.getInt(1));
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (keyResultSet != null) keyResultSet.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void Update(Nino n) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update nino set nombre = ?, fecha_nacimiento = ?, id_puerta = ? where id = ?");
			pstmt.setString(1, n.getNombre());
			pstmt.setDate(2, new Date(n.getFechaNacimiento().getTime()));
			pstmt.setInt(3, n.getPuerta().getId());
			pstmt.setInt(4, n.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void Delete(int id) {
		PreparedStatement pstmtMiedos = null;
		PreparedStatement pstmtNino = null;
		try {
			pstmtMiedos = DbConnector.getInstancia().getConn().prepareStatement("delete from nino_miedo where id_nino = ?");
			pstmtMiedos.setInt(1, id);
			pstmtMiedos.executeUpdate();

			pstmtNino = DbConnector.getInstancia().getConn().prepareStatement("delete from nino where id = ?");
			pstmtNino.setInt(1, id);
			pstmtNino.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmtMiedos != null) pstmtMiedos.close();
				if (pstmtNino != null) pstmtNino.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public LinkedList<Miedo> getMiedosNino(int idNino) {
		LinkedList<Miedo> miedos = new LinkedList<>();
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select m.id, m.nombre from nino_miedo nm "
				+ "inner join miedo m on m.id = nm.id_miedo where nm.id_nino = ? order by m.nombre");
			pstmt.setInt(1, idNino);
			rs = pstmt.executeQuery();
			while (rs != null && rs.next()) {
				Miedo m = new Miedo();
				m.setId(rs.getInt("id"));
				m.setNombre(rs.getString("nombre"));
				miedos.add(m);
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return miedos;
	}

	public LinkedList<Integer> getMiedosAsignados(int idNino) {
		LinkedList<Integer> miedos = new LinkedList<>();
		for (Miedo m : getMiedosNino(idNino)) {
			miedos.add(m.getId());
		}
		return miedos;
	}

	public void actualizarMiedos(int idNino, String[] idMiedos) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement("delete from nino_miedo where id_nino = ?");
			pstmt.setInt(1, idNino);
			pstmt.executeUpdate();
			pstmt.close();

			if (idMiedos != null && idMiedos.length > 0) {
				pstmt = DbConnector.getInstancia().getConn().prepareStatement(
					"insert into nino_miedo (id_nino, id_miedo) values (?, ?)");
				for (String idMiedo : idMiedos) {
					pstmt.setInt(1, idNino);
					pstmt.setInt(2, Integer.parseInt(idMiedo));
					pstmt.executeUpdate();
				}
			}
		} catch (SQLException e) {
			AppLogger.error(DataNino.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {
				AppLogger.warn(DataNino.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}
}
