package ru.guu.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ru.guu.model.Task;
import ru.guu.viewmodel.TaskViewModel;

/** View: показывает состояние ViewModel и передаёт ему действия пользователя. SQL здесь нет. */
public class MainView extends BorderPane {

    private static final String DONE_STYLE = "-fx-text-fill: #1b8a2f; -fx-font-weight: bold;";
    private static final String NOT_DONE_STYLE = "-fx-text-fill: #c62828; -fx-font-weight: bold;";

    public MainView(TaskViewModel vm) {
        TextField input = new TextField();
        input.setPromptText("Название новой задачи");
        HBox.setHgrow(input, javafx.scene.layout.Priority.ALWAYS);
        Button addButton = new Button("Добавить");
        Button deleteButton = new Button("Удалить");

        ChoiceBox<TaskViewModel.Filter> filterBox =
                new ChoiceBox<>(FXCollections.observableArrayList(TaskViewModel.Filter.values()));
        filterBox.valueProperty().bindBidirectional(vm.filterProperty());   // при запуске — «Все»

        ListView<Task> list = new ListView<>(vm.getVisibleTasks());
        list.setCellFactory(lv -> new ListCell<>() {
            {
                // клик по непустой ячейке переключает done; пустые строки клик игнорируют
                setOnMouseClicked(e -> {
                    if (!isEmpty() && getItem() != null) {
                        vm.toggleDone(getItem());
                    }
                });
            }

            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setText(null);          // переиспользуемая пустая ячейка: сбрасываем текст и стиль
                    setStyle("");
                    return;
                }
                boolean done = task.isDone();
                setText((done ? "✔ " : "✘ ") + task.getTitle() + " — " + (done ? "выполнено" : "не выполнено"));
                setStyle(done ? DONE_STYLE : NOT_DONE_STYLE);
            }
        });

        Label messageLabel = new Label();
        messageLabel.textProperty().bind(vm.messageProperty());
        messageLabel.setStyle("-fx-text-fill: #c62828;");

        addButton.setOnAction(e -> {
            vm.addTask(input.getText());
            if (vm.messageProperty().get().isEmpty()) {
                input.clear();
            }
        });
        input.setOnAction(e -> addButton.fire());
        deleteButton.setOnAction(e -> vm.deleteTask(list.getSelectionModel().getSelectedItem()));

        HBox top = new HBox(8, input, addButton);
        HBox bottom = new HBox(8, new Label("Показать:"), filterBox, deleteButton);
        VBox south = new VBox(6, bottom, messageLabel);
        south.setPadding(new Insets(8, 0, 0, 0));

        setPadding(new Insets(10));
        setTop(top);
        setCenter(list);
        setBottom(south);
        BorderPane.setMargin(list, new Insets(8, 0, 0, 0));
    }
}
