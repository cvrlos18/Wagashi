package cl.duoc.wagashi.dao;

import cl.duoc.wagashi.conexion.ConexionBD;
import cl.duoc.wagashi.model.Pastel;
import cl.duoc.wagashi.model.Pedido;
import cl.duoc.wagashi.model.Producto;
import cl.duoc.wagashi.model.Waffles;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    private static final int TIPO_PASTEL = 1;
    private static final int TIPO_WAFFLES = 2;

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {

        String sql = """
                SELECT p.codigo, p.id_tipo, p.nombre,
                       p.precio_base, p.estado,
                       p.codigo_pedido, pe.nombre_cliente,
                       p.sabor, p.chantilli, p.fruta,
                       p.categoria, p.crema
                FROM producto p
                INNER JOIN pedido pe
                    ON p.codigo_pedido = pe.codigo
                ORDER BY p.codigo
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String codigo = rs.getString("codigo");
                int tipo = rs.getInt("id_tipo");
                String nombre = rs.getString("nombre");
                double precioBase = rs.getDouble("precio_base");
                String estado = rs.getString("estado");

                Pedido pedido = new Pedido(
                        rs.getString("codigo_pedido"),
                        rs.getString("nombre_cliente"));

                Producto producto;

                if (tipo == TIPO_PASTEL) {

                    producto = new Pastel(
                            codigo,
                            nombre,
                            precioBase,
                            pedido,
                            rs.getString("sabor"),
                            rs.getBoolean("chantilli"),
                            rs.getBoolean("fruta"));

                } else if (tipo == TIPO_WAFFLES) {

                    producto = new Waffles(
                            codigo,
                            nombre,
                            precioBase,
                            pedido,
                            rs.getString("categoria"),
                            rs.getBoolean("crema"));

                } else {
                    throw new SQLException(
                            "Tipo de producto desconocido.");
                }

                producto.setEstado(estado);
                productos.add(producto);
            }

            return productos;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible obtener la lista de productos.", e);
        }
    }

    @Override
    public void insertar(Producto producto)
            throws PersistenciaException {

        String sql = """
                INSERT INTO producto
                (id_tipo, codigo_pedido, nombre, precio_base,
                 estado, sabor, chantilli, fruta,
                 categoria, crema, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            asignarParametros(ps, producto);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto)
            throws PersistenciaException {

        String sql = """
                UPDATE producto
                SET id_tipo = ?, codigo_pedido = ?,
                    nombre = ?, precio_base = ?,
                    estado = ?, sabor = ?,
                    chantilli = ?, fruta = ?,
                    categoria = ?, crema = ?
                WHERE codigo = ?
                """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            asignarParametros(ps, producto);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(String codigo)
            throws PersistenciaException {

        String sql = "DELETE FROM producto WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible eliminar el producto.", e);
        }
    }

    @Override
    public List<Pedido> obtenerPedidos()
            throws PersistenciaException {

        String sql = """
                SELECT codigo, nombre_cliente
                FROM pedido
                ORDER BY codigo
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Pedido pedido = new Pedido(
                        rs.getString("codigo"),
                        rs.getString("nombre_cliente"));

                pedidos.add(pedido);
            }

            return pedidos;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "No fue posible obtener la lista de pedidos.", e);
        }
    }

    @Override
    public void insertarPedido(Pedido pedido)
            throws PersistenciaException {

        String sql = """
                INSERT INTO pedido (codigo, nombre_cliente)
                VALUES (?, ?)
                """;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getNombreCliente());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el pedido.", e);
        }
    }

    private void asignarParametros(
            PreparedStatement ps, Producto producto)
            throws SQLException {

        if (producto instanceof Pastel pastel) {

            ps.setInt(1, TIPO_PASTEL);
            ps.setString(6, pastel.getSabor());
            ps.setBoolean(7, pastel.isChantilli());
            ps.setBoolean(8, pastel.isFruta());

            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BOOLEAN);

        } else if (producto instanceof Waffles waffles) {

            ps.setInt(1, TIPO_WAFFLES);

            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.BOOLEAN);
            ps.setNull(8, Types.BOOLEAN);

            ps.setString(9, waffles.getCategoria());
            ps.setBoolean(10, waffles.isCrema());

        } else {
            throw new SQLException(
                    "Tipo de producto desconocido.");
        }

        ps.setString(2, producto.getPedido().getCodigo());
        ps.setString(3, producto.getNombre());
        ps.setDouble(4, producto.getPrecioBase());
        ps.setString(5, producto.getEstado());
        ps.setString(11, producto.getCodigo());
    }

    @Override
    public void guardarConPedido(Producto producto, boolean editar)
            throws PersistenciaException {

        String sqlPedido = """
            INSERT INTO pedido (codigo, nombre_cliente)
            VALUES (?, ?)
            """;

        String sqlProducto = editar
                ? """
              UPDATE producto SET id_tipo=?, codigo_pedido=?,
              nombre=?, precio_base=?, estado=?, sabor=?,
              chantilli=?, fruta=?, categoria=?, crema=?
              WHERE codigo=?
              """
                : """
              INSERT INTO producto (id_tipo, codigo_pedido,
              nombre, precio_base, estado, sabor, chantilli,
              fruta, categoria, crema, codigo)
              VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
              """;

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psPedido = con.prepareStatement(sqlPedido);
                 PreparedStatement psProducto = con.prepareStatement(sqlProducto)) {

                psPedido.setString(1, producto.getPedido().getCodigo());
                psPedido.setString(2, producto.getPedido().getNombreCliente());
                psPedido.executeUpdate();

                asignarParametros(psProducto, producto);

                if (psProducto.executeUpdate() != 1) {
                    throw new SQLException("No se pudo guardar el producto.");
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible guardar el pedido y el producto.", e);
        }
    }
}
