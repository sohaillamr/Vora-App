package com.vora.backend.ai.strategy;

public interface ProcessingStrategy<T, R> {
    R process(T input);
}