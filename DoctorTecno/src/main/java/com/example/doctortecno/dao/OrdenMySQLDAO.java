package com.example.doctortecno.dao;

import com.example.doctortecno.model.Celular;
import com.example.doctortecno.model.Cliente;
import com.example.doctortecno.model.Equipo;
import com.example.doctortecno.model.Notebook;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Clase encargada de conectar la ventana con MySQL
public class OrdenMySQLDAO implements OrdenDAO {

    // Obtiene todas las órdenes desde MySQL y arma cada Notebook o Celular en la tabla
    @Override
    public List<Equipo> obtenerTodos() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_reparacion";

        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // Recorre fila por fila los resultados que devolvió la tabla 'orden_reparacion'
            while (rs.next()) {
                int id = rs.getInt("id");
                int tipoId = rs.getInt("tipo_id");
                int clienteId = rs.getInt("cliente_id");
                String codigo = rs.getString("codigo");
                String numeroSerie = rs.getString("numero_serie");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                String falla = rs.getString("falla");
                double costoRepuestos = rs.getDouble("costo_repuestos");
                String estado = rs.getString("estado");

                // Busca los datos del cliente en la tabla 'cliente'
                String sqlCliente = "SELECT * FROM cliente WHERE id = ?";
                PreparedStatement stmtCliente = conn.prepareStatement(sqlCliente);
                stmtCliente.setInt(1, clienteId);
                ResultSet rsCliente = stmtCliente.executeQuery();

                Cliente cli = new Cliente();
                if (rsCliente.next()) {
                    cli.setId(rsCliente.getInt("id"));
                    cli.setRut(rsCliente.getString("rut"));
                    cli.setNombre(rsCliente.getString("nombre"));
                    cli.setTelefono(rsCliente.getString("telefono"));
                }
                rsCliente.close();
                stmtCliente.close();

                // Si tipo_id es 1 busca sus datos en notebook; si es 2, en celular
                if (tipoId == 1) {
                    String sqlNotebook = "SELECT * FROM notebook WHERE orden_id = ?";
                    PreparedStatement stmtNotebook = conn.prepareStatement(sqlNotebook);
                    stmtNotebook.setInt(1, id);
                    ResultSet rsNotebook = stmtNotebook.executeQuery();

                    if (rsNotebook.next()) {
                        Notebook n = new Notebook();
                        n.setId(id);
                        n.setCliente(cli);
                        n.setCodigo(codigo);
                        n.setNumeroSerie(numeroSerie);
                        n.setMarca(marca);
                        n.setModelo(modelo);
                        n.setFalla(falla);
                        n.setCostoRepuestos(costoRepuestos);
                        n.setEstado(estado);
                        n.setIncluyeCargador(rsNotebook.getBoolean("incluye_cargador"));
                        n.setRamGb(rsNotebook.getInt("ram_gb"));
                        lista.add(n);
                    }
                    rsNotebook.close();
                    stmtNotebook.close();

                } else if (tipoId == 2) {
                    String sqlCelular = "SELECT * FROM celular WHERE orden_id = ?";
                    PreparedStatement stmtCelular = conn.prepareStatement(sqlCelular);
                    stmtCelular.setInt(1, id);
                    ResultSet rsCelular = stmtCelular.executeQuery();

                    if (rsCelular.next()) {
                        Celular c = new Celular();
                        c.setId(id);
                        c.setCliente(cli);
                        c.setCodigo(codigo);
                        c.setNumeroSerie(numeroSerie);
                        c.setMarca(marca);
                        c.setModelo(modelo);
                        c.setFalla(falla);
                        c.setCostoRepuestos(costoRepuestos);
                        c.setEstado(estado);
                        c.setImei(rsCelular.getString("imei"));
                        c.setSoloSoftware(rsCelular.getBoolean("solo_software"));
                        lista.add(c);
                    }
                    rsCelular.close();
                    stmtCelular.close();
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.");
        }

        return lista;
    }

    // Filtra las órdenes por código o por RUT del cliente
    @Override
    public List<Equipo> buscarPorCodigoORut(String filtro) {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_reparacion WHERE codigo LIKE ? OR cliente_id IN (SELECT id FROM cliente WHERE rut LIKE ?)";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + filtro + "%");
            stmt.setString(2, "%" + filtro + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int tipoId = rs.getInt("tipo_id");
                int clienteId = rs.getInt("cliente_id");
                String codigo = rs.getString("codigo");
                String numeroSerie = rs.getString("numero_serie");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                String falla = rs.getString("falla");
                double costoRepuestos = rs.getDouble("costo_repuestos");
                String estado = rs.getString("estado");

                String sqlCliente = "SELECT * FROM cliente WHERE id = ?";
                PreparedStatement stmtCliente = conn.prepareStatement(sqlCliente);
                stmtCliente.setInt(1, clienteId);
                ResultSet rsCliente = stmtCliente.executeQuery();

                Cliente cli = new Cliente();
                if (rsCliente.next()) {
                    cli.setId(rsCliente.getInt("id"));
                    cli.setRut(rsCliente.getString("rut"));
                    cli.setNombre(rsCliente.getString("nombre"));
                    cli.setTelefono(rsCliente.getString("telefono"));
                }
                rsCliente.close();
                stmtCliente.close();

                if (tipoId == 1) {
                    String sqlNotebook = "SELECT * FROM notebook WHERE orden_id = ?";
                    PreparedStatement stmtNotebook = conn.prepareStatement(sqlNotebook);
                    stmtNotebook.setInt(1, id);
                    ResultSet rsNotebook = stmtNotebook.executeQuery();

                    if (rsNotebook.next()) {
                        Notebook n = new Notebook();
                        n.setId(id);
                        n.setCliente(cli);
                        n.setCodigo(codigo);
                        n.setNumeroSerie(numeroSerie);
                        n.setMarca(marca);
                        n.setModelo(modelo);
                        n.setFalla(falla);
                        n.setCostoRepuestos(costoRepuestos);
                        n.setEstado(estado);
                        n.setIncluyeCargador(rsNotebook.getBoolean("incluye_cargador"));
                        n.setRamGb(rsNotebook.getInt("ram_gb"));
                        lista.add(n);
                    }
                    rsNotebook.close();
                    stmtNotebook.close();

                } else if (tipoId == 2) {
                    String sqlCelular = "SELECT * FROM celular WHERE orden_id = ?";
                    PreparedStatement stmtCelular = conn.prepareStatement(sqlCelular);
                    stmtCelular.setInt(1, id);
                    ResultSet rsCelular = stmtCelular.executeQuery();

                    if (rsCelular.next()) {
                        Celular c = new Celular();
                        c.setId(id);
                        c.setCliente(cli);
                        c.setCodigo(codigo);
                        c.setNumeroSerie(numeroSerie);
                        c.setMarca(marca);
                        c.setModelo(modelo);
                        c.setFalla(falla);
                        c.setCostoRepuestos(costoRepuestos);
                        c.setEstado(estado);
                        c.setImei(rsCelular.getString("imei"));
                        c.setSoloSoftware(rsCelular.getBoolean("solo_software"));
                        lista.add(c);
                    }
                    rsCelular.close();
                    stmtCelular.close();
                }
            }
            rs.close();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar órdenes: " + e.getMessage());
        }

        return lista;
    }

    // Verifica si ya existe una orden con el mismo código
    @Override
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT * FROM orden_reparacion WHERE codigo = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo);
            ResultSet rs = stmt.executeQuery();
            boolean existe = rs.next();
            rs.close();
            return existe;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar código: " + e.getMessage());
        }
    }

    // Inserta primero en 'cliente', luego en 'orden_reparacion' y finalmente en 'notebook' o 'celular'
    @Override
    public void insertar(Equipo orden) {
        String sql = "INSERT INTO orden_reparacion (tipo_id, cliente_id, codigo, numero_serie, marca, modelo, falla, costo_repuestos, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int tipoId = 2;
        if (orden.getTipo().equals("Notebook")) {
            tipoId = 1;
        }

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Asegura que existan los tipos base en la tabla catálogo
            Statement stmtTipo = conn.createStatement();
            stmtTipo.executeUpdate("INSERT IGNORE INTO tipo_equipo (id, nombre) VALUES (1, 'Notebook'), (2, 'Celular')");
            stmtTipo.close();

            // Busca o guarda el cliente para obtener su ID
            Cliente cli = orden.getCliente();
            int clienteId = 0;

            String sqlBuscarCli = "SELECT * FROM cliente WHERE rut = ?";
            PreparedStatement stmtBuscarCli = conn.prepareStatement(sqlBuscarCli);
            stmtBuscarCli.setString(1, cli.getRut());
            ResultSet rsCli = stmtBuscarCli.executeQuery();

            if (rsCli.next()) {
                clienteId = rsCli.getInt("id");
                cli.setId(clienteId);

                String sqlActCli = "UPDATE cliente SET nombre = ?, telefono = ? WHERE id = ?";
                PreparedStatement stmtActCli = conn.prepareStatement(sqlActCli);
                stmtActCli.setString(1, cli.getNombre());
                stmtActCli.setString(2, cli.getTelefono());
                stmtActCli.setInt(3, clienteId);
                stmtActCli.executeUpdate();
                stmtActCli.close();
            } else {
                String sqlInsCli = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
                PreparedStatement stmtInsCli = conn.prepareStatement(sqlInsCli);
                stmtInsCli.setString(1, cli.getRut());
                stmtInsCli.setString(2, cli.getNombre());
                stmtInsCli.setString(3, cli.getTelefono());
                stmtInsCli.executeUpdate();
                stmtInsCli.close();

                Statement stmtCliId = conn.createStatement();
                ResultSet rsCliId = stmtCliId.executeQuery("SELECT MAX(id) FROM cliente");
                if (rsCliId.next()) {
                    clienteId = rsCliId.getInt(1);
                    cli.setId(clienteId);
                }
                rsCliId.close();
                stmtCliId.close();
            }
            rsCli.close();
            stmtBuscarCli.close();

            // Inserta los datos comunes en 'orden_reparacion'
            stmt.setInt(1, tipoId);
            stmt.setInt(2, clienteId);
            stmt.setString(3, orden.getCodigo());
            stmt.setString(4, orden.getNumeroSerie());
            stmt.setString(5, orden.getMarca());
            stmt.setString(6, orden.getModelo());
            stmt.setString(7, orden.getFalla());
            stmt.setDouble(8, orden.getCostoRepuestos());
            stmt.setString(9, orden.getEstado());
            stmt.executeUpdate();

            // Obtiene el ID recién creado en la tabla orden_reparacion
            Statement stmtId = conn.createStatement();
            ResultSet rsId = stmtId.executeQuery("SELECT MAX(id) FROM orden_reparacion");
            int idGenerado = 0;
            if (rsId.next()) {
                idGenerado = rsId.getInt(1);
                orden.setId(idGenerado);
            }
            rsId.close();
            stmtId.close();

            if (orden.getTipo().equals("Notebook")) {
                Notebook n = (Notebook) orden;
                String sqlNotebook = "INSERT INTO notebook (orden_id, incluye_cargador, ram_gb) VALUES (?, ?, ?)";
                PreparedStatement stmtNotebook = conn.prepareStatement(sqlNotebook);
                stmtNotebook.setInt(1, idGenerado);
                stmtNotebook.setBoolean(2, n.isIncluyeCargador());
                stmtNotebook.setInt(3, n.getRamGb());
                stmtNotebook.executeUpdate();
                stmtNotebook.close();
            } else {
                Celular c = (Celular) orden;
                String sqlCelular = "INSERT INTO celular (orden_id, imei, solo_software) VALUES (?, ?, ?)";
                PreparedStatement stmtCelular = conn.prepareStatement(sqlCelular);
                stmtCelular.setInt(1, idGenerado);
                stmtCelular.setString(2, c.getImei());
                stmtCelular.setBoolean(3, c.isSoloSoftware());
                stmtCelular.executeUpdate();
                stmtCelular.close();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar orden: " + e.getMessage());
        }
    }

    // Actualiza los datos comunes y los específicos según el tipo de equipo
    @Override
    public void actualizar(Equipo orden) {
        String sql = "UPDATE orden_reparacion SET numero_serie = ?, marca = ?, modelo = ?, falla = ?, costo_repuestos = ?, estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            Cliente cli = orden.getCliente();
            String sqlCliente = "UPDATE cliente SET nombre = ?, telefono = ? WHERE rut = ?";
            PreparedStatement stmtCliente = conn.prepareStatement(sqlCliente);
            stmtCliente.setString(1, cli.getNombre());
            stmtCliente.setString(2, cli.getTelefono());
            stmtCliente.setString(3, cli.getRut());
            stmtCliente.executeUpdate();
            stmtCliente.close();

            stmt.setString(1, orden.getNumeroSerie());
            stmt.setString(2, orden.getMarca());
            stmt.setString(3, orden.getModelo());
            stmt.setString(4, orden.getFalla());
            stmt.setDouble(5, orden.getCostoRepuestos());
            stmt.setString(6, orden.getEstado());
            stmt.setInt(7, orden.getId());
            stmt.executeUpdate();

            if (orden.getTipo().equals("Notebook")) {
                Notebook n = (Notebook) orden;
                String sqlNotebook = "UPDATE notebook SET incluye_cargador = ?, ram_gb = ? WHERE orden_id = ?";
                PreparedStatement stmtNotebook = conn.prepareStatement(sqlNotebook);
                stmtNotebook.setBoolean(1, n.isIncluyeCargador());
                stmtNotebook.setInt(2, n.getRamGb());
                stmtNotebook.setInt(3, n.getId());
                stmtNotebook.executeUpdate();
                stmtNotebook.close();
            } else {
                Celular c = (Celular) orden;
                String sqlCelular = "UPDATE celular SET imei = ?, solo_software = ? WHERE orden_id = ?";
                PreparedStatement stmtCelular = conn.prepareStatement(sqlCelular);
                stmtCelular.setString(1, c.getImei());
                stmtCelular.setBoolean(2, c.isSoloSoftware());
                stmtCelular.setInt(3, c.getId());
                stmtCelular.executeUpdate();
                stmtCelular.close();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar orden: " + e.getMessage());
        }
    }

    // Elimina primero el registro en notebook/celular y luego en orden_reparacion
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM orden_reparacion WHERE id = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            PreparedStatement stmtNotebook = conn.prepareStatement("DELETE FROM notebook WHERE orden_id = ?");
            stmtNotebook.setInt(1, id);
            stmtNotebook.executeUpdate();
            stmtNotebook.close();

            PreparedStatement stmtCelular = conn.prepareStatement("DELETE FROM celular WHERE orden_id = ?");
            stmtCelular.setInt(1, id);
            stmtCelular.executeUpdate();
            stmtCelular.close();

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar orden: " + e.getMessage());
        }
    }
}