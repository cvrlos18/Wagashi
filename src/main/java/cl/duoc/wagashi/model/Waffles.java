package cl.duoc.wagashi.model;

public class Waffles extends Producto implements Calculable {

    public static final String TIPO = "Waffles";

    private static final double RECARGO_DULCE = 2500;
    private static final double RECARGO_SALADA = 1500;
    private static final double RECARGO_CREMA = 500;

    private String categoria;
    private boolean crema;

    public Waffles(String codigo, String nombre,
                   double precioBase, Pedido pedido,
                   String categoria, boolean crema) {

        super(codigo, nombre, precioBase, pedido);

        setCategoria(categoria);
        this.crema = crema;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (!"Dulce".equals(categoria)
                && !"Salada".equals(categoria)) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una categoría válida.");
        }

        this.categoria = categoria;
    }

    public boolean isCrema() {
        return crema;
    }

    public void setCrema(boolean crema) {
        this.crema = crema;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {

        double precio = getPrecioBase();

        if ("Dulce".equals(categoria)) {
            precio += RECARGO_DULCE;
        } else {
            precio += RECARGO_SALADA;
        }

        if (crema) {
            precio += RECARGO_CREMA;
        }

        return precio;
    }
}