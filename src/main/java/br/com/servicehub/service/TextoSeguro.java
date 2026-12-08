package br.com.servicehub.service;

import org.springframework.web.util.HtmlUtils;

/**
 * Sanitização de texto livre (description, notes, comment, bio) antes de gravar:
 * escapa &lt; &gt; &amp; e aspas, para o texto nunca virar HTML/script num front-end.
 * Com "UTF-8", acentos (ç, ã...) continuam como estão.
 */
public final class TextoSeguro {

    private TextoSeguro() {
    }

    /** Remove espaços das pontas, devolve null para vazio e escapa HTML. */
    public static String limpar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return HtmlUtils.htmlEscape(texto.trim(), "UTF-8");
    }
}
