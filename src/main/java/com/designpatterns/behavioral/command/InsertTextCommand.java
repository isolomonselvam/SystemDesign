package com.designpatterns.behavioral.command;

/**
 * Inserts text at a position. Undo deletes exactly the characters that were inserted.
 */
public class InsertTextCommand implements Command {

    private final TextEditor editor;
    private final int position;
    private final String text;

    public InsertTextCommand(TextEditor editor, int position, String text) {
        if (editor == null) {
            throw new IllegalArgumentException("Editor cannot be null");
        }
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }
        this.editor = editor;
        this.position = position;
        this.text = text;
    }

    @Override
    public void execute() {
        editor.insert(position, text);
    }

    @Override
    public void undo() {
        editor.delete(position, text.length());
    }

    @Override
    public String getDescription() {
        return "insert \"" + text + "\" at " + position;
    }
}
