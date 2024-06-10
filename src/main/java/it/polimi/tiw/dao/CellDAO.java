package it.polimi.tiw.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CellDAO {
	
	private Connection connection;
	
	public CellDAO(Connection connection) {
		this.connection = connection;
	}
	
	//questi metodi sono per la tabella Cell
	public int addImageIntoAlbum(int idImage, int idAlbum) throws SQLException {

		connection.setAutoCommit(false);
		
		String query1 = "INSERT into Cell (idAlbum, idImage, position) VALUES(?, ?, 1)";
		String query2 = "UPDATE Cell SET position = position + 1 WHERE idAlbum = ? AND position >= 1";
        int code1 = 0;
        int code2 = 0;
        PreparedStatement pstatement1 = null;
        PreparedStatement pstatement2 = null;
        try {
        	pstatement2 = connection.prepareStatement(query2);
        	pstatement2.setInt(1, idAlbum);
            code2 = pstatement2.executeUpdate();  
        	
            pstatement1 = connection.prepareStatement(query1);
            pstatement1.setInt(1, idAlbum);
            pstatement1.setInt(2, idImage);
            code1 = pstatement1.executeUpdate();          
            
            connection.commit();
        } catch (SQLException e) {
        	connection.rollback();
            throw new SQLException(e);
        } finally {
        	connection.setAutoCommit(true);
			if (pstatement1 != null) {
				try {
					pstatement1.close();
				} catch (Exception e) {
					throw e;
				}
			}
			if (pstatement2 != null) {
				try {
					pstatement2.close();
				} catch (Exception e) {
					throw e;
				}
			}
        }
        return code1 + code2;
	}
		
	//UPDATE Cell SET position = position - 1 WHERE position > ?
	//e ? ci passo come parametro l'indice della posizione eliminata 
	public int alignPositions(int deletedPosition, int albumId) throws SQLException {
		String query = "UPDATE Cell SET position = position - 1 where position > ? AND idAlbum = ?";
        int code = 0;
        PreparedStatement pstatement = null;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, deletedPosition);
            pstatement.setInt(2, albumId);
            code = pstatement.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e1) {
                System.out.println("alignPosition error");
            }
        }
        return code;
	}
		
	public int getPosition(int idImage, int idAlbum) throws SQLException {
		String query = "SELECT position FROM Cell WHERE IdImage = ? AND idAlbum = ?";
		ResultSet result = null;
        PreparedStatement pstatement = null;
        int position = 0;
        try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idImage);
            pstatement.setInt(2, idAlbum);
            result = pstatement.executeQuery();
            if (result.next()) {
                position = result.getInt(1);
            } 
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
        return position;
	}
	
	public int getIdImageByPosition(int position, int idAlbum) throws SQLException {
		String query = "SELECT idImage FROM Cell WHERE idAlbum = ? AND position = ?";
		ResultSet result = null;
		PreparedStatement pstatement = null;
		int sol = 0;
		try {
            pstatement = connection.prepareStatement(query);
            pstatement.setInt(1, idAlbum);
            pstatement.setInt(2, position);
            result = pstatement.executeQuery();
            if (result.next()) {
                sol = result.getInt("idImage");
            } 
        } catch (SQLException e) {
            throw new SQLException(e);
        } finally {
            try {
                if (result != null) {
                    result.close();
                }
            } catch (Exception e1) {
                throw new SQLException(e1);
            }
            try {
                if (pstatement != null) {
                    pstatement.close();
                }
            } catch (Exception e2) {
                throw new SQLException(e2);
            }
        }
        return sol;
		
	}
	
	public List<Integer> getIdImagesByAlbum(int idAlbum) throws SQLException {
		String query = "SELECT idImage FROM Cell WHERE idAlbum = ?";
		ResultSet result = null;
		PreparedStatement pstatement = null;
		List<Integer> sol = new ArrayList<>();
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idAlbum);
			result = pstatement.executeQuery();
			while(result.next()) {
				sol.add(result.getInt("idImage"));
			}
		}catch (SQLException e){
			throw e;
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw e1;
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw e2;
			}
		}	
		return sol;
	}
	
	public List<Integer> getIdAlbumsByImage(int idImage) throws SQLException {
		String query = "SELECT idAlbum FROM Cell WHERE idImage = ?";
		ResultSet result = null;
		PreparedStatement pstatement = null;
		List<Integer> sol = new ArrayList<>();
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idImage);
			result = pstatement.executeQuery();
			while(result.next()) {
				sol.add(result.getInt("idAlbum"));
			}
		}catch (SQLException e){
			throw e;
		}finally {
			try {
				if(result != null) {
					result.close();
				}
			}catch (Exception e1) {
				throw e1;
			}
			try {
				if(pstatement != null) {
					pstatement.close();
				}
			}catch (Exception e2) {
				throw e2;
			}
		}	
		return sol;
	}

	public void updateImagesOrder(int[] imagesOrder, int idAlbum) throws Exception{
		/*try {
			connection.setAutoCommit(false);
			for (int i = 0; i < imagesOrder.length; i++) {
				updateImageOrder(imagesOrder[i], i+1, idAlbum);
			}
			connection.commit();
			connection.setAutoCommit(true);
		} catch (SQLException sqle){
			sqle.printStackTrace();
		}*/
		//boolean originalAutoCommit = connection.getAutoCommit();
		try {

			// Aggiornare l'ordine delle immagini
			for (int i = 0; i < imagesOrder.length; i++) {
				updateImageOrder(imagesOrder[i], i + 1, idAlbum);
			}

			// Commettere la transazione
			connection.setAutoCommit(false);
			connection.commit();
		} catch (SQLException sqle) {
			// Fare il rollback della transazione in caso di errore
			try {
				connection.setAutoCommit(false);
				connection.rollback();
			} catch (SQLException rollbackException) {
				rollbackException.printStackTrace();
				throw rollbackException; // Rilanciare l'eccezione di rollback
			}
			sqle.printStackTrace();
			throw sqle; // Rilanciare l'eccezione originale
		} finally {
			// Ripristinare la modalità di auto-commit originale
			try {
				connection.setAutoCommit(true);
			} catch (SQLException setAutoCommitException) {
				setAutoCommitException.printStackTrace();
				throw setAutoCommitException; // Rilanciare l'eccezione se non si riesce a ripristinare l'auto-commit
			}
		}
	}

	private void updateImageOrder(int idImage, int position, int idAlbum) throws SQLException{
		String query = "UPDATE Cell SET position = ? WHERE idImage = ? AND idAlbum = ?";
		PreparedStatement pstatement = null;
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, position);
			pstatement.setInt(2, idImage);
			pstatement.setInt(3,idAlbum);
			pstatement.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			throw new SQLException(e);
		} finally {
			try {
				if (pstatement != null) {
					pstatement.close();
				}
			} catch (Exception e1) {
				System.out.println("update order error");
			}
		}
	}

	public int getLastPosition(int idAlbum) throws SQLException {
		String query = "SELECT MAX(position) AS max_position FROM Cell WHERE idAlbum = ?";
		PreparedStatement pstatement = null;
		ResultSet resultSet = null;
		try {
			pstatement = connection.prepareStatement(query);
			pstatement.setInt(1, idAlbum);
			resultSet = pstatement.executeQuery();
			if (resultSet.next()) {
				return resultSet.getInt("max_position");
			} else {
				throw new SQLException("No records found for idAlbum: " + idAlbum);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new SQLException(e);
		} finally {
			if (resultSet != null) {
				try {
					resultSet.close();
				} catch (Exception e1) {
					System.out.println("ResultSet closing error");
				}
			}
			if (pstatement != null) {
				try {
					pstatement.close();
				} catch (Exception e1) {
					System.out.println("PreparedStatement closing error");
				}
			}
		}
	}

	public void addImageInAlbum(int idAlbum, int idImage, int position) throws SQLException{
		connection.setAutoCommit(false);

		String query1 = "INSERT into Cell (idAlbum, idImage, position) VALUES(?, ?, ?)";

		PreparedStatement pstatement1 = null;
		try {
			pstatement1 = connection.prepareStatement(query1);
			pstatement1.setInt(1, idAlbum);
			pstatement1.setInt(2, idImage);
			pstatement1.setInt(3, position);
			pstatement1.executeUpdate();

			connection.commit();
		} catch (SQLException e) {
			connection.rollback();
			throw new SQLException(e);
		} finally {
			connection.setAutoCommit(true);
			if (pstatement1 != null) {
				try {
					pstatement1.close();
				} catch (Exception e) {
					throw e;
				}
			}
		}
	}
}
