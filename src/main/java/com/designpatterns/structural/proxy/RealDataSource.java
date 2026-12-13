package com.designpatterns.structural.proxy;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The real subject: an expensive data source. In a real system every fetch would be a
 * network round trip; here it is an in-memory lookup plus a call counter, so the proxies
 * can be tested without a server.
 */
public class RealDataSource implements DataSource {

    private final Map<String, String> data = new LinkedHashMap<>();
    private int fetchCount = 0;

    /**
     * Seeds a value, as a database would already hold it.
     *
     * @param key   the record key
     * @param value the stored value
     */
    public void put(String key, String value) {
        data.put(key, value);
    }

    @Override
    public String fetch(String key) {
        fetchCount++;
        String value = data.get(key);
        return value != null ? value : "value-for-" + key;
    }

    /**
     * @return how many times the real source was actually hit. A proxy that works should keep this low.
     */
    public int getFetchCount() {
        return fetchCount;
    }
}
