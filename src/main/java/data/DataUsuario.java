package data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import entities.Usuario;
import util.AppLogger;
import util.PasswordUtil;

public class DataUsuario {

	private static final String SELECT_BASE =
		"select u.id, u.username, u.password, u.id_rol, u.id_monster, "
		+ "r.nombre as rol_nombre, m.nombre as monster_nombre, m.legajo "
		+ "from usuario u "
		+ "inner join rol r on r.id = u.id_rol "
		+ "inner join monster m on m.id = u.id_monster ";

	private Usuario Map(ResultSet rs) throws SQLException {
		Usuario u = new Usuario();
		u.setId(rs.getInt("id"));
		u.setUsername(rs.getString("username"));
		u.setPassword(rs.getString("password"));
		u.setIdRol(rs.getInt("id_rol"));
		u.setRolNombre(rs.getString("rol_nombre"));
		u.setIdMonster(rs.getInt("id_monster"));
		u.setMonsterNombre(rs.getString("monster_nombre"));
		u.setLegajo(rs.getInt("legajo"));
		return u;
	}

	public Usuario login(int legajo, String password) {
		PreparedStatement pstmt = null;
		PreparedStatement pstmtUpdate = null;
		ResultSet rs = null;
		Usuario usuario = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				SELECT_BASE + "where m.legajo = ?");
			pstmt.setInt(1, legajo);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				String hashGuardado = rs.getString("password");

				if (PasswordUtil.verify(password, hashGuardado)) {
					usuario = Map(rs);
				} else if (hashGuardado != null && !hashGuardado.startsWith("$2a$") && hashGuardado.equals(password)) {
					usuario = Map(rs);
					pstmtUpdate = DbConnector.getInstancia().getConn().prepareStatement(
						"update usuario set password = ? where id = ?");
					pstmtUpdate.setString(1, PasswordUtil.hash(password));
					pstmtUpdate.setInt(2, usuario.getId());
					pstmtUpdate.executeUpdate();
				}
			}
		} catch (SQLException e) {
			AppLogger.error(DataUsuario.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				if (pstmtUpdate != null) pstmtUpdate.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataUsuario.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return usuario;
	}

	public Usuario GetByMonster(int idMonster) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Usuario usuario = new Usuario();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				SELECT_BASE + "where u.id_monster = ?");
			pstmt.setInt(1, idMonster);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				usuario = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataUsuario.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataUsuario.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return usuario;
	}

	public void Add(int idMonster, String username, String password, int idRol) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into usuario (username, password, id_rol, id_monster) values (?, ?, ?, ?)");
			pstmt.setString(1, username);
			pstmt.setString(2, PasswordUtil.hash(password));
			pstmt.setInt(3, idRol);
			pstmt.setInt(4, idMonster);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataUsuario.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataUsuario.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void UpdateByMonster(int idMonster, String password, int idRol) {
		PreparedStatement pstmt = null;
		try {
			if (password != null && !password.trim().isEmpty()) {
				pstmt = DbConnector.getInstancia().getConn().prepareStatement(
					"update usuario set password = ?, id_rol = ? where id_monster = ?");
				pstmt.setString(1, PasswordUtil.hash(password));
				pstmt.setInt(2, idRol);
				pstmt.setInt(3, idMonster);
			} else {
				pstmt = DbConnector.getInstancia().getConn().prepareStatement(
					"update usuario set id_rol = ? where id_monster = ?");
				pstmt.setInt(1, idRol);
				pstmt.setInt(2, idMonster);
			}
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataUsuario.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataUsuario.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}

	public void DeleteByMonster(int idMonster) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"delete from usuario where id_monster = ?");
			pstmt.setInt(1, idMonster);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataUsuario.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataUsuario.class, "Error al cerrar recurso JDBC", e);
			}
		}
	}
}