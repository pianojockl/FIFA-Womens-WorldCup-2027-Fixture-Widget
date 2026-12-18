package org.pianojockl.worldcupbrazil2027;

final class Team {
    final String name;
    final String code;
    final String group;

    Team(String name, String code, String group) {
        this.name = name == null ? "" : name.trim();
        this.code = code == null ? "" : code.trim();
        this.group = group == null ? "" : group.trim();
    }
}
