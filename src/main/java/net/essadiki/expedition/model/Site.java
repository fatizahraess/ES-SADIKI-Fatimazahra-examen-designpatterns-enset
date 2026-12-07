package net.essadiki.expedition.model;

import java.util.Objects;

public class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        this.code = Objects.requireNonNull(code);
        this.nom = nom;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Site)) {
            return false;
        }

        Site site = (Site) obj;
        return code.equals(site.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}