package com.designpatterns.structural.proxy;

/**
 * The service interface shared by the real subject and every proxy around it.
 * Clients depend on this and cannot tell a proxy from the real thing.
 */
public interface DataSource {

    /**
     * Reads a value by key.
     *
     * @param key the record key
     * @return the stored value
     */
    String fetch(String key);
}
