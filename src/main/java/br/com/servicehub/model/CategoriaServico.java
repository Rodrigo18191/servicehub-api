package br.com.servicehub.model;

/**
 * Categorias aceitas para um serviço. Mesmo conjunto do CHECK chk_services_category (migração V2).
 * Nova categoria exige uma nova migração.
 */
public enum CategoriaServico {
    LIMPEZA,
    DIARISTA,
    ENCANAMENTO,
    ELETRICA,
    JARDINAGEM,
    PINTURA,
    MARCENARIA,
    PEDREIRO,
    DEDETIZACAO,
    AR_CONDICIONADO,
    CHAVEIRO,
    MONTAGEM_MOVEIS,
    MUDANCA,
    SUPORTE_TECNICO,
    MANUTENCAO_COMPUTADORES,
    DESENVOLVIMENTO_SOFTWARE,
    REDES_E_INFRAESTRUTURA,
    SEGURANCA_DIGITAL,
    RECUPERACAO_DE_DADOS,
    CONSULTORIA_TI,
    OUTROS
}
