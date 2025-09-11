package com.gustavo.challenge.application.shared;

@FunctionalInterface
public interface UseCase<Input, Output> {
    Output execute(Input input);
}
