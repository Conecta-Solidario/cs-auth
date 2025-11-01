package br.edu.faculdade.cs.auth.controller;

import br.edu.faculdade.cs.auth.entity.Usuario;
import br.edu.faculdade.cs.auth.service.UsuarioService;
import br.edu.faculdade.cs.auth.api.UsuariosApi;
import br.edu.faculdade.cs.auth.model.UsuarioRequest;
import br.edu.faculdade.cs.auth.model.UsuarioResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UsuarioController implements UsuariosApi {

    private final UsuarioService usuarioService;

    @Override
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        log.info("Listando todos os usuários");
        List<UsuarioResponse> usuarios = usuarioService.listarTodos().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(usuarios);
    }

    @Override
    public ResponseEntity<UsuarioResponse> buscarUsuarioPorId(Long id) {
        log.info("Buscando usuário com ID: {}", id);
        return usuarioService.buscarPorId(id)
                .map(usuario -> ResponseEntity.ok(toResponse(usuario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<UsuarioResponse> criarUsuario(UsuarioRequest usuarioRequest) {
        log.info("Criando novo usuário com email: {}", usuarioRequest.getEmail());
        try {
            Usuario usuario = toEntity(usuarioRequest);
            Usuario usuarioCriado = usuarioService.criar(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(usuarioCriado));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Email já cadastrado")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Override
    public ResponseEntity<UsuarioResponse> atualizarUsuario(Long id, UsuarioRequest usuarioRequest) {
        log.info("Atualizando usuário com ID: {}", id);
        try {
            Usuario usuario = toEntity(usuarioRequest);
            Usuario usuarioAtualizado = usuarioService.atualizar(id, usuario);
            return ResponseEntity.ok(toResponse(usuarioAtualizado));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("não encontrado")) {
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage().contains("Email já cadastrado")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Override
    public ResponseEntity<Void> removerUsuario(Long id) {
        log.info("Removendo usuário com ID: {}", id);
        try {
            usuarioService.remover(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private Usuario toEntity(UsuarioRequest request) {
        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(request.getSenha());
        usuario.setTipo(Usuario.TipoUsuario.valueOf(request.getTipo().getValue()));
        usuario.setTelefone(request.getTelefone());
        usuario.setEndereco(request.getEndereco());
        return usuario;
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        UsuarioResponse response = new UsuarioResponse();
        response.setId(usuario.getId());
        response.setNome(usuario.getNome());
        response.setEmail(usuario.getEmail());
        response.setTipo(br.edu.faculdade.cs.auth.model.TipoUsuario.fromValue(usuario.getTipo().toString()));
        response.setTelefone(usuario.getTelefone());
        response.setEndereco(usuario.getEndereco());
        response.setAtivo(usuario.getAtivo());
        return response;
    }
}
