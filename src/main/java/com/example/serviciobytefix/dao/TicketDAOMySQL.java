package com.example.serviciobytefix.dao;

import com.example.serviciobytefix.database.DatabaseConnection;
import com.example.serviciobytefix.model.Cliente;
import com.example.serviciobytefix.model.Computador;
import com.example.serviciobytefix.model.EstadoPantalla;
import com.example.serviciobytefix.model.EstadoTicket;
import com.example.serviciobytefix.model.Notebook;
import com.example.serviciobytefix.model.Smartphone;
import com.example.serviciobytefix.model.Tablet;
import com.example.serviciobytefix.model.Ticketdesoporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TicketDAOMySQL implements TicketDAO {

    @Override
    public List<Ticketdesoporte> obtenerTodos() throws SQLException {
        List<Ticketdesoporte> tickets = new ArrayList<>();
        String sql = "SELECT t.id, t.codigo, t.tipo, t.marca, t.modelo, t.falla_reportada, t.estado, " +
                "t.memoria_ram, t.respaldo_datos, t.almacenamiento_gb, t.estado_pantalla, " +
                "c.id AS cliente_id, c.rut, c.nombre_completo, c.correo " +
                "FROM ticket t " +
                "JOIN cliente c ON c.id = t.cliente_id " +
                "ORDER BY t.id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("cliente_id"),
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("correo")
                );

                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                String falla = rs.getString("falla_reportada");
                EstadoTicket estado = EstadoTicket.valueOf(rs.getString("estado"));

                Ticketdesoporte ticket = switch (tipo) {
                    case Notebook.TIPO -> new Notebook(
                            id, codigo, marca, modelo, falla, estado, cliente,
                            rs.getInt("memoria_ram"),
                            rs.getBoolean("respaldo_datos")
                    );
                    case Computador.TIPO -> new Computador(
                            id, codigo, marca, modelo, falla, estado, cliente,
                            rs.getInt("memoria_ram"),
                            rs.getBoolean("respaldo_datos")
                    );
                    case Smartphone.TIPO -> new Smartphone(
                            id, codigo, marca, modelo, falla, estado, cliente,
                            rs.getInt("almacenamiento_gb"),
                            EstadoPantalla.valueOf(rs.getString("estado_pantalla"))
                    );
                    case Tablet.TIPO -> new Tablet(
                            id, codigo, marca, modelo, falla, estado, cliente,
                            rs.getInt("almacenamiento_gb"),
                            EstadoPantalla.valueOf(rs.getString("estado_pantalla"))
                    );
                    default -> null;
                };

                if (ticket != null) {
                    tickets.add(ticket);
                }
            }
        }
        return tickets;
    }

    @Override
    public boolean insertar(Ticketdesoporte ticket) throws SQLException {
        String sql = "INSERT INTO ticket " +
                "(codigo, tipo, marca, modelo, falla_reportada, estado, cliente_id, " +
                "memoria_ram, respaldo_datos, almacenamiento_gb, estado_pantalla) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, ticket.getCodigo());
            ps.setString(2, ticket.getTipo());
            ps.setString(3, ticket.getMarca());
            ps.setString(4, ticket.getModelo());
            ps.setString(5, ticket.getFallaReportada());
            ps.setString(6, ticket.getEstado().name());
            ps.setInt(7, ticket.getCliente().getId());

            asignarAtributosPropios(ps, 8, ticket);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Ticketdesoporte ticket) throws SQLException {
        String sql = "UPDATE ticket SET " +
                "marca = ?, modelo = ?, falla_reportada = ?, estado = ?, cliente_id = ?, " +
                "memoria_ram = ?, respaldo_datos = ?, almacenamiento_gb = ?, estado_pantalla = ? " +
                "WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, ticket.getMarca());
            ps.setString(2, ticket.getModelo());
            ps.setString(3, ticket.getFallaReportada());
            ps.setString(4, ticket.getEstado().name());
            ps.setInt(5, ticket.getCliente().getId());

            asignarAtributosPropios(ps, 6, ticket);
            ps.setInt(10, ticket.getId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM ticket WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM ticket WHERE codigo = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void asignarAtributosPropios(PreparedStatement ps, int inicio, Ticketdesoporte ticket)
            throws SQLException {
        ps.setNull(inicio, Types.INTEGER);
        ps.setNull(inicio + 1, Types.BOOLEAN);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.VARCHAR);

        if (ticket instanceof Notebook n) {
            ps.setInt(inicio, n.getMemoria());
            ps.setBoolean(inicio + 1, n.isRespaldoDatos());
        } else if (ticket instanceof Computador c) {
            ps.setInt(inicio, c.getMemoria());
            ps.setBoolean(inicio + 1, c.isRespaldoDatos());
        } else if (ticket instanceof Smartphone s) {
            ps.setInt(inicio + 2, s.getAlmacenamiento());
            ps.setString(inicio + 3, s.getEstadoPantalla().name());
        } else if (ticket instanceof Tablet t) {
            ps.setInt(inicio + 2, t.getAlmacenamiento());
            ps.setString(inicio + 3, t.getEstadoPantalla().name());
        }
    }
}