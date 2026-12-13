package com.designpatterns.creational.prototype;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A document template that can be copied to start a new document.
 * <p>
 * The copy is deep: the section list, every {@link Section} in it, and the metadata map
 * are all recreated, so editing a copy never edits the template it came from.
 */
public class DocumentTemplate implements Prototype<DocumentTemplate> {

    private String name;
    private final List<Section> sections = new ArrayList<>();
    private final Map<String, String> metadata = new LinkedHashMap<>();

    public DocumentTemplate(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Template name cannot be blank");
        }
        this.name = name;
    }

    @Override
    public DocumentTemplate copy() {
        DocumentTemplate copy = new DocumentTemplate(this.name);
        for (Section section : this.sections) {
            copy.sections.add(section.copy());
        }
        copy.metadata.putAll(this.metadata);
        return copy;
    }

    /**
     * Adds a section to this template.
     *
     * @param heading the section heading
     * @param content the section body
     * @return this template, so sections can be added in a chain
     */
    public DocumentTemplate addSection(String heading, String content) {
        sections.add(new Section(heading, content));
        return this;
    }

    /**
     * @return the live list of sections. Callers editing a copy only ever touch that copy.
     */
    public List<Section> getSections() {
        return sections;
    }

    public Section getSection(int index) {
        return sections.get(index);
    }

    public int getSectionCount() {
        return sections.size();
    }

    public void putMetadata(String key, String value) {
        metadata.put(key, value);
    }

    public String getMetadata(String key) {
        return metadata.get(key);
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Template name cannot be blank");
        }
        this.name = name;
    }

    @Override
    public String toString() {
        return name + " (" + sections.size() + " sections, " + metadata.size() + " metadata keys)";
    }
}
