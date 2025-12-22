package com.groupf.towerdefense.network;

public final class NoopCallback<T> implements NetworkCallback<T> {
    @Override
    public void onSuccess(T result) {
        // no-op
    }

    @Override
    public void onError(String message) {
        // no-op
    }
}
