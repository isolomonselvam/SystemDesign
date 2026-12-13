package com.designpatterns.creational.prototype;

/**
 * Demo class to demonstrate the Prototype pattern.
 * Shows a registry handing out independent copies of a pre-configured template.
 */
public class PrototypeDemo {

    public static void main(String[] args) {
        System.out.println("=== Prototype Pattern Demo ===\n");

        // Build one expensive, pre-configured template
        DocumentTemplate invoice = new DocumentTemplate("Invoice")
                .addSection("Header", "ACME Corp - Invoice")
                .addSection("Billing", "Customer details go here")
                .addSection("Total", "Amount due: 0.00");
        invoice.putMetadata("locale", "en-IN");
        invoice.putMetadata("tax", "GST 18%");

        TemplateRegistry registry = new TemplateRegistry();
        registry.register(invoice);
        registry.register(new DocumentTemplate("Offer Letter")
                .addSection("Header", "ACME Corp - Offer of Employment")
                .addSection("Terms", "Salary, notice period, start date"));

        System.out.println("📚 Registered templates: " + registry.names());

        // Hand out two copies and edit them independently
        DocumentTemplate january = registry.create("Invoice");
        january.setName("Invoice-2026-01");
        january.getSection(0).setContent("ACME Corp - Invoice 2026-01");
        january.getSection(2).setContent("Amount due: 12,500.00");
        january.putMetadata("customer", "Northwind");

        DocumentTemplate february = registry.create("Invoice");
        february.setName("Invoice-2026-02");
        february.getSection(2).setContent("Amount due: 3,400.00");
        february.putMetadata("customer", "Contoso");

        System.out.println("\n📄 Copy 1: " + january);
        january.getSections().forEach(section -> System.out.println("   " + section));

        System.out.println("\n📄 Copy 2: " + february);
        february.getSections().forEach(section -> System.out.println("   " + section));

        System.out.println("\n🔒 Original template is untouched: " + invoice);
        invoice.getSections().forEach(section -> System.out.println("   " + section));
        System.out.println("   metadata keys: " + invoice.getMetadata().keySet());

        System.out.println("\n✅ Copies are independent objects: "
                + (january != february)
                + ", sections deep-copied: "
                + (january.getSection(0) != invoice.getSection(0)));

        try {
            registry.create("Missing Template");
        } catch (IllegalArgumentException e) {
            System.out.println("\nExpected error: " + e.getMessage());
        }

        System.out.println("\n=== Prototype Pattern Demo Complete ===");
    }
}
