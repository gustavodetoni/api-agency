package com.gustavo.challenge.application.shared;

@FunctionalInterface
public interface UseCase<I, O> {
    O execute(I input);
}
