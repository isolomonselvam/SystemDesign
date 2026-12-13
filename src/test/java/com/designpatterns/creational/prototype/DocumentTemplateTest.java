package com.designpatterns.creational.prototype;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Prototype pattern implementation.
 */
class DocumentTemplateTest {

    private DocumentTemplate template;

    @BeforeEach
    void setUp() {
        template = new DocumentTemplate("Invoice")
                .addSection("Header", "ACME Corp - Invoice")
                .addSection("Total", "Amount due: 0.00");
        template.putMetadata("locale", "en-IN");
        template.putMetadata("tax", "GST 18%");
    }

    @Test
    @DisplayName("Should create a copy with the same values")
    void testCopyKeepsValues() {
        DocumentTemplate copy = template.copy();

        assertNotSame(template, copy);
        assertEquals("Invoice", copy.getName());
        assertEquals(2, copy.getSectionCount());
        assertEquals("Header", copy.getSection(0).getHeading());
        assertEquals("ACME Corp - Invoice", copy.getSection(0).getContent());
        assertEquals("en-IN", copy.getMetadata("locale"));
        assertEquals("GST 18%", copy.getMetadata("tax"));
    }

    @Test
    @DisplayName("Should deep copy sections so edits stay in the copy")
    void testSectionsAreDeepCopied() {
        DocumentTemplate copy = template.copy();

        assertNotSame(template.getSection(0), copy.getSection(0));
        copy.getSection(0).setContent("ACME Corp - Invoice 2026-01");

        assertEquals("ACME Corp - Invoice", template.getSection(0).getContent());
        assertEquals("ACME Corp - Invoice 2026-01", copy.getSection(0).getContent());
    }

    @Test
    @DisplayName("Should keep section lists independent")
    void testSectionListsAreIndependent() {
        DocumentTemplate copy = template.copy();
        copy.addSection("Footer", "Thank you");

        assertEquals(2, template.getSectionCount());
        assertEquals(3, copy.getSectionCount());
    }

    @Test
    @DisplayName("Should deep copy metadata so edits stay in the copy")
    void testMetadataIsDeepCopied() {
        DocumentTemplate copy = template.copy();
        copy.putMetadata("customer", "Northwind");
        copy.putMetadata("tax", "GST 12%");

        assertNull(template.getMetadata("customer"));
        assertEquals("GST 18%", template.getMetadata("tax"));
        assertEquals("GST 12%", copy.getMetadata("tax"));
    }

    @Test
    @DisplayName("Should not let a renamed copy rename the original")
    void testRenameIsIsolated() {
        DocumentTemplate copy = template.copy();
        copy.setName("Invoice-2026-01");

        assertEquals("Invoice", template.getName());
        assertEquals("Invoice-2026-01", copy.getName());
    }

    @Test
    @DisplayName("Should reject a blank template name")
    void testBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new DocumentTemplate(" "));
        assertThrows(IllegalArgumentException.class, () -> new DocumentTemplate(null));
        assertThrows(IllegalArgumentException.class, () -> template.setName(""));
    }

    @Test
    @DisplayName("Should reject a blank section heading")
    void testBlankSectionHeading() {
        assertThrows(IllegalArgumentException.class, () -> template.addSection("", "content"));
        assertThrows(IllegalArgumentException.class, () -> new Section(null, "content"));
    }

    @Test
    @DisplayName("Should hand out independent copies from the registry")
    void testRegistryReturnsCopies() {
        TemplateRegistry registry = new TemplateRegistry();
        registry.register(template);

        DocumentTemplate first = registry.create("Invoice");
        DocumentTemplate second = registry.create("Invoice");

        assertNotSame(first, second);
        assertNotSame(template, first);

        first.getSection(1).setContent("Amount due: 12,500.00");
        assertEquals("Amount due: 0.00", second.getSection(1).getContent());
        assertEquals("Amount due: 0.00", template.getSection(1).getContent());
    }

    @Test
    @DisplayName("Should never hand out the stored prototype itself")
    void testRegistryDoesNotLeakPrototype() {
        TemplateRegistry registry = new TemplateRegistry();
        registry.register(template);

        DocumentTemplate copy = registry.create("Invoice");
        copy.addSection("Footer", "Thank you");

        assertEquals(2, registry.create("Invoice").getSectionCount());
        assertEquals(2, template.getSectionCount());
    }

    @Test
    @DisplayName("Should fail loudly for an unknown template name")
    void testUnknownTemplate() {
        TemplateRegistry registry = new TemplateRegistry();
        registry.register(template);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> registry.create("Missing Template"));
        assertTrue(error.getMessage().contains("Missing Template"));
    }

    @Test
    @DisplayName("Should track registered templates")
    void testRegistryBookkeeping() {
        TemplateRegistry registry = new TemplateRegistry();
        registry.register(template);
        registry.register(new DocumentTemplate("Offer Letter"));

        assertEquals(2, registry.size());
        assertTrue(registry.contains("Invoice"));
        assertTrue(registry.names().contains("Offer Letter"));

        registry.remove("Invoice");
        assertEquals(1, registry.size());
        assertFalse(registry.contains("Invoice"));
        assertThrows(IllegalArgumentException.class, () -> registry.create("Invoice"));
    }

    @Test
    @DisplayName("Should replace a template registered under the same name")
    void testRegistryReplacesSameName() {
        TemplateRegistry registry = new TemplateRegistry();
        registry.register(template);
        registry.register(new DocumentTemplate("Invoice").addSection("Only", "one section"));

        assertEquals(1, registry.size());
        assertEquals(1, registry.create("Invoice").getSectionCount());
    }

    @Test
    @DisplayName("Should reject a null prototype registration")
    void testNullRegistration() {
        TemplateRegistry registry = new TemplateRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.register(null));
    }
}
