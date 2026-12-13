package com.designpatterns.behavioral.command;

/**
 * Deletes a range of text. The removed text is captured on execute so undo can put it back
 * at the same position, character for character.
 */
public class DeleteTextCommand implements Command {

    private final TextEditor editor;
    private final int position;
    private final int length;
    private String deletedText;

    public DeleteTextCommand(TextEditor editor, int position, int length) {
        if (editor == null) {
            throw new IllegalArgumentException("Editor cannot be null");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive: " + length);
        }
        this.editor = editor;
        this.position = position;
        this.length = length;
    }

    @Override
    public void execute() {
        deletedText = editor.delete(position, length);
    }

    @Override
    public void undo() {
        if (deletedText == null) {
            throw new IllegalStateException("Cannot undo a command that was never executed");
        }
        editor.insert(position, deletedText);
    }

    @Override
    public String getDescription() {
        return "delete " + length + " chars at " + position;
    }

    /**
     * @return the text removed by the last execute, or null if it has not run yet
     */
    public String getDeletedText() {
        return deletedText;
    }
}
