package com.designpatterns.structural.proxy;

/**
 * Protection proxy: checks the caller's role before touching the real subject.
 * A refused call never reaches the data source at all, so the check cannot be bypassed
 * by a client that ignores the result.
 */
public class AccessControlledDataSource implements DataSource {

    /**
     * The roles this proxy understands.
     */
    public enum Role {
        ADMIN, ANALYST
    }

    private final DataSource target;
    private final Role role;

    /**
     * @param target the real subject
     * @param role   the role of the caller this proxy speaks for
     */
    public AccessControlledDataSource(DataSource target, Role role) {
        if (target == null) {
            throw new IllegalArgumentException("Target cannot be null");
        }
        this.target = target;
        this.role = role == null ? Role.ANALYST : role;
    }

    @Override
    public String fetch(String key) {
        if (role != Role.ADMIN) {
            throw new SecurityException("Role " + role + " is not allowed to read " + key);
        }
        return target.fetch(key);
    }

    public Role getRole() {
        return role;
    }
}
