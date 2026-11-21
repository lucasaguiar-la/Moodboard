package com.moodboard.app.security;

import com.moodboard.app.exception.ApiException;

/** Garante que o usuário autenticado (token) só acesse os próprios dados. */
public final class AccessGuard {

    private AccessGuard() {
    }

    public static void requireSelf(int requestedUserId, int authUserId) {
        if (requestedUserId != authUserId) {
            throw ApiException.forbidden("Acesso negado.");
        }
    }
}
