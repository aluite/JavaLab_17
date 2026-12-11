package ru.guu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.guu.db.TaskDatabase;
import ru.guu.view.MainView;
import ru.guu.viewmodel.TaskViewModel;

import java.sql.SQLException;

/** ЛЗ17. Todo-список: JavaFX + SQLite + MVVM. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws SQLException {
        TaskDatabase db = new TaskDatabase("tasks.db");     // файл создаётся рядом с проектом
        TaskViewModel viewModel = new TaskViewModel(db);

        stage.setTitle("Лабораторная 17: список задач");
        stage.setScene(new Scene(new MainView(viewModel), 520, 420));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
