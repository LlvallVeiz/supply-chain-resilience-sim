package com.llvallveiz.supplychain.model;
import java.util.Objects;
/** Immutable identity of one network node. */
public record SupplyNode(String name, NodeType type, int index) {
    public SupplyNode { Objects.requireNonNull(name); Objects.requireNonNull(type);
        if (index < 0) throw new IllegalArgumentException("index must be >= 0"); }
}
