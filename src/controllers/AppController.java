package controllers;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import models.ETipoSuplemento;
import models.Medicamento;
import models.Producto;
import models.ProductoInvalidoException;
import models.Suplemento;
import java.time.LocalDate;

public class AppController implements Initializable {
    
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtDosis;
    @FXML
    private DatePicker dpVencimiento;
    
    @FXML
    private RadioButton rbMedicamento;
    @FXML
    private RadioButton rbSuplemento;
    
    @FXML
    private CheckBox chkReceta;
    
    @FXML
    private ComboBox<ETipoSuplemento> cmbObjetivo;
    
    @FXML
    private Label lblError;
    
    @FXML
    private ListView<Producto> lvProductos;
    
    private ArrayList<Producto> listaStock = new ArrayList<>();
    private final String ARCHIVO_DATOS = "inventario.dat";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cmbObjetivo.getItems().add(ETipoSuplemento.VITAMINAS);
        cmbObjetivo.getItems().add(ETipoSuplemento.DEPORTIVO);
        cmbObjetivo.getItems().add(ETipoSuplemento.PROTEINAS);
        cmbObjetivo.getItems().add(ETipoSuplemento.ACIDOS_GRASOS);
        
        chkReceta.setDisable(true);
        cmbObjetivo.setDisable(true);
        
        cargarDatosDesdeArchivo();
        actualizarLista();
    }    

    private void guardarDatosEnArchivo() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_DATOS))) {
            oos.writeObject(listaStock);
            System.out.println("Datos guardados automáticamente");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error al guardar datos");
        }
    }

    private void cargarDatosDesdeArchivo() {
        File archivo = new File(ARCHIVO_DATOS);
        if (!archivo.exists()) {
            listaStock = new ArrayList<>();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVO_DATOS))) {
            listaStock = (ArrayList<Producto>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al cargar el archivo, creando lista vacia");
            listaStock = new ArrayList<>();
        }
    }
    
   

    @FXML
    private void cambiarTipoProducto() {
        if (!rbMedicamento.isSelected() && !rbSuplemento.isSelected()) {
            lblError.setText("Seleccione un tipo de producto.");
            return;
        }
        
        lblError.setText(""); 
        if (rbMedicamento.isSelected()) {
            chkReceta.setDisable(false);
            cmbObjetivo.setDisable(true);
            cmbObjetivo.setValue(null);
        } else if (rbSuplemento.isSelected()) {
            chkReceta.setDisable(true);
            chkReceta.setSelected(false);
            cmbObjetivo.setDisable(false);
        }
    }

    @FXML
    private void agregarProducto() {
        try {
            lblError.setText(""); 
            
            if (txtNombre.getText().trim().isEmpty()) {
                throw new ProductoInvalidoException("El nombre del producto no puede estar vacio");
            }
           
            if (txtDosis.getText().trim().isEmpty()) {
                throw new ProductoInvalidoException("Ingrese la dosis");
            }
            
            if (rbSuplemento.isSelected() && cmbObjetivo.getValue() == null) {
                throw new ProductoInvalidoException("Seleccione un objetivo.");
            }
            
            if (dpVencimiento.getValue() == null) {
                throw new ProductoInvalidoException("Seleccione una fecha");
            }
            
            if (dpVencimiento.getValue().isBefore(LocalDate.now())) {
                throw new ProductoInvalidoException("La fecha de vencimiento no puede ser anterior a hoy");
            }
            
            Producto nuevoProducto;
            
            if (rbMedicamento.isSelected()) {
                nuevoProducto = new Medicamento(
                    txtNombre.getText(), 
                    txtDosis.getText(), 
                    dpVencimiento.getValue(), 
                    chkReceta.isSelected()
                );
            } else {
                nuevoProducto = new Suplemento(
                    txtNombre.getText(), 
                    txtDosis.getText(), 
                    dpVencimiento.getValue(), 
                    cmbObjetivo.getValue()
                );
            }

            listaStock.add(nuevoProducto);
            
            guardarDatosEnArchivo();
            actualizarLista();
            limpiarCampos();
            lblError.setText("Producto agregado correctamente.");
            
        } catch (ProductoInvalidoException e) {
            lblError.setText(e.getMessage());
        }
    }
    
    @FXML
    private void eliminarProducto() {
        
        Producto productoSeleccionado = lvProductos.getSelectionModel().getSelectedItem();

        if (productoSeleccionado == null) {
            lblError.setText("Seleccione un producto para eliminar");
            return;
        }
        
        listaStock.remove(productoSeleccionado);
        guardarDatosEnArchivo();
        actualizarLista();
        lblError.setText("Producto eliminado correctamente.");
    }   
    
    @FXML
    private void modificarProducto() {
        Producto producto = lvProductos.getSelectionModel().getSelectedItem();
        if (producto == null) {
            lblError.setText("Seleccione un producto");
            return;
        }

        try {
            if (txtNombre.getText().trim().isEmpty()) {
                throw new ProductoInvalidoException("Ingrese un nombre.");
            }

            if (txtDosis.getText().trim().isEmpty()) {
                throw new ProductoInvalidoException("Ingrese la dosis.");
            }

            if (dpVencimiento.getValue() == null) {
                throw new ProductoInvalidoException("Seleccione una fecha.");
            }

            producto.setNombre(txtNombre.getText());
            producto.setDosis(txtDosis.getText());
            producto.setFechaVencimiento(dpVencimiento.getValue());

            if (producto instanceof Medicamento) {
                ((Medicamento) producto).setRequiereReceta(chkReceta.isSelected());
            }

            if (producto instanceof Suplemento) {
                ((Suplemento) producto).setTipoSuplemento(cmbObjetivo.getValue());
            }

            guardarDatosEnArchivo();
            actualizarLista();
            lblError.setText("Producto modificado correctamente.");

        } catch (ProductoInvalidoException e) {
            lblError.setText(e.getMessage());
        }
    }
    
    private void actualizarLista() {
        lvProductos.getItems().clear();
        lvProductos.getItems().addAll(listaStock);
    }
    
    private void limpiarCampos() {
        txtNombre.clear();
        txtDosis.clear();
        dpVencimiento.setValue(null);
        chkReceta.setSelected(false);
        cmbObjetivo.setValue(null);
    }
}
    

