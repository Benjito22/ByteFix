package com.example.serviciobytefix.dao;

import com.example.serviciobytefix.model.Ticketdesoporte;
import java.sql.SQLException;
import java.util.List;

public interface TicketDAO {
    List<Ticketdesoporte> obtenerTodos() throws SQLException;
    boolean insertar(Ticketdesoporte ticket) throws SQLException;
    boolean actualizar(Ticketdesoporte ticket) throws SQLException;
    boolean eliminar(int id) throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
}