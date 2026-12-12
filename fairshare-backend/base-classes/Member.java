package com.fairshare.prototype;

import java.util.Objects;
import java.util.UUID;

/**
 * Prototype of a household member with a stable identifier.
 */
public class Member {
    private String id;
    private String name;
    private String email;

    public Member(String name, String email) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Member member = (Member) other;
        return Objects.equals(id, member.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Member{name='" + name + "'}";
    }
}
