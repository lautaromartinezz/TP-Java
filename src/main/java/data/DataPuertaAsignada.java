package data;

import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

import entities.Monster;
import entities.Nino;
import entities.Puesto;
import entities.PuestoAsignado;
import entities.Puerta;
import entities.PuertaAsignada;
import dto.AsignacionMonstruoDTO;
import util.AppLogger;

public class DataPuertaAsignada {

	private static final String SELECT_BASE =
		"select da.id, da.id_puesto_asignado, da.id_puerta, "
		+ "pa.fecha, pa.id_monster, pa.id_puesto, "
		+ "m.nombre as monster_nombre, "
		+ "p.nombre as puesto_nombre, p.descripcion as puesto_descripcion, "
		+ "d.numero as puerta_numero, "
		+ "n.id as id_nino, n.nombre as nino_nombre, n.fecha_nacimiento as nino_fecha "
		+ "from puerta_asignada da "
		+ "inner join puesto_asignado pa on pa.id = da.id_puesto_asignado "
		+ "inner join monster m on m.id = pa.id_monster "
		+ "inner join puesto p on p.id = pa.id_puesto "
		+ "inner join puerta d on d.id = da.id_puerta "
		+ "left join nino n on n.id_puerta = d.id ";

	private PuertaAsignada Map(ResultSet rs) throws SQLException {
		PuertaAsignada da = new PuertaAsignada();
		da.setId(rs.getInt("id"));

		Monster monster = new Monster();
		monster.setId(rs.getInt("id_monster"));
		monster.setNombre(rs.getString("monster_nombre"));

		Puesto puesto = new Puesto();
		puesto.setId(rs.getInt("id_puesto"));
		puesto.setNombre(rs.getString("puesto_nombre"));
		puesto.setDescripcion(rs.getString("puesto_descripcion"));

		PuestoAsignado pa = new PuestoAsignado();
		pa.setId(rs.getInt("id_puesto_asignado"));
		pa.setFecha(rs.getDate("fecha"));
		pa.setMonster(monster);
		pa.setPuesto(puesto);
		da.setPuestoAsignado(pa);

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
		da.setPuerta(puerta);

		return da;
	}

	private void enrichNino(PuertaAsignada da) {
		if (da != null && da.getPuerta() != null && da.getPuerta().getNino() != null) {
			Nino n = da.getPuerta().getNino();
			n.setMiedos(new DataNino().getMiedosNino(n.getId()));
		}
	}

	public List<AsignacionMonstruoDTO> getAllAsignaciones(int idMonster) {
	    List<AsignacionMonstruoDTO> lista = new ArrayList<>();
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT pa.id AS idAsignacion, p.numero AS numeroPuerta, " +
	                       "pu.nombre AS nombrePuesto, n.nombre AS nombreNino, " +
	                       "pas.fecha AS fechaAsignacion, r.energia_generada, r.fecha " +
	                       "FROM puerta_asignada pa " +
	                       "INNER JOIN puerta p ON pa.id_puerta = p.id " +
	                       "LEFT JOIN nino n ON n.id_puerta = p.id " +
	                       "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id " +
	                       "INNER JOIN puesto pu ON pas.id_puesto = pu.id " +
	                       "LEFT JOIN resultado r ON r.id_puerta_asignada = pa.id " +
	                       "WHERE pas.id_monster = ? " +
	                       "ORDER BY pas.fecha DESC, pa.id DESC";
	        stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        stmt.setInt(1, idMonster);
	        rs = stmt.executeQuery();
	        
	        while (rs.next()) {
	            AsignacionMonstruoDTO dto = new AsignacionMonstruoDTO();
	            dto.setIdAsignacion(rs.getInt("idAsignacion"));
	            dto.setNumeroPuerta(rs.getString("numeroPuerta"));
	            dto.setNombreNino(rs.getString("nombreNino"));
	            dto.setNombrePuesto(rs.getString("nombrePuesto"));
	            dto.setFechaAsignacion(rs.getDate("fechaAsignacion"));
	            if (rs.getObject("energia_generada") != null) {
	                dto.setEnergiaGenerada(rs.getInt("energia_generada"));
	                dto.setFecha(rs.getTimestamp("fecha"));
	                dto.setEstado("Completado");
	            } else {
	                dto.setEstado("Pendiente");
	            }
	            lista.add(dto);
	        }
	    } catch (Exception e) { AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e); } 
	    finally {
	        try { if(rs!=null) rs.close(); if(stmt!=null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
	    }
	    return lista;
	}

	public LinkedList<PuertaAsignada> GetAll() {
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<PuertaAsignada> puertas = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by pa.fecha desc, m.nombre asc, d.numero asc");

			if (rs!=null) {
				while(rs.next()) {
					puertas.add(Map(rs));
				}
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
		for (PuertaAsignada da : puertas) {
			enrichNino(da);
		}
		return puertas;
	}

	public void eliminarPuertasSinResultado(int idPuestoAsignado, java.util.Set<Integer> puertasMantener) {
		PreparedStatement pstmt = null;
		try {
			StringBuilder sql = new StringBuilder(
				"DELETE FROM puerta_asignada " +
				"WHERE id_puesto_asignado = ? " +
				"AND id NOT IN (SELECT id_puerta_asignada FROM resultado) "
			);
			if (puertasMantener != null && !puertasMantener.isEmpty()) {
				sql.append("AND id_puerta NOT IN (");
				for (int i = 0; i < puertasMantener.size(); i++) {
					sql.append(i == 0 ? "?" : ",?");
				}
				sql.append(")");
			}
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(sql.toString());
			int idx = 1;
			pstmt.setInt(idx++, idPuestoAsignado);
			if (puertasMantener != null) {
				for (Integer idPuerta : puertasMantener) {
					pstmt.setInt(idx++, idPuerta);
				}
			}
			pstmt.executeUpdate();
		} catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error al eliminar puertas sin resultado", e);
		} finally {
			try {
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {}
		}
	}

	public boolean existePuertaEnPuesto(int idPuestoAsignado, int idPuerta) {
		boolean existe = false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"SELECT COUNT(*) AS total FROM puerta_asignada WHERE id_puesto_asignado = ? AND id_puerta = ?");
			pstmt.setInt(1, idPuestoAsignado);
			pstmt.setInt(2, idPuerta);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				existe = rs.getInt("total") > 0;
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error al verificar puerta asignada", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {}
		}
		return existe;
	}

	public boolean perteneceAMonstruo(int idPuertaAsignada, int idMonster) {
	    boolean ok = false;
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT 1 FROM puerta_asignada pa " +
	                       "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id " +
	                       "WHERE pa.id = ? AND pas.id_monster = ?";
	        pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        pstmt.setInt(1, idPuertaAsignada);
	        pstmt.setInt(2, idMonster);
	        rs = pstmt.executeQuery();
	        ok = rs.next();
	    } catch (Exception e) {
	        AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
	    } finally {
	        try { if(rs != null) rs.close(); if(pstmt != null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
	    }
	    return ok;
	}

	public boolean esAsignacionDeHoy(int idPuertaAsignada) {
	    boolean ok = false;
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT 1 FROM puerta_asignada pa " +
	                       "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id " +
	                       "WHERE pa.id = ? AND pas.fecha = CURDATE()";
	        pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        pstmt.setInt(1, idPuertaAsignada);
	        rs = pstmt.executeQuery();
	        ok = rs.next();
	    } catch (Exception e) {
	        AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
	    } finally {
	        try { if(rs != null) rs.close(); if(pstmt != null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
	    }
	    return ok;
	}

	public void DeleteByPuestoAsignado(int idPuestoAsignado) {
	    java.sql.PreparedStatement pstmt = null;
	    try {
	        String sql = "DELETE FROM puerta_asignada WHERE id_puesto_asignado = ?";
	        pstmt = DbConnector.getInstancia().getConn().prepareStatement(sql);
	        pstmt.setInt(1, idPuestoAsignado);
	        pstmt.executeUpdate();
	    } catch (java.sql.SQLException e) {
	        AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
	    } finally {
	        try { if(pstmt!=null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch(Exception e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
	    }
	}

	public int contarPuertasPendientes(int idMonster) {
	    int cantidad = 0;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT COUNT(*) AS total FROM puerta_asignada pa " +
	                       "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id " +
	                       "LEFT JOIN resultado r ON r.id_puerta_asignada = pa.id " +
	                       "WHERE pas.id_monster = ? AND pas.fecha = CURDATE() AND r.id IS NULL";
	        stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        stmt.setInt(1, idMonster);
	        rs = stmt.executeQuery();
	        if (rs.next()) { cantidad = rs.getInt("total"); }
	    } catch (Exception e) {
	        AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
	    } finally {
	        try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e); }
	    }
	    return cantidad;
	}

	public List<AsignacionMonstruoDTO> getTop3Pendientes(int idMonster) {
	    List<AsignacionMonstruoDTO> lista = new ArrayList<>();
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT pa.id AS idAsignacion, p.id AS idPuerta, p.numero AS numeroPuerta, pu.nombre AS nombrePuesto, " +
	                       "n.nombre AS nombreNino " +
	                       "FROM puerta_asignada pa " +
	                       "INNER JOIN puerta p ON pa.id_puerta = p.id " +
	                       "LEFT JOIN nino n ON n.id_puerta = p.id " +
	                       "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id " +
	                       "INNER JOIN puesto pu ON pas.id_puesto = pu.id " +
	                       "LEFT JOIN resultado r ON r.id_puerta_asignada = pa.id " +
	                       "WHERE pas.id_monster = ? AND pas.fecha = CURDATE() AND r.id IS NULL " +
	                       "LIMIT 3";
	        stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        stmt.setInt(1, idMonster);
	        rs = stmt.executeQuery();
	        while (rs.next()) {
	            AsignacionMonstruoDTO dto = new AsignacionMonstruoDTO();
	            dto.setIdAsignacion(rs.getInt("idAsignacion"));
	            dto.setIdPuerta(rs.getInt("idPuerta"));
	            dto.setNumeroPuerta(rs.getString("numeroPuerta"));
	            dto.setNombreNino(rs.getString("nombreNino"));
	            dto.setNombrePuesto(rs.getString("nombrePuesto"));
	            dto.setEstado("Pendiente");
	            lista.add(dto);
	        }
	    } catch (Exception e) {
	        AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
	    } finally {
	        try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) { AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e); }
	    }
	    return lista;
	}

	public int contarPuertasAsignadasHoy(java.sql.Date fecha) {
		int total = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT COUNT(*) AS total FROM puerta_asignada pa "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "WHERE pas.fecha = ?";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setDate(1, fecha);
			rs = stmt.executeQuery();
			if (rs.next()) { total = rs.getInt("total"); }
		} catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
		}
		return total;
	}

	public List<AsignacionMonstruoDTO> getUltimasAsignadasHoy(java.sql.Date fecha, int limite) {
		List<AsignacionMonstruoDTO> lista = new ArrayList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT pa.id AS idAsignacion, p.numero AS numeroPuerta, "
				+ "pu.nombre AS nombrePuesto, n.nombre AS nombreNino, m.nombre AS nombreMonstruo, "
				+ "r.energia_generada, r.fecha "
				+ "FROM puerta_asignada pa "
				+ "INNER JOIN puerta p ON pa.id_puerta = p.id "
				+ "LEFT JOIN nino n ON n.id_puerta = p.id "
				+ "INNER JOIN puesto_asignado pas ON pa.id_puesto_asignado = pas.id "
				+ "INNER JOIN puesto pu ON pas.id_puesto = pu.id "
				+ "INNER JOIN monster m ON pas.id_monster = m.id "
				+ "LEFT JOIN resultado r ON r.id_puerta_asignada = pa.id "
				+ "WHERE pas.fecha = ? "
				+ "ORDER BY pa.id DESC LIMIT ?";
			stmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			stmt.setDate(1, fecha);
			stmt.setInt(2, limite);
			rs = stmt.executeQuery();
			while (rs.next()) {
				AsignacionMonstruoDTO dto = new AsignacionMonstruoDTO();
				dto.setIdAsignacion(rs.getInt("idAsignacion"));
				dto.setNumeroPuerta(rs.getString("numeroPuerta"));
				dto.setNombrePuesto(rs.getString("nombrePuesto"));
				dto.setNombreNino(rs.getString("nombreNino"));
				dto.setNombreMonstruo(rs.getString("nombreMonstruo"));
				if (rs.getObject("energia_generada") != null) {
					dto.setEnergiaGenerada(rs.getInt("energia_generada"));
					dto.setFecha(rs.getTimestamp("fecha"));
					dto.setEstado("Completado");
				} else {
					dto.setEstado("Pendiente");
				}
				lista.add(dto);
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataPuertaAsignada.class, "Error al cerrar recurso JDBC", e); }
		}
		return lista;
	}

	public LinkedList<PuertaAsignada> GetByPuestoAsignado(int idPuestoAsignado) {
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		LinkedList<PuertaAsignada> puertas = new LinkedList<>();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				SELECT_BASE + "where da.id_puesto_asignado = ? order by d.numero asc");
			pstmt.setInt(1, idPuestoAsignado);
			rs = pstmt.executeQuery();

			if (rs!=null) {
				while(rs.next()) {
					puertas.add(Map(rs));
				}
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
		for (PuertaAsignada da : puertas) {
			enrichNino(da);
		}
		return puertas;
	}

	public PuertaAsignada GetOne(int id) {
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		PuertaAsignada puerta = new PuertaAsignada();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where da.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();

			if (rs!=null) {
				while(rs.next()) {
					puerta = Map(rs);
				}
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
		enrichNino(puerta);
		return puerta;
	}
	
	public boolean Exists(int idPuestoAsignado, int idPuerta, int excludeId) {
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		boolean exists = false;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select count(*) as total from puerta_asignada where id_puesto_asignado = ? and id_puerta = ? and id <> ?");
			pstmt.setInt(1, idPuestoAsignado);
			pstmt.setInt(2, idPuerta);
			pstmt.setInt(3, excludeId);
			rs = pstmt.executeQuery();

			if (rs!=null && rs.next()) {
				exists = rs.getInt("total") > 0;
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
		return exists;
	}
	
	public void Add(PuertaAsignada da) {
		PreparedStatement pstmt=null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"insert into puerta_asignada (id_puesto_asignado, id_puerta) values (?, ?)");
			pstmt.setInt(1, da.getPuestoAsignado().getId());
			pstmt.setInt(2, da.getPuerta().getId());
			pstmt.executeUpdate();
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
	}
	
	public void Update(PuertaAsignada da) {
		PreparedStatement pstmt=null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update puerta_asignada set id_puesto_asignado = ?, id_puerta = ? where id = ?");
			pstmt.setInt(1, da.getPuestoAsignado().getId());
			pstmt.setInt(2, da.getPuerta().getId());
			pstmt.setInt(3, da.getId());
			pstmt.executeUpdate();
			
		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
	}
	
	public void Delete(int id) {
		PreparedStatement pstmtResultados = null;
		PreparedStatement pstmtAsignada = null;
		try {
			String qResultados = "DELETE FROM resultado WHERE id_puerta_asignada = ?";
			pstmtResultados = DbConnector.getInstancia().getConn().prepareStatement(qResultados);
			pstmtResultados.setInt(1, id);
			pstmtResultados.executeUpdate();

			pstmtAsignada = DbConnector.getInstancia().getConn().prepareStatement("DELETE FROM puerta_asignada WHERE id = ?");
			pstmtAsignada.setInt(1, id);
			pstmtAsignada.executeUpdate();

		}catch (SQLException e) {
			AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);

		} finally {
			try {
				if(pstmtResultados != null) {pstmtResultados.close();}
				if(pstmtAsignada != null) {pstmtAsignada.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuertaAsignada.class, "Error de base de datos", e);
			}
		}
	}
}