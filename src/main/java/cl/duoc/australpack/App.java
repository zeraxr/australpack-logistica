package cl.duoc.australpack;

import cl.duoc.australpack.controller.MainController;
import cl.duoc.australpack.dao.EnvioDAO;
import cl.duoc.australpack.dao.EnvioDAOJdbc;
import cl.duoc.australpack.dao.RemitenteDAO;
import cl.duoc.australpack.dao.RemitenteDAOJdbc;
import cl.duoc.australpack.repository.EnvioRepository;
import cl.duoc.australpack.repository.RemitenteRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EnvioDAO envioDAO = new EnvioDAOJdbc();
        RemitenteDAO remitenteDAO = new RemitenteDAOJdbc();
        EnvioRepository envioRepository = new EnvioRepository(envioDAO);
        RemitenteRepository remitenteRepository = new RemitenteRepository(remitenteDAO);

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/australpack/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("/cl/duoc/australpack/css/styles.css").toExternalForm());

        MainController controller = loader.getController();
        controller.inicializarRepositorios(envioRepository, remitenteRepository);

        stage.setTitle("AustralPack Logística");
        stage.setMinWidth(1120);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }
}
