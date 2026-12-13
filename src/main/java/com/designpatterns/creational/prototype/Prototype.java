package com.designpatterns.creational.prototype;

/**
 * Contract for objects that can copy themselves.
 * Copying must be independent: changing the copy must never change the original.
 *
 * @param <T> the concrete type returned by the copy
 */
public interface Prototype<T> {

    /**
     * Creates an independent copy of this object.
     *
     * @return a new instance with the same state, sharing no mutable structure with this one
     */
    T copy();
}
