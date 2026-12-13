package com.designpatterns.behavioral.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Runs commands and keeps the history needed for undo and redo.
 * <p>
 * The invoker never looks inside a command: it only calls execute and undo, which is why new
 * commands can be added without touching this class.
 */
public class CommandInvoker {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final List<String> history = new ArrayList<>();

    /**
     * Executes a command and records it for undo.
     * Executing a new command clears the redo history, because the branch that could be redone no longer applies.
     *
     * @param command the command to run
     */
    public void execute(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        history.add(command.getDescription());
    }

    /**
     * Reverses the most recent command.
     *
     * @return true if something was undone, false if there was nothing to undo
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        history.add("undo " + command.getDescription());
        return true;
    }

    /**
     * Re-applies the most recently undone command.
     *
     * @return true if something was redone, false if there was nothing to redo
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        history.add("redo " + command.getDescription());
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public int getUndoDepth() {
        return undoStack.size();
    }

    public int getRedoDepth() {
        return redoStack.size();
    }

    /**
     * @return every action the invoker has run, undone or redone, oldest first
     */
    public List<String> getHistory() {
        return List.copyOf(history);
    }
}
