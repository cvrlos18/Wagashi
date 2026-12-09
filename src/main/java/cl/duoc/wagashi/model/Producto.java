package cl.duoc.wagashi.model;

public abstract class Producto {

    private final String codigo;
    private String nombre;
    private double precioBase;
    private Pedido pedido;
    private String estado;

    protected Producto(String codigo, String nombre,
                       double precioBase, Pedido pedido) {

        if (codigo == null || !codigo.matches("PROD[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato PROD001.");
        }

        this.codigo = codigo;
        setNombre(nombre);
        setPrecioBase(precioBase);
        setPedido(pedido);
        this.estado = "Pendiente";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (!Double.isFinite(precioBase) || precioBase <= 0) {
            throw new IllegalArgumentException(
                    "El precio base debe ser mayor a cero.");
        }
        this.precioBase = precioBase;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Debe asociar un pedido al producto.");
        }
        this.pedido = pedido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!"Pendiente".equals(estado)
                && !"En preparación".equals(estado)
                && !"Entregado".equals(estado)) {

            throw new IllegalArgumentException(
                    "El estado del producto no es válido.");
        }
        this.estado = estado;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();
}