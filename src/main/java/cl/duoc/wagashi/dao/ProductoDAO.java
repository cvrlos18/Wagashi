package cl.duoc.wagashi.dao;

import cl.duoc.wagashi.model.Producto;
import cl.duoc.wagashi.model.Pedido;

import java.util.List;

public interface ProductoDAO {

    List<Producto> obtenerTodos() throws PersistenciaException;

    void insertar(Producto producto) throws PersistenciaException;

    void actualizar(Producto producto) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    List<Pedido> obtenerPedidos() throws PersistenciaException;

    void insertarPedido(Pedido pedido) throws PersistenciaException;

    void guardarConPedido(Producto producto, boolean editar)
            throws PersistenciaException;
}
