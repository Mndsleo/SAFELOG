package com.safelog.service;

import com.safelog.model.Area;
import com.safelog.model.Departamento;
import com.safelog.model.Usuario;
import com.safelog.repository.AreaRepository;
import com.safelog.repository.DepartamentoRepository;
import com.safelog.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminUsuarioService {

    private static final Logger log = LoggerFactory.getLogger(AdminUsuarioService.class);

    private final UsuarioRepository usuarioRepository;
    private final AreaRepository areaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUsuarioService(UsuarioRepository usuarioRepository,
                               AreaRepository areaRepository,
                               DepartamentoRepository departamentoRepository,
                               PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.areaRepository = areaRepository;
        this.departamentoRepository = departamentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    public List<Area> listarAreasAtivas() {
        return areaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public List<Departamento> listarDepartamentosAtivos() {
        return departamentoRepository.findByAtivoTrueOrderByNomeAsc();
    }

    public List<Usuario> listarGestoresAtivos() {
        return usuarioRepository.findByRoleAndAtivoTrueOrderByUsernameAsc("GESTOR");
    }

    @Transactional
    public Usuario criar(String username,
                         String email,
                         String senha,
                         String role,
                         boolean ativo,
                         Long areaId,
                         Long departamentoId,
                         Long gestorVinculadoId,
                         Usuario adminLogado) {

        username = normalizarUsername(username);
        email = normalizarEmail(email);
        role = normalizarRole(role);

        if (username.isBlank()) {
            throw new IllegalArgumentException("Username é obrigatório.");
        }
        if (email.isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório.");
        }
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha é obrigatória.");
        }

        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username já cadastrado.");
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        usuario.setRole(role);
        usuario.setAtivo(ativo);

        aplicarVinculos(usuario, role, areaId, departamentoId, gestorVinculadoId);

        Usuario salvo = usuarioRepository.save(usuario);

        log.info("Admin [{}] criou usuário [{}] com role [{}]",
                adminLogado != null ? adminLogado.getUsername() : "desconhecido",
                salvo.getUsername(),
                salvo.getRole());

        return salvo;
    }

    @Transactional
    public Usuario atualizar(Long id,
                             String username,
                             String email,
                             String senha,
                             String role,
                             boolean ativo,
                             Long areaId,
                             Long departamentoId,
                             Long gestorVinculadoId) {

        Usuario usuario = buscarPorId(id);

        username = normalizarUsername(username);
        email = normalizarEmail(email);
        role = normalizarRole(role);

        if (username.isBlank()) {
            throw new IllegalArgumentException("Username é obrigatório.");
        }
        if (email.isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório.");
        }

        if (!usuario.getUsername().equalsIgnoreCase(username) && usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username já cadastrado.");
        }

        if (!usuario.getEmail().equalsIgnoreCase(email) && usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setRole(role);
        usuario.setAtivo(ativo);

        if (senha != null && !senha.isBlank()) {
            usuario.setSenhaHash(passwordEncoder.encode(senha));
        }

        aplicarVinculos(usuario, role, areaId, departamentoId, gestorVinculadoId);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void desativar(Long id) {
        Usuario u = buscarPorId(id);
        u.setAtivo(false);
        usuarioRepository.save(u);
    }

    @Transactional
    public void reativar(Long id) {
        Usuario u = buscarPorId(id);
        u.setAtivo(true);
        usuarioRepository.save(u);
    }

    private void aplicarVinculos(Usuario usuario,
                                 String role,
                                 Long areaId,
                                 Long departamentoId,
                                 Long gestorVinculadoId) {

        Area area = null;
        Departamento departamento = null;
        Usuario gestor = null;

        if ("GESTOR".equals(role)) {
            if (areaId == null) {
                throw new IllegalArgumentException("Gestor deve ter uma área.");
            }

            area = areaRepository.findById(areaId)
                    .orElseThrow(() -> new IllegalArgumentException("Área não encontrada."));

            if (departamentoId != null) {
                departamento = departamentoRepository.findById(departamentoId)
                        .orElseThrow(() -> new IllegalArgumentException("Departamento não encontrado."));

                if (departamento.getArea() != null
                        && !departamento.getArea().getId().equals(area.getId())) {
                    throw new IllegalArgumentException("O departamento selecionado não pertence à área informada.");
                }
            }

            usuario.setArea(area);
            usuario.setDepartamento(departamento);
            usuario.setGestorVinculado(null);
            return;
        }

        if ("FUNCIONARIO".equals(role)) {
            if (gestorVinculadoId == null) {
                throw new IllegalArgumentException("Funcionário deve ter um gestor vinculado.");
            }

            gestor = usuarioRepository.findById(gestorVinculadoId)
                    .orElseThrow(() -> new IllegalArgumentException("Gestor não encontrado."));

            if (!"GESTOR".equalsIgnoreCase(gestor.getRole())) {
                throw new IllegalArgumentException("O usuário selecionado não é um gestor.");
            }

            if (gestor.getArea() == null) {
                throw new IllegalArgumentException("O gestor selecionado não possui área vinculada.");
            }

            area = gestor.getArea();

            usuario.setArea(area);
            usuario.setDepartamento(null);
            usuario.setGestorVinculado(gestor);
            return;
        }

        usuario.setArea(null);
        usuario.setDepartamento(null);
        usuario.setGestorVinculado(null);
    }

    private String normalizarUsername(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarEmail(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizarRole(String valor) {
        String role = valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);

        if (!role.equals("ADMIN") && !role.equals("GESTOR") && !role.equals("FUNCIONARIO")) {
            throw new IllegalArgumentException("Role inválida.");
        }

        return role;
    }
}