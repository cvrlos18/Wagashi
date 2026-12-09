package cl.duoc.wagashi.model;

public class Pastel extends Producto implements Calculable {

    public static final String TIPO = "Pastel";

    private static final double RECARGO_CHANTILLI = 1000;
    private static final double RECARGO_FRUTA = 2000;

    private String sabor;
    private boolean chantilli;
    private boolean fruta;

    public Pastel(String codigo, String nombre,
                  double precioBase, Pedido pedido,
                  String sabor, boolean chantilli,
                  boolean fruta) {

        super(codigo, nombre, precioBase, pedido);

        setSabor(sabor);
        this.chantilli = chantilli;
        this.fruta = fruta;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        if (!"Tres leches".equals(sabor)
                && !"Chocolate".equals(sabor)
                && !"Naranja".equals(sabor)
                && !"Milhojas".equals(sabor)
                && !"Vainilla".equals(sabor)
                && !"Frutilla".equals(sabor)) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un sabor válido.");
        }

        this.sabor = sabor;
    }

    public boolean isChantilli() {
        return chantilli;
    }

    public void setChantilli(boolean chantilli) {
        this.chantilli = chantilli;
    }

    public boolean isFruta() {
        return fruta;
    }

    public void setFruta(boolean fruta) {
        this.fruta = fruta;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {

        double precio = getPrecioBase();

        if (chantilli) {
            precio += RECARGO_CHANTILLI;
        }

        if (fruta) {
            precio += RECARGO_FRUTA;
        }

        return precio;
    }
}