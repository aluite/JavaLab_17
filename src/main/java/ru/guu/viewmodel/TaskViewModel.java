package ru.guu.viewmodel;

import javafx.beans.Observable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import ru.guu.db.TaskDatabase;
import ru.guu.model.Task;

import java.sql.SQLException;

/**
 * ViewModel: хранит ПОЛНЫЙ список задач (all) отдельно от отображаемого (visible = FilteredList),
 * правило фильтра — в свойстве filter. Фильтр не меняет записи и базу данных.
 */
public class TaskViewModel {

    /** Режим фильтра. */
    public enum Filter {
        ALL("Все"), DONE("Выполненные"), NOT_DONE("Невыполненные");

        private final String label;

        Filter(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final TaskDatabase db;

    // extractor: изменение done сообщает списку об обновлении элемента, и FilteredList пересчитывает предикат
    private final ObservableList<Task> all =
            FXCollections.observableArrayList(task -> new Observable[]{task.doneProperty()});
    private final FilteredList<Task> visible = new FilteredList<>(all);
    private final ObjectProperty<Filter> filter = new SimpleObjectProperty<>(Filter.ALL);
    private final StringProperty message = new SimpleStringProperty("");

    public TaskViewModel(TaskDatabase db) {
        this.db = db;
        filter.addListener((obs, o, n) -> applyFilter());
        applyFilter();
        loadTasks();
    }

    private void applyFilter() {
        switch (filter.get()) {
            case DONE -> visible.setPredicate(Task::isDone);
            case NOT_DONE -> visible.setPredicate(t -> !t.isDone());
            default -> visible.setPredicate(t -> true);
        }
    }

    public void loadTasks() {
        try {
            all.setAll(db.findAll());
            message.set("");
        } catch (SQLException e) {
            message.set("Ошибка чтения базы: " + e.getMessage());
        }
    }

    /** Команда «добавить». Пустое название не принимается. Новая задача: done = false. */
    public void addTask(String title) {
        String t = title == null ? "" : title.trim();
        if (t.isEmpty()) {
            message.set("Введите название задачи");
            return;
        }
        try {
            all.add(db.add(t));
            message.set("");
        } catch (SQLException e) {
            message.set("Ошибка добавления: " + e.getMessage());
        }
    }

    /** Команда «удалить». Если ничего не выбрано — сообщение, ничего не удаляется. */
    public void deleteTask(Task task) {
        if (task == null) {
            message.set("Выберите задачу для удаления");
            return;
        }
        try {
            db.delete(task.getId());
            all.remove(task);
            message.set("");
        } catch (SQLException e) {
            message.set("Ошибка удаления: " + e.getMessage());
        }
    }

    /** Команда «переключить статус»: сначала UPDATE в базе, затем изменение модели. */
    public void toggleDone(Task task) {
        if (task == null) {
            return;
        }
        boolean newValue = !task.isDone();
        try {
            db.updateDone(task.getId(), newValue);
            task.setDone(newValue);
            message.set("");
        } catch (SQLException e) {
            message.set("Ошибка сохранения статуса: " + e.getMessage());
        }
    }

    public ObservableList<Task> getVisibleTasks() {
        return visible;
    }

    public ObjectProperty<Filter> filterProperty() {
        return filter;
    }

    public StringProperty messageProperty() {
        return message;
    }
}
