package ru.guu.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/** Model: задача. Признак выполнения везде называется done (в БД: 0 — не выполнено, 1 — выполнено). */
public class Task {

    private final int id;
    private final String title;
    private final BooleanProperty done = new SimpleBooleanProperty();

    public Task(int id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done.set(done);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDone() {
        return done.get();
    }

    public void setDone(boolean value) {
        done.set(value);
    }

    public BooleanProperty doneProperty() {
        return done;
    }
}
