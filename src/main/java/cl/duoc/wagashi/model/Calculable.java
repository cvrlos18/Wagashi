package cl.duoc.wagashi.model;
/**
 * Contrato común para los productos de la pastelería Wagashi
 * que calculan dinámicamente su precio final según sus características y extras.
 */
public interface Calculable {
    
    /**
     * Calcula el precio final del producto aplicando los recargos
     * correspondientes a su tipo y atributos propios.
     *
     * @return precio final calculado en pesos chilenos.
     */
    double calcularPrecioFinal();

}
