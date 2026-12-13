package com.designpatterns.behavioral.command;

/**
 * The receiver: a plain text buffer that knows how to insert and delete characters.
 * It knows nothing about commands or undo, which is the point of the pattern.
 */
public class TextEditor {

    private final StringBuilder content = new StringBuilder();

    /**
     * @return the current text
     */
    public String getContent() {
        return content.toString();
    }

    /**
     * Inserts text at a position.
     *
     * @param position index to insert at, 0 to length
     * @param text     text to insert
     * @throws IllegalArgumentException if the position is outside the buffer or the text is null
     */
    public void insert(int position, String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }
        if (position < 0 || position > content.length()) {
            throw new IllegalArgumentException(
                    "Position " + position + " is outside the buffer (0-" + content.length() + ")");
        }
        content.insert(position, text);
    }

    /**
     * Deletes text.
     *
     * @param position index to delete from
     * @param length   number of characters to delete
     * @return the text that was removed
     * @throws IllegalArgumentException if the range is outside the buffer
     */
    public String delete(int position, int length) {
        if (position < 0 || length < 0 || position + length > content.length()) {
            throw new IllegalArgumentException(
                    "Cannot delete " + length + " characters at " + position
                            + " from a buffer of length " + content.length());
        }
        String removed = content.substring(position, position + length);
        content.delete(position, position + length);
        return removed;
    }

    public int length() {
        return content.length();
    }
}
