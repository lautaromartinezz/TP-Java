package data;

import java.util.LinkedList;

import entities.Monster;
import entities.Puesto;
import entities.PuestoAsignado;
import util.AppLogger;

import java.sql.*;

public class DataPuestoAsignado {

	private static final String SELECT_BASE =
		"select pa.id, pa.fecha, pa.id_monster, pa.id_puesto, "
		+ "m.nombre as monster_nombre, "
		+ "p.nombre as puesto_nombre, p.descripcion as puesto_descripcion "
		+ "from puesto_asignado pa "
		+ "inner join monster m on m.id = pa.id_monster "
		+ "inner join puesto p on p.id = pa.id_puesto ";

	private PuestoAsignado Map(ResultSet rs) throws SQLException {
		PuestoAsignado pa = new PuestoAsignado();
		pa.setId(rs.getInt("id"));
		pa.setFecha(rs.getDate("fecha"));

		Monster monster = new Monster();
		monster.setId(rs.getInt("id_monster"));
		monster.setNombre(rs.getString("monster_nombre"));
		pa.setMonster(monster);

		Puesto puesto = new Puesto();
		puesto.setId(rs.getInt("id_puesto"));
		puesto.setNombre(rs.getString("puesto_nombre"));
		puesto.setDescripcion(rs.getString("puesto_descripcion"));
		pa.setPuesto(puesto);

		return pa;
	}

	public java.util.HashSet<Integer> getPuertasConResultadoDelDia(java.sql.Date fecha) {
	    java.util.HashSet<Integer> ids = new java.util.HashSet<>();
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	        String query = "SELECT DISTINCT pua.id_puerta " +
	                       "FROM resultado r " +
	                       "INNER JOIN puerta_asignada pua ON r.id_puerta_asignada = pua.id " +
	                       "INNER JOIN puesto_asignado pa ON pua.id_puesto_asignado = pa.id " +
	                       "WHERE pa.fecha = ?";
	        pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
	        pstmt.setDate(1, fecha);
	        rs = pstmt.executeQuery();
	        while (rs.next()) {
	            ids.add(rs.getInt("id_puerta"));
	        }
	    } catch (SQLException e) {
	        AppLogger.error(DataPuestoAsignado.class, "Error al consultar puertas con resultado", e);
	    } finally {
	        try { if (rs != null) rs.close(); if (pstmt != null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch (Exception e) {}
	    }
	    return ids;
	}
	public LinkedList<PuestoAsignado> GetAll() {
		Statement stmt=null;
		ResultSet rs=null;
		LinkedList<PuestoAsignado> asignaciones = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(SELECT_BASE + "order by pa.fecha desc, m.nombre asc");

			if (rs!=null) {
				while(rs.next()) {
					asignaciones.add(Map(rs));
				}
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(stmt!=null) {stmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
		return asignaciones;
	}
	
	public PuestoAsignado GetOne(int id) {
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		PuestoAsignado asignacion = new PuestoAsignado();
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(SELECT_BASE + "where pa.id = ?");
			pstmt.setInt(1, id);
			rs = pstmt.executeQuery();

			if (rs!=null) {
				while(rs.next()) {
					asignacion = Map(rs);
				}
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
		return asignacion;
	}
	
	public boolean ExistsMonsterOnDate(int idMonster, java.util.Date fecha, int excludeId) {
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		boolean exists = false;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"select count(*) as total from puesto_asignado where id_monster = ? and fecha = ? and id <> ?");
			pstmt.setInt(1, idMonster);
			pstmt.setDate(2, new Date(fecha.getTime()));
			pstmt.setInt(3, excludeId);
			rs = pstmt.executeQuery();

			if (rs!=null && rs.next()) {
				exists = rs.getInt("total") > 0;
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(rs!=null) {rs.close();}
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
		return exists;
	}
	
	public void Add(PuestoAsignado pa) {
		PreparedStatement pstmt=null;
		ResultSet keyResultSet = null;
		try {
			String query = "INSERT INTO puesto_asignado (id_puesto, id_monster, fecha) VALUES (?, ?, ?)";
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS);
			pstmt.setInt(1, pa.getPuesto().getId());
			pstmt.setInt(2, pa.getMonster().getId());
			pstmt.setDate(3, new Date(pa.getFecha().getTime()));
			pstmt.executeUpdate();
			keyResultSet = pstmt.getGeneratedKeys();
			if (keyResultSet != null && keyResultSet.next()) {
				pa.setId(keyResultSet.getInt(1));
			}
			
		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
	}
	public int contarAsignacionesHoy(java.sql.Date fecha) {
		int total = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				"SELECT COUNT(*) AS total FROM puesto_asignado WHERE fecha = ?");
			stmt.setDate(1, fecha);
			rs = stmt.executeQuery();
			if (rs.next()) { total = rs.getInt("total"); }
		} catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e); }
		}
		return total;
	}

	public int contarMonstruosAsignadosHoy(java.sql.Date fecha) {
		int total = 0;
		PreparedStatement stmt = null;
		ResultSet rs = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				"SELECT COUNT(DISTINCT id_monster) AS total FROM puesto_asignado WHERE fecha = ?");
			stmt.setDate(1, fecha);
			rs = stmt.executeQuery();
			if (rs.next()) { total = rs.getInt("total"); }
		} catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e); }
		}
		return total;
	}

	public LinkedList<PuestoAsignado> getAsignacionesHoy(java.sql.Date fecha, int limite) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<PuestoAsignado> asignaciones = new LinkedList<>();
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
				SELECT_BASE + "where pa.fecha = ? order by p.nombre asc limit ?");
			stmt.setDate(1, fecha);
			stmt.setInt(2, limite);
			rs = stmt.executeQuery();
			while (rs != null && rs.next()) {
				asignaciones.add(Map(rs));
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
		} finally {
			try { if (rs != null) rs.close(); if (stmt != null) stmt.close(); DbConnector.getInstancia().releaseConn(); } catch (SQLException e) { AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e); }
		}
		return asignaciones;
	}

	public java.util.HashMap<Integer, Integer> getMonstruosDelDia(java.sql.Date fecha) {
		java.util.HashMap<Integer, Integer> mapa = new java.util.HashMap<>();
		java.sql.PreparedStatement pstmt = null;
		java.sql.ResultSet rs = null;
		try {
			String query = "SELECT id_puesto, id_monster FROM puesto_asignado WHERE fecha = ?";
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			pstmt.setDate(1, fecha);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				mapa.put(rs.getInt("id_puesto"), rs.getInt("id_monster"));
			}
		} catch (java.sql.SQLException e) { AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e); } 
		finally { try { if(rs!=null) rs.close(); if(pstmt!=null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch(Exception e) { AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e); } }
		return mapa;
	}

	public java.util.HashMap<Integer, java.util.LinkedList<entities.Puerta>> getPuertasDelDia(java.sql.Date fecha) {
		java.util.HashMap<Integer, java.util.LinkedList<entities.Puerta>> mapa = new java.util.HashMap<>();
		java.sql.PreparedStatement pstmt = null;
		java.sql.ResultSet rs = null;
		try {
			String query = "SELECT pa.id_puesto, p.id as id_puerta, p.numero as numero_puerta " +
						   "FROM puerta_asignada pua " +
						   "INNER JOIN puesto_asignado pa ON pua.id_puesto_asignado = pa.id " +
						   "INNER JOIN puerta p ON pua.id_puerta = p.id " +
						   "WHERE pa.fecha = ?";
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			pstmt.setDate(1, fecha);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int idPuesto = rs.getInt("id_puesto");
				entities.Puerta puerta = new entities.Puerta();
				puerta.setId(rs.getInt("id_puerta"));
				puerta.setNumero(rs.getString("numero_puerta"));
				
				if(!mapa.containsKey(idPuesto)) {
					mapa.put(idPuesto, new java.util.LinkedList<>());
				}
				mapa.get(idPuesto).add(puerta);
			}
		} catch (java.sql.SQLException e) { AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e); } 
		finally { try { if(rs!=null) rs.close(); if(pstmt!=null) pstmt.close(); DbConnector.getInstancia().releaseConn(); } catch(Exception e) { AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e); } }
		return mapa;
	}

	public int UpdateMonstruo(PuestoAsignado pa) {
		java.sql.PreparedStatement pstmtSelect = null;
		java.sql.PreparedStatement pstmtCheckRes = null;
		java.sql.PreparedStatement pstmtUpdate = null;
		java.sql.ResultSet rs = null;
		java.sql.ResultSet rsRes = null;
		int idGuardado = 0;
		try {
			java.sql.Date fechaSql = new java.sql.Date(pa.getFecha().getTime());

			String sqlSelect = "SELECT id, id_monster FROM puesto_asignado WHERE id_puesto = ? AND fecha = ?";
			pstmtSelect = DbConnector.getInstancia().getConn().prepareStatement(sqlSelect);
			pstmtSelect.setInt(1, pa.getPuesto().getId());
			pstmtSelect.setDate(2, fechaSql);
			rs = pstmtSelect.executeQuery();

			if (rs != null && rs.next()) {
				idGuardado = rs.getInt("id");
				int monsterAnterior = rs.getInt("id_monster");
				rs.close();
				pstmtSelect.close();

				if (monsterAnterior != pa.getMonster().getId()) {
					String sqlCheck = "SELECT COUNT(*) AS total "
							+ "FROM resultado r "
							+ "INNER JOIN puerta_asignada pua ON r.id_puerta_asignada = pua.id "
							+ "WHERE pua.id_puesto_asignado = ?";
					pstmtCheckRes = DbConnector.getInstancia().getConn().prepareStatement(sqlCheck);
					pstmtCheckRes.setInt(1, idGuardado);
					rsRes = pstmtCheckRes.executeQuery();
					boolean yaTieneResultados = (rsRes != null && rsRes.next() && rsRes.getInt("total") > 0);
					if (rsRes != null) rsRes.close();
					pstmtCheckRes.close();

					if (yaTieneResultados) {
						AppLogger.warn(DataPuestoAsignado.class,
								"No se puede cambiar el monstruo del puesto_asignado id=" + idGuardado + " porque ya tiene resultados.");
					} else {
						String sqlUpdate = "UPDATE puesto_asignado SET id_monster = ? WHERE id = ?";
						pstmtUpdate = DbConnector.getInstancia().getConn().prepareStatement(sqlUpdate);
						pstmtUpdate.setInt(1, pa.getMonster().getId());
						pstmtUpdate.setInt(2, idGuardado);
						pstmtUpdate.executeUpdate();
						AppLogger.info(DataPuestoAsignado.class,
								"Puesto asignado actualizado: id=" + idGuardado + ", nuevoMonster=" + pa.getMonster().getId());
					}
				}
			}
		} catch (java.sql.SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos al actualizar puesto asignado", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (rsRes != null) rsRes.close();
				if (pstmtSelect != null) pstmtSelect.close();
				if (pstmtCheckRes != null) pstmtCheckRes.close();
				if (pstmtUpdate != null) pstmtUpdate.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {
				AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return idGuardado;
	}
	public void Update(PuestoAsignado pa) {
		PreparedStatement pstmt=null;
		try {
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(
				"update puesto_asignado set id_monster = ?, id_puesto = ?, fecha = ? where id = ?");
			pstmt.setInt(1, pa.getMonster().getId());
			pstmt.setInt(2, pa.getPuesto().getId());
			pstmt.setDate(3, new Date(pa.getFecha().getTime()));
			pstmt.setInt(4, pa.getId());
			pstmt.executeUpdate();
			
		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			
		} finally {
			try {
				if(pstmt!=null) {pstmt.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
	}
	public boolean tieneResultados(int idPuestoAsignado) {
		boolean tiene = false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			String query = "SELECT COUNT(*) AS total " +
						   "FROM resultado r " +
						   "INNER JOIN puerta_asignada pua ON r.id_puerta_asignada = pua.id " +
						   "WHERE pua.id_puesto_asignado = ?";
			pstmt = DbConnector.getInstancia().getConn().prepareStatement(query);
			pstmt.setInt(1, idPuestoAsignado);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				tiene = rs.getInt("total") > 0;
			}
		} catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error al verificar resultados del puesto", e);
		} finally {
			try {
				if (rs != null) rs.close();
				if (pstmt != null) pstmt.close();
				DbConnector.getInstancia().releaseConn();
			} catch (Exception e) {
				AppLogger.warn(DataPuestoAsignado.class, "Error al cerrar recurso JDBC", e);
			}
		}
		return tiene;
	}
	public void Delete(int id) {
		PreparedStatement pstmtResultados = null;
		PreparedStatement pstmtPuertas = null;
		PreparedStatement pstmtAsignacion = null;
		try {
			String qResultados = "DELETE FROM resultado WHERE id_puerta_asignada IN (SELECT id FROM puerta_asignada WHERE id_puesto_asignado = ?)";
			pstmtResultados = DbConnector.getInstancia().getConn().prepareStatement(qResultados);
			pstmtResultados.setInt(1, id);
			pstmtResultados.executeUpdate();

			String qPuertas = "DELETE FROM puerta_asignada WHERE id_puesto_asignado = ?";
			pstmtPuertas = DbConnector.getInstancia().getConn().prepareStatement(qPuertas);
			pstmtPuertas.setInt(1, id);
			pstmtPuertas.executeUpdate();

			pstmtAsignacion = DbConnector.getInstancia().getConn().prepareStatement("DELETE FROM puesto_asignado WHERE id = ?");
			pstmtAsignacion.setInt(1, id);
			pstmtAsignacion.executeUpdate();

		}catch (SQLException e) {
			AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);

		} finally {
			try {
				if(pstmtResultados != null) {pstmtResultados.close();}
				if(pstmtPuertas != null) {pstmtPuertas.close();}
				if(pstmtAsignacion != null) {pstmtAsignacion.close();}
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				AppLogger.error(DataPuestoAsignado.class, "Error de base de datos", e);
			}
		}
	}
}
