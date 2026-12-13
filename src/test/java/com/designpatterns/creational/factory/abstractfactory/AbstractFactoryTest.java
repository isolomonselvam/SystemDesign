package com.designpatterns.creational.factory.abstractfactory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Abstract Factory pattern implementation.
 * The guarantee under test is that one factory produces a consistent family of components.
 */
class AbstractFactoryTest {

    @Test
    @DisplayName("Should create a consistent Windows family")
    void testWindowsFamily() {
        UIFactory factory = new WindowsUIFactory();

        Button button = factory.createButton();
        TextField textField = factory.createTextField();
        Checkbox checkbox = factory.createCheckbox();

        assertEquals("Windows", button.getStyle());
        assertEquals("Windows", textField.getStyle());
        assertEquals("Windows", checkbox.getStyle());
    }

    @Test
    @DisplayName("Should create a consistent Mac family")
    void testMacFamily() {
        UIFactory factory = new MacUIFactory();

        Button button = factory.createButton();
        TextField textField = factory.createTextField();
        Checkbox checkbox = factory.createCheckbox();

        assertEquals("Mac", button.getStyle());
        assertEquals("Mac", textField.getStyle());
        assertEquals("Mac", checkbox.getStyle());
    }

    @Test
    @DisplayName("Should never mix components from two families")
    void testFamiliesDoNotMix() {
        UIFactory windows = new WindowsUIFactory();
        UIFactory mac = new MacUIFactory();

        assertEquals("Windows", windows.createButton().getStyle());
        assertEquals("Mac", mac.createButton().getStyle());
        assertNotEquals(windows.createTextField().getStyle(), mac.createTextField().getStyle());
    }

    @Test
    @DisplayName("Should create independent component instances")
    void testComponentsAreNewInstances() {
        UIFactory factory = new WindowsUIFactory();

        assertNotSame(factory.createButton(), factory.createButton());
        assertNotSame(factory.createTextField(), factory.createTextField());
        assertNotSame(factory.createCheckbox(), factory.createCheckbox());
    }

    @Test
    @DisplayName("Should hold text in a text field")
    void testTextFieldState() {
        TextField field = new WindowsUIFactory().createTextField();
        assertEquals("", field.getText());

        field.setText("hello");
        assertEquals("hello", field.getText());
    }

    @Test
    @DisplayName("Should track checkbox state")
    void testCheckboxState() {
        Checkbox checkbox = new MacUIFactory().createCheckbox();
        assertFalse(checkbox.isChecked());

        checkbox.setChecked(true);
        assertTrue(checkbox.isChecked());
        checkbox.setChecked(false);
        assertFalse(checkbox.isChecked());
    }

    @Test
    @DisplayName("Should render and interact without errors in either family")
    void testComponentsAreUsable() {
        for (UIFactory factory : new UIFactory[]{new WindowsUIFactory(), new MacUIFactory()}) {
            Button button = factory.createButton();
            TextField field = factory.createTextField();
            Checkbox checkbox = factory.createCheckbox();

            assertDoesNotThrow(() -> {
                button.render();
                button.onClick();
                field.render();
                field.setText("typed");
                checkbox.render();
                checkbox.setChecked(true);
            });
            assertEquals("typed", field.getText());
            assertTrue(checkbox.isChecked());
        }
    }

    @Test
    @DisplayName("Should keep one family's state separate from another's")
    void testFamilyStateIsolation() {
        TextField windowsField = new WindowsUIFactory().createTextField();
        TextField macField = new MacUIFactory().createTextField();

        windowsField.setText("windows text");

        assertEquals("windows text", windowsField.getText());
        assertEquals("", macField.getText());
    }
}
