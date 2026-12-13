package com.designpatterns.behavioral.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Command pattern implementation.
 */
class CommandInvokerTest {

    private TextEditor editor;
    private CommandInvoker invoker;

    @BeforeEach
    void setUp() {
        editor = new TextEditor();
        invoker = new CommandInvoker();
    }

    @Test
    @DisplayName("Should apply an insert command")
    void testInsertExecute() {
        invoker.execute(new InsertTextCommand(editor, 0, "Hello"));

        assertEquals("Hello", editor.getContent());
    }

    @Test
    @DisplayName("Should undo an insert by removing exactly what was added")
    void testInsertUndo() {
        invoker.execute(new InsertTextCommand(editor, 0, "Hello"));
        invoker.execute(new InsertTextCommand(editor, 5, " world"));

        invoker.undo();

        assertEquals("Hello", editor.getContent());
    }

    @Test
    @DisplayName("Should restore deleted text at the same position")
    void testDeleteUndo() {
        invoker.execute(new InsertTextCommand(editor, 0, "Hello world"));

        DeleteTextCommand delete = new DeleteTextCommand(editor, 5, 6);
        invoker.execute(delete);
        assertEquals("Hello", editor.getContent());
        assertEquals(" world", delete.getDeletedText());

        invoker.undo();
        assertEquals("Hello world", editor.getContent());
    }

    @Test
    @DisplayName("Should undo several commands in reverse order")
    void testMultipleUndoOrder() {
        invoker.execute(new InsertTextCommand(editor, 0, "abc"));
        invoker.execute(new InsertTextCommand(editor, 3, "def"));
        invoker.execute(new InsertTextCommand(editor, 6, "ghi"));
        assertEquals("abcdefghi", editor.getContent());

        invoker.undo();
        assertEquals("abcdef", editor.getContent());
        invoker.undo();
        assertEquals("abc", editor.getContent());
        invoker.undo();
        assertEquals("", editor.getContent());
        assertFalse(invoker.canUndo());
    }

    @Test
    @DisplayName("Should redo an undone command")
    void testRedo() {
        invoker.execute(new InsertTextCommand(editor, 0, "Hello"));
        invoker.undo();
        assertEquals("", editor.getContent());

        assertTrue(invoker.redo());
        assertEquals("Hello", editor.getContent());
        assertFalse(invoker.canRedo());
    }

    @Test
    @DisplayName("Should redo several undone commands in order")
    void testMultipleRedo() {
        invoker.execute(new InsertTextCommand(editor, 0, "a"));
        invoker.execute(new InsertTextCommand(editor, 1, "b"));
        invoker.undo();
        invoker.undo();

        invoker.redo();
        assertEquals("a", editor.getContent());
        invoker.redo();
        assertEquals("ab", editor.getContent());
    }

    @Test
    @DisplayName("Should clear redo history when a new command runs")
    void testNewCommandClearsRedo() {
        invoker.execute(new InsertTextCommand(editor, 0, "a"));
        invoker.execute(new InsertTextCommand(editor, 1, "b"));
        invoker.undo();
        assertTrue(invoker.canRedo());

        invoker.execute(new InsertTextCommand(editor, 1, "c"));

        assertFalse(invoker.canRedo());
        assertEquals("ac", editor.getContent());
    }

    @Test
    @DisplayName("Should report nothing to undo or redo on an empty invoker")
    void testEmptyStacks() {
        assertFalse(invoker.canUndo());
        assertFalse(invoker.canRedo());
        assertFalse(invoker.undo());
        assertFalse(invoker.redo());
        assertEquals(0, invoker.getUndoDepth());
        assertEquals(0, invoker.getRedoDepth());
    }

    @Test
    @DisplayName("Should track stack depths across execute, undo and redo")
    void testStackDepths() {
        invoker.execute(new InsertTextCommand(editor, 0, "a"));
        invoker.execute(new InsertTextCommand(editor, 1, "b"));
        assertEquals(2, invoker.getUndoDepth());
        assertEquals(0, invoker.getRedoDepth());

        invoker.undo();
        assertEquals(1, invoker.getUndoDepth());
        assertEquals(1, invoker.getRedoDepth());

        invoker.redo();
        assertEquals(2, invoker.getUndoDepth());
        assertEquals(0, invoker.getRedoDepth());
    }

    @Test
    @DisplayName("Should record every action in the history")
    void testHistory() {
        invoker.execute(new InsertTextCommand(editor, 0, "a"));
        invoker.undo();
        invoker.redo();

        assertEquals(3, invoker.getHistory().size());
        assertTrue(invoker.getHistory().get(0).startsWith("insert"));
        assertTrue(invoker.getHistory().get(1).startsWith("undo"));
        assertTrue(invoker.getHistory().get(2).startsWith("redo"));
    }

    @Test
    @DisplayName("Should refuse to undo a command that was never executed")
    void testUndoWithoutExecute() {
        DeleteTextCommand delete = new DeleteTextCommand(editor, 0, 1);

        assertThrows(IllegalStateException.class, delete::undo);
    }

    @Test
    @DisplayName("Should reject invalid command arguments")
    void testInvalidCommandArguments() {
        assertThrows(IllegalArgumentException.class, () -> new InsertTextCommand(null, 0, "x"));
        assertThrows(IllegalArgumentException.class, () -> new InsertTextCommand(editor, 0, ""));
        assertThrows(IllegalArgumentException.class, () -> new InsertTextCommand(editor, 0, null));
        assertThrows(IllegalArgumentException.class, () -> new DeleteTextCommand(editor, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new DeleteTextCommand(null, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> invoker.execute(null));
    }

    @Test
    @DisplayName("Should reject an insert outside the buffer")
    void testInsertBounds() {
        editor.insert(0, "abc");

        assertThrows(IllegalArgumentException.class, () -> editor.insert(4, "x"));
        assertThrows(IllegalArgumentException.class, () -> editor.insert(-1, "x"));
    }

    @Test
    @DisplayName("Should reject a delete outside the buffer")
    void testDeleteBounds() {
        editor.insert(0, "abc");

        assertThrows(IllegalArgumentException.class, () -> editor.delete(1, 3));
        assertThrows(IllegalArgumentException.class, () -> editor.delete(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> editor.delete(0, -1));
    }
}
