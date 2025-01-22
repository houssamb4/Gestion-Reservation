package service;

import dao.IDAO;
import entities.Reservation;
import entities.Client;
import entities.Chambre;
import connexion.Connexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationService implements IDAO<Reservation> {

    @Override
    public boolean create(Reservation o) {
        String query = "INSERT INTO reservation (client_id, chambre_id, date_debut, date_fin) VALUES (?, ?, ?, ?)";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, o.getClient().getId()); 
            stmt.setInt(2, o.getChambre().getId()); 
            stmt.setDate(3, o.getDateDebut());
            stmt.setDate(4, o.getDateFin());
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Reservation o) {
        String query = "UPDATE reservation SET client_id = ?, chambre_id = ?, date_debut = ?, date_fin = ? WHERE id = ?";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, o.getClient().getId());
            stmt.setInt(2, o.getChambre().getId());
            stmt.setDate(3, o.getDateDebut());
            stmt.setDate(4, o.getDateFin());
            stmt.setInt(5, o.getId());
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Reservation o) {
        String query = "DELETE FROM reservation WHERE id = ?";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, o.getId());
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Reservation findById(int id) {
        String query = "SELECT * FROM reservation WHERE id = ?";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Client client = new ClientService().findById(rs.getInt("client_id"));
                Chambre chambre = new ChambreService().findById(rs.getInt("chambre_id"));
                return new Reservation(
                        client, 
                        chambre, 
                        rs.getDate("date_debut"),
                        rs.getDate("date_fin")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        String query = "SELECT * FROM reservation";
        try (Connection conn = Connexion.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Client client = new ClientService().findById(rs.getInt("client_id"));
                Chambre chambre = new ChambreService().findById(rs.getInt("chambre_id"));
                reservations.add(new Reservation(
                        client,
                        chambre,
                        rs.getDate("date_debut"),
                        rs.getDate("date_fin")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }
}
