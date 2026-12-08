package br.com.servicehub.model;

/**
 * Papel do usuário na plataforma. Gravado como texto (EnumType.STRING) na coluna users.role.
 */
public enum Papel {
    ADMIN,
    PROVIDER,
    CLIENT
}
