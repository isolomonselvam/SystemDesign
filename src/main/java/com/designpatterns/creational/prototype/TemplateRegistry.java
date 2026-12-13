package com.designpatterns.creational.prototype;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Keeps a catalogue of pre-configured templates and hands out copies of them.
 * <p>
 * Clients never receive the stored template itself, only a copy, so one client's edits
 * cannot corrupt the catalogue for everyone else.
 */
public class TemplateRegistry {

    private final Map<String, DocumentTemplate> prototypes = new LinkedHashMap<>();

    /**
     * Registers a template under its name, replacing any previous one.
     *
     * @param template the template to use as the prototype
     */
    public void register(DocumentTemplate template) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        prototypes.put(template.getName(), template);
    }

    /**
     * Creates a copy of a registered template.
     *
     * @param name the registered template name
     * @return an independent copy
     * @throws IllegalArgumentException if no template is registered under that name
     */
    public DocumentTemplate create(String name) {
        DocumentTemplate prototype = prototypes.get(name);
        if (prototype == null) {
            throw new IllegalArgumentException("No template registered as: " + name);
        }
        return prototype.copy();
    }

    public boolean contains(String name) {
        return prototypes.containsKey(name);
    }

    public void remove(String name) {
        prototypes.remove(name);
    }

    /**
     * @return the registered template names, in registration order
     */
    public Collection<String> names() {
        return Collections.unmodifiableSet(prototypes.keySet());
    }

    public int size() {
        return prototypes.size();
    }
}
