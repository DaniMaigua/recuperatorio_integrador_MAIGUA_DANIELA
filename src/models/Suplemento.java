
package models;

import java.time.LocalDate;

public class Suplemento extends Producto{
    private ETipoSuplemento TipoSuplemento;

    public Suplemento(String nombre, String dosis, LocalDate fechaVencimiento, ETipoSuplemento TipoSuplemento) {
        super(nombre, dosis, fechaVencimiento);
        this.TipoSuplemento = TipoSuplemento;
    }

    public ETipoSuplemento getTipoSuplemento() {
        return TipoSuplemento;
    }

    public void setTipoSuplemento(ETipoSuplemento TipoSuplemento) {
        this.TipoSuplemento = TipoSuplemento;
    }
    
    

}

