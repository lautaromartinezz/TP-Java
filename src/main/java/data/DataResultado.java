package data;

import dto.AsignacionMonstruoDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;

import entities.Monster;
import entities.Nino;
import entities.Puesto;
import entities.PuestoAsignado;
import entities.Puerta;
import entities.PuertaAsignada;
import entities.Resultado;
import util.AppLogger;

import java.sql.*;

public class DataResultado {

	private static final String SELECT_BASE =
		"select r.id, r.fecha, r.energia_generada, r.id_puerta_asignada, "
		+ "pa.fecha as pa_fecha, pa.id_monster, pa.id_puesto, da.id_puesto_asignado, "
		+ "m.nombre as monster_nombre, "
		+ "p.nombre as puesto_nombre, p.descripcion as puesto_descripcion, "
		+ "d.id as id_puerta, d.numero as puerta_numero, "
		+ "n.id as id_nino, n.nombre as nino_nombre, n.fecha_nacimiento as nino_fecha "
		+ "from resultado r "
		+ "inner join puerta_asignada da on da.id = r.id_puerta_asignada "
		+ "inner join puesto_asignado pa on pa.id = da.id_puesto_asignado "
		+ "inner join monster m on m.id = pa.id_monster "
		+ "inner join puesto p on p.id = pa.id_puesto "
		+ "inner join puerta d on d.id = da.id_puerta "
		+ "left join nino n on n.id_puerta = d.id ";

	private Resultado Map(ResultSet rs) throws SQLException {
		Resultado r = new Resultado();
		r.setId(rs.getInt("id"));
		r.setFecha(rs.getTimestamp("fecha"));
		r.setEnergiaGenerada(rs.getInt("energia_generada"));

		Monster monster = new Monster();
		monster.setId(rs.getInt("id_monster"));
		monster.setNombre(rs.getString("monster_nombre"));

		Puesto puesto = new Puesto();
		puesto.setId(rs.getInt("id_puesto"));
		puesto.setNombre(rs.getString("puesto_nombre"));
		puesto.setDescripcion(rs.getString("puesto_descripcion"));

		PuestoAsignado pa = new PuestoAsignado();
		pa.setId(rs.getInt("id_puesto_asignado"));
		pa.setFecha(rs.getDate("pa_fecha"));
		pa.setMonster(monster);
		pa.setPuesto(puesto);

		Puerta puerta = new Puerta();
		puerta.setId(rs.getInt("id_puerta"));
		puerta.setNumero(rs.getString("puerta_numero"));

		int idNino = rs.getInt("id_nino");
		if (!rs.wasNull()) {
			Nino nino = new Nino();
			nino.setId(idNino);
			nino.setNombre(rs.getString("nino_nombre"));
			nino.setFechaNacimiento(rs.getDate("nino_fecha"));
			puerta.setNino(nino);
		}

		PuertaAsignada da = new PuertaAsignada();
		da.setId(rs.getInt("id_puerta_asignada"));
		da.setPuestoAsignado(pa);
		da.setPuerta(puerta);
		r.setPuertaAsignada(da);

		return r;
	}

	public List<AsignacionMonstruoDTO> getTop3Historial(int idMonster) {
		List<AsignacionMonstruoDTO> lista = new ArrayList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT r.id AS idResultado, p.numero AS numeroPuerta, "
				+ "pu.nombre AS nombrePuesto, n.nombre AS nombreNino, r.energia_generada, r.fecha "
				+ "FROM resultado r "
				+ "INNER JOIN puerta_asignada pa ON r.id_puerta_asignada = pa.id "
				+ "INNER JOIN puerta p ON pa.id_puerta = p.id "
				+ "LEFT JOIN nino n ON n.id_puerta = p.id "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "INNER JOIN puesto pu ON pas.id_puesto = pu.id "
				+ "WHERE pas.id_monster = ? "
				+ "ORDER BY r.fecha DESC LIMIT 3";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			while (rs.next()) {
				AsignacionMonstruoDTO dto = new AsignacionMonstruoDTO();
				dto.setIdAsignacion(rs.getInt("idResultado"));
				dto.setNumeroPuerta(rs.getString("numeroPuerta"));
				dto.setNombrePuesto(rs.getString("nombrePuesto"));
				dto.setNombreNino(rs.getString("nombreNino"));
				dto.setEnergiaGenerada(rs.getInt("energia_generada"));
				dto.setFecha(rs.getTimestamp("fecha"));
				dto.setEstado("Completado");
				lista.add(dto);
			}
		} catch (Exception e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return lista;
	}

	public List<AsignacionMonstruoDTO> getHistorialSustos(int idMonster) {
		List<AsignacionMonstruoDTO> lista = new ArrayList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT r.id AS idResultado, p.numero AS numeroPuerta, "
				+ "pu.nombre AS nombrePuesto, n.nombre AS nombreNino, r.energia_generada, r.fecha "
				+ "FROM resultado r "
				+ "INNER JOIN puerta_asignada pa ON r.id_puerta_asignada = pa.id "
				+ "INNER JOIN puerta p ON pa.id_puerta = p.id "
				+ "LEFT JOIN nino n ON n.id_puerta = p.id "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "INNER JOIN puesto pu ON pas.id_puesto = pu.id "
				+ "WHERE pas.id_monster = ? "
				+ "ORDER BY r.fecha DESC";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			while (rs.next()) {
				AsignacionMonstruoDTO dto = new AsignacionMonstruoDTO();
				dto.setIdAsignacion(rs.getInt("idResultado"));
				dto.setNumeroPuerta(rs.getString("numeroPuerta"));
				dto.setNombrePuesto(rs.getString("nombrePuesto"));
				dto.setNombreNino(rs.getString("nombreNino"));
				dto.setEnergiaGenerada(rs.getInt("energia_generada"));
				dto.setFecha(rs.getTimestamp("fecha"));
				dto.setEstado("Completado");
				lista.add(dto);
			}
		} catch (Exception e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return lista;
	}

	public LinkedList<Resultado> GetAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Resultado> resultados = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by r.fecha desc");
			if (rs != null) {
				while (rs.next()) {
					resultados.add(Map(rs));
				}
			}
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (stmt != null) stmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataResultado.class, "Error al cerrar recurso JDBC", e);
			}
		}
		for (Resultado r : resultados) {
			enrichNino(r);
		}
		return resultados;
	}

	private void enrichNino(Resultado r) {
		if (r != null && r.getPuertaAsignada() != null && r.getPuertaAsignada().getPuerta() != null
				&& r.getPuertaAsignada().getPuerta().getNino() != null) {
			Nino n = r.getPuertaAsignada().getPuerta().getNino();
			n.setMiedos(new DataNino().getMiedosNino(n.getId()));
		}
	}

	public Resultado GetOne(int id) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Resultado resultado = new Resultado();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where r.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();
			if (rs != null && rs.next()) {
				resultado = Map(rs);
			}
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataResultado.class, "Error al cerrar recurso JDBC", e);
			}
		}
		enrichNino(resultado);
		return resultado;
	}

	public int sumarEnergiaTotal(int idMonster) {
		int total = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT SUM(r.energia_generada) AS total FROM resultado r "
				+ "INNER JOIN puerta_asignada pa ON r.id_puerta_asignada = pa.id "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "WHERE pas.id_monster = ?";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			if (rs.next()) { total = rs.getInt("total"); }
		} catch (Exception e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.error(DataResultado.class, "Error de base de datos", e); }
		}
		return total;
	}

	public int promedioEnergia(int idMonster) {
		int promedio = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT ROUND(COALESCE(AVG(r.energia_generada), 0)) AS promedio FROM resultado r "
				+ "INNER JOIN puerta_asignada pa ON r.id_puerta_asignada = pa.id "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "WHERE pas.id_monster = ?";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setInt(1, idMonster);
			rs = stmt.executeQuery();
			if (rs.next()) { promedio = rs.getInt("promedio"); }
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return promedio;
	}

	public int promedioEnergiaPlanta() {
		int promedio = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				"SELECT ROUND(COALESCE(AVG(energia_generada), 0)) AS promedio FROM resultado");
			rs = stmt.executeQuery();
			if (rs.next()) { promedio = rs.getInt("promedio"); }
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return promedio;
	}

	public int sumarEnergiaHoy(java.sql.Date fecha) {
		int total = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT COALESCE(SUM(energia_generada), 0) AS total FROM resultado WHERE DATE(fecha) = ?";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setDate(1, fecha);
			rs = stmt.executeQuery();
			if (rs.next()) { total = rs.getInt("total"); }
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return total;
	}

	public List<java.util.Map<String, Object>> getEnergiaPorDia(java.sql.Date desde, java.sql.Date hasta) {
		List<java.util.Map<String, Object>> lista = new ArrayList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT DATE(fecha) AS dia, COALESCE(SUM(energia_generada), 0) AS total "
				+ "FROM resultado WHERE DATE(fecha) BETWEEN ? AND ? "
				+ "GROUP BY DATE(fecha) ORDER BY dia ASC";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setDate(1, desde);
			stmt.setDate(2, hasta);
			rs = stmt.executeQuery();
			while (rs.next()) {
				java.util.Map<String, Object> fila = new java.util.LinkedHashMap<>();
				fila.put("fecha", rs.getString("dia"));
				fila.put("total", rs.getInt("total"));
				lista.add(fila);
			}
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataResultado.class, "Error al cerrar recurso JDBC", e); }
		}
		return lista;
	}

	public void Add(Resultado r) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into resultado (id_puerta_asignada, fecha, energia_generada) values (?, ?, ?)");
			pstmt.setInt(1, r.getPuertaAsignada().getId());
			pstmt.setTimestamp(2, new Timestamp(r.getFecha().getTime()));
			pstmt.setInt(3, r.getEnergiaGenerada());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataResultado.class, "Error de base de datos", e);
			}
		}
	}

	public void Update(Resultado r) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update resultado set id_puerta_asignada = ?, fecha = ?, energia_generada = ? where id = ?");
			pstmt.setInt(1, r.getPuertaAsignada().getId());
			pstmt.setTimestamp(2, new Timestamp(r.getFecha().getTime()));
			pstmt.setInt(3, r.getEnergiaGenerada());
			pstmt.setInt(4, r.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataResultado.class, "Error de base de datos", e);
			}
		}
	}

	public void Delete(int id) {
		PreparedStatement pstmt = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement("delete from resultado where id = ?");
			pstmt.setInt(1, id);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataResultado.class, "Error de base de datos", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataResultado.class, "Error de base de datos", e);
			}
		}
	}
}
