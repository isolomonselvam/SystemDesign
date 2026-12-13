package com.designpatterns.creational.prototype;

/**
 * A mutable block of content inside a document template.
 * This class is deliberately mutable so the Prototype tests can prove that
 * {@link DocumentTemplate#copy()} deep-copies nested objects instead of sharing them.
 */
public class Section {

    private String heading;
    private String content;

    public Section(String heading, String content) {
        if (heading == null || heading.isBlank()) {
            throw new IllegalArgumentException("Section heading cannot be blank");
        }
        this.heading = heading;
        this.content = content == null ? "" : content;
    }

    /**
     * Creates an independent copy of this section.
     *
     * @return a new section with the same heading and content
     */
    public Section copy() {
        return new Section(heading, content);
    }

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        if (heading == null || heading.isBlank()) {
            throw new IllegalArgumentException("Section heading cannot be blank");
        }
        this.heading = heading;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content == null ? "" : content;
    }

    @Override
    public String toString() {
        return heading + ": " + content;
    }
}
