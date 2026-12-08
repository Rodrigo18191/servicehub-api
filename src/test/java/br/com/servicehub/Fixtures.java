package br.com.servicehub;

import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Servico;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.security.UsuarioAutenticado;

import java.math.BigDecimal;

/** Objetos prontos para os testes unitários (sem banco). */
public final class Fixtures {

    private Fixtures() {
    }

    public static Usuario usuario(Long id, Papel papel) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setFullName("Usuário " + id);
        u.setEmail("usuario" + id + "@teste.com");
        u.setPasswordHash("$2a$10$hash");
        u.setRole(papel);
        u.setActive(true);
        return u;
    }

    public static UsuarioAutenticado logado(Long id, Papel papel) {
        return new UsuarioAutenticado(id, "usuario" + id + "@teste.com", papel);
    }

    public static Servico servico(Long id, Usuario prestador, String preco) {
        Servico s = new Servico();
        s.setId(id);
        s.setTitle("Instalação elétrica");
        s.setPrice(new BigDecimal(preco));
        s.setCategory(CategoriaServico.ELETRICA);
        s.setProvider(prestador);
        s.setActive(true);
        return s;
    }

    public static OrdemServico ordem(Long id, Servico servico, Usuario cliente, StatusOrdem status) {
        OrdemServico o = new OrdemServico();
        o.setId(id);
        o.setService(servico);
        o.setClient(cliente);
        o.setStatus(status);
        o.setTotalPrice(servico.getPrice());
        return o;
    }
}
