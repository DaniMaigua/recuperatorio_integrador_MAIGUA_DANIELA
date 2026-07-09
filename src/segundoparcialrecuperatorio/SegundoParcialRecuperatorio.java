
package segundoparcialrecuperatorio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SegundoParcialRecuperatorio extends Application {
    
    @Override
    public void start(Stage stage) throws Exception{
    Parent root = FXMLLoader.load(getClass().getResource("/views/view.fxml"));   
    Scene scene = new Scene(root);
    stage.setTitle("Segundo Parcial Recuperatorio - Maigua Daniela");
    stage.setScene(scene);
    stage.show();
    }
    

    public static void main(String[] args) {
        Application.launch(args); 
    }
    
}
