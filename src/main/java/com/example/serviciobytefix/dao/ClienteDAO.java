package com.example.serviciobytefix.dao;

import com.example.serviciobytefix.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    List<Cliente> obtenerTodos() throws SQLException;
    boolean insertar(Cliente cliente) throws SQLException;
    boolean existeRut(String rut) throws SQLException;
}