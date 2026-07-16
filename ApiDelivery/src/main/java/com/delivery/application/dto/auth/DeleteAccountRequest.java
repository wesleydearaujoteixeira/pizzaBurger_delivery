package com.delivery.application.dto.auth;

/** Senha atual: exigida apenas para contas locais (e-mail/senha). */
public record DeleteAccountRequest(String password) {}
