package com.designpatterns.behavioral.command;

/**
 * A request turned into an object.
 * <p>
 * Because a command is an object, the invoker can store it, queue it, log it, and above all
 * reverse it: every command knows how to undo itself.
 */
public interface Command {

    /**
     * Performs the action.
     */
    void execute();

    /**
     * Reverses the action performed by {@link #execute()}.
     * Only valid after this command has been executed.
     */
    void undo();

    /**
     * @return a short description of the action, used for history and logging
     */
    String getDescription();
}
