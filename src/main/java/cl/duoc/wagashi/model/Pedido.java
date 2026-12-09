package cl.duoc.wagashi.model;

public class Pedido {

    private String codigo;
    private String nombreCliente;

    public Pedido(String codigo, String nombreCliente) {
        setCodigo(codigo);
        setNombreCliente(nombreCliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El código del pedido es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio.");
        }
        this.nombreCliente = nombreCliente.trim();
    }
}