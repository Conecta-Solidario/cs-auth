package br.edu.faculdade.cs.auth.service;

import br.edu.faculdade.cs.auth.entity.Usuario;
import br.edu.faculdade.cs.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario criar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("Email já cadastrado");
        }
        if (usuario.getAtivo() == null) {
            usuario.setAtivo(true);
        }
        return usuarioRepository.save(usuario);
    }

    public Usuario atualizar(Long id, Usuario usuarioAtualizado) {
        return usuarioRepository.findById(id)
                .map(usuario -> {
                    // Verificar se o email já existe em outro usuário
                    if (!usuario.getEmail().equals(usuarioAtualizado.getEmail()) 
                        && usuarioRepository.existsByEmail(usuarioAtualizado.getEmail())) {
                        throw new RuntimeException("Email já cadastrado");
                    }
                    usuario.setNome(usuarioAtualizado.getNome());
                    usuario.setEmail(usuarioAtualizado.getEmail());
                    usuario.setSenha(usuarioAtualizado.getSenha());
                    usuario.setTipo(usuarioAtualizado.getTipo());
                    usuario.setTelefone(usuarioAtualizado.getTelefone());
                    usuario.setEndereco(usuarioAtualizado.getEndereco());
                    if (usuarioAtualizado.getAtivo() != null) {
                        usuario.setAtivo(usuarioAtualizado.getAtivo());
                    }
                    return usuarioRepository.save(usuario);
                })
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public void remover(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado");
        }
        usuarioRepository.deleteById(id);
    }
}
