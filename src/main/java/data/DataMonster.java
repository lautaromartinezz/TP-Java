package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import entities.Miedo;
import entities.Monster;
import entities.Rol;
import util.AppLogger;

public class DataMonster {

	private static final String SELECT_BASE =
		"select m.id, m.nombre, m.legajo, r.nombre as rol_nombre, r.id as id_rol "
		+ "from monster m "
		+ "left join usuario u on u.id_monster = m.id "
		+ "left join rol r on r.id = u.id_rol ";

	public LinkedList<Monster> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Monster> mons = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by m.nombre");
			while (rs != null && rs.next()) {
				mons.add(Map(rs));
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
		for (Monster m : mons) {
			m.setMiedos(getMiedos(m.getId()));
		}
		return mons;
	}

	public LinkedList<Monster> GetRanking() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Monster> mons = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(
				"select m.id, m.nombre, coalesce(sum(r.energia_generada), 0) as energia_total "
				+ "from monster m "
				+ "left join puesto_asignado pa on pa.id_monster = m.id "
				+ "left join puerta_asignada da on da.id_puesto_asignado = pa.id "
				+ "left join resultado r on r.id_puerta_asignada = da.id "
				+ "group by m.id, m.nombre "
				+ "order by energia_total desc, m.nombre asc");
			while (rs != null && rs.next()) {
				Monster m = new Monster();
				m.setId(rs.getInt("id"));
				m.setNombre(rs.getString("nombre"));
				m.setEnergiaTotal(rs.getInt("energia_total"));
				mons.add(m);
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return mons;
	}

	public Monster GetOne(int id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Monster mon = new Monster();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where m.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				mon = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
		if (mon.getId() != 0) {
			mon.setMiedos(getMiedos(mon.getId()));
		}
		return mon;
	}

	public void Add(Monster m, String rolNombre, String password) {
		PreparedStatement pstmt = null;
		ResultSet keyResultSet = null;
		try {
			Rol rol = new DataRol().GetByNombre(rolNombre);
			String sql = "select coalesce(max(legajo), 0) as max_legajo from monster where legajo between ? and ?";
			PreparedStatement pstmtLegajo = DbConnector.getInstancia().getConn().prepareStatement(sql);
			pstmtLegajo.setInt(1, rol.getLegajoDesde());
			pstmtLegajo.setInt(2, rol.getLegajoHasta());
			ResultSet rsLegajo = pstmtLegajo.executeQuery();
			int maxLegajo = 0;
			if (rsLegajo != null && rsLegajo.next()) {
				maxLegajo = rsLegajo.getInt("max_legajo");
			}
			int legajo = (maxLegajo == 0) ? rol.getLegajoDesde() + 1 : maxLegajo + 1;
			rsLegajo.close();
			pstmtLegajo.close();

			m.setLegajo(legajo);
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into monster (nombre, legajo) values (?, ?)",
				PreparedStatement.RETURN_GENERATED_KEYS);
			pstmt.setString(1, m.getNombre());
			pstmt.setInt(2, legajo);
			pstmt.executeUpdate();
			keyResultSet = pstmt.getGeneratedKeys();
			if (keyResultSet != null && keyResultSet.next()) {
				m.setId(keyResultSet.getInt(1));
			}
			new DataUsuario().Add(m.getId(), String.valueOf(legajo), password, rol.getId());
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (keyResultSet != null) keyResultSet.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void Update(Monster m, String rolNombre, String password) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update monster set nombre = ? where id = ?");
			pstmt.setString(1, m.getNombre());
			pstmt.setInt(2, m.getId());
			pstmt.executeUpdate();
			pstmt.close();

			Rol rol = new DataRol().GetByNombre(rolNombre);
			new DataUsuario().UpdateByMonster(m.getId(), password, rol.getId());
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void Delete(int id) {
		PreparedStatement pstmtResultados = null;
		PreparedStatement pstmtPuertas = null;
		PreparedStatement pstmtPuestos = null;
		PreparedStatement pstmtMiedos = null;
		PreparedStatement pstmtUsuario = null;
		PreparedStatement pstmtMonster = null;

		try {
			String qResultados = "delete from resultado where id_puerta_asignada in (select id from puerta_asignada where id_puesto_asignado in (select id from puesto_asignado where id_monster = ?))";
			pstmtResultados = DbConnector.getInstancia().getConn().prepareStatement(qResultados);
			pstmtResultados.setInt(1, id);
			pstmtResultados.executeUpdate();

			String qPuertas = "delete from puerta_asignada where id_puesto_asignado in (select id from puesto_asignado where id_monster = ?)";
			pstmtPuertas = DbConnector.getInstancia().getConn().prepareStatement(qPuertas);
			pstmtPuertas.setInt(1, id);
			pstmtPuertas.executeUpdate();

			String qPuestos = "delete from puesto_asignado where id_monster = ?";
			pstmtPuestos = DbConnector.getInstancia().getConn().prepareStatement(qPuestos);
			pstmtPuestos.setInt(1, id);
			pstmtPuestos.executeUpdate();

			String qMiedos = "delete from monster_miedo where id_monster = ?";
			pstmtMiedos = DbConnector.getInstancia().getConn().prepareStatement(qMiedos);
			pstmtMiedos.setInt(1, id);
			pstmtMiedos.executeUpdate();

			String qUsuario = "delete from usuario where id_monster = ?";
			pstmtUsuario = DbConnector.getInstancia().getConn().prepareStatement(qUsuario);
			pstmtUsuario.setInt(1, id);
			pstmtUsuario.executeUpdate();

			String qMonster = "delete from monster where id = ?";
			pstmtMonster = DbConnector.getInstancia().getConn().prepareStatement(qMonster);
			pstmtMonster.setInt(1, id);
			pstmtMonster.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmtResultados != null) pstmtResultados.close();
				if (pstmtPuertas != null) pstmtPuertas.close();
				if (pstmtPuestos != null) pstmtPuestos.close();
				if (pstmtMiedos != null) pstmtMiedos.close();
				if (pstmtUsuario != null) pstmtUsuario.close();
				if (pstmtMonster != null) pstmtMonster.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public LinkedList<Integer> getMiedosAsignados(int idMonster) {
		LinkedList<Integer> miedos = new LinkedList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select id_miedo from monster_miedo where id_monster = ?");
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			while (rs != null && rs.next()) {
				miedos.add(rs.getInt("id_miedo"));
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.warn(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return miedos;
	}

	public LinkedList<Miedo> getMiedos(int idMonster) {
		LinkedList<Miedo> miedos = new LinkedList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select m.id, m.nombre from monster_miedo mm "
				+ "inner join miedo m on m.id = mm.id_miedo where mm.id_monster = ? order by m.nombre");
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			while (rs != null && rs.next()) {
				Miedo m = new Miedo();
				m.setId(rs.getInt("id"));
				m.setNombre(rs.getString("nombre"));
				miedos.add(m);
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.warn(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return miedos;
	}

	public void actualizarMiedos(int idMonster, String[] idMiedos) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement("delete from monster_miedo where id_monster = ?");
			stmt.setInt(1, idMonster);
			stmt.executeUpdate();
			stmt.close();

			if (idMiedos != null && idMiedos.length > 0) {
				stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"insert into monster_miedo (id_monster, id_miedo) values (?, ?)");
				for (String idMiedo : idMiedos) {
					stmt.setInt(1, idMonster);
					stmt.setInt(2, Integer.parseInt(idMiedo));
					stmt.executeUpdate();
				}
			}
		} catch (SQLException e) {
			AppLogger.error(DataMonster.class, "Error de base de datos", e);
		} finally {
			try {
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {
				AppLogger.warn(DataMonster.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	private Monster Map(ResultSet rs) throws SQLException {
		Monster m = new Monster();
		m.setId(rs.getInt("id"));
		m.setNombre(rs.getString("nombre"));
		m.setLegajo(rs.getInt("legajo"));
		m.setRolNombre(rs.getString("rol_nombre"));
		return m;
	}
}
