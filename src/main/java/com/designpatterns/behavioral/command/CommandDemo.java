package com.designpatterns.behavioral.command;

/**
 * Demo class to demonstrate the Command pattern.
 * Every edit is an object, so the editor can undo and redo it.
 */
public class CommandDemo {

    public static void main(String[] args) {
        System.out.println("=== Command Pattern Demo ===\n");

        TextEditor editor = new TextEditor();
        CommandInvoker invoker = new CommandInvoker();

        System.out.println("Empty buffer: \"" + editor.getContent() + "\"");

        invoker.execute(new InsertTextCommand(editor, 0, "Hello"));
        System.out.println("After insert \"Hello\": \"" + editor.getContent() + "\"");

        invoker.execute(new InsertTextCommand(editor, 5, ", world"));
        System.out.println("After insert \", world\": \"" + editor.getContent() + "\"");

        invoker.execute(new DeleteTextCommand(editor, 5, 2));
        System.out.println("After delete 2 chars at 5: \"" + editor.getContent() + "\"");

        System.out.println("\n↩️  Undo the delete:");
        invoker.undo();
        System.out.println("   \"" + editor.getContent() + "\"");

        System.out.println("↩️  Undo the second insert:");
        invoker.undo();
        System.out.println("   \"" + editor.getContent() + "\"");

        System.out.println("↪️  Redo the second insert:");
        invoker.redo();
        System.out.println("   \"" + editor.getContent() + "\"");

        System.out.println("↪️  Redo the delete:");
        invoker.redo();
        System.out.println("   \"" + editor.getContent() + "\"");

        System.out.println("\n✏️  New edit clears the redo history:");
        invoker.execute(new InsertTextCommand(editor, editor.length(), "!"));
        System.out.println("   \"" + editor.getContent() + "\"");
        System.out.println("   canRedo after a new command: " + invoker.canRedo());

        System.out.println("\n📜 History:");
        invoker.getHistory().forEach(entry -> System.out.println("   " + entry));

        System.out.println("\n⌨️  Undo everything:");
        while (invoker.canUndo()) {
            invoker.undo();
        }
        System.out.println("   \"" + editor.getContent() + "\" (empty again: " + (editor.length() == 0) + ")");

        System.out.println("\n=== Command Pattern Demo Complete ===");
    }
}
