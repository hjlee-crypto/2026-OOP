package com.fitness.domain.user;
public enum Sex {
    MALE("남성", 5), FEMALE("여성", -161);
    private final String label; private final int offset;
    Sex(String label, int offset) { this.label = label; this.offset = offset; }
    public int getOffset() { return offset; }
    @Override public String toString() { return label; }
}
