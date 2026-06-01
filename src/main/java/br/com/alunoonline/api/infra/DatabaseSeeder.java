package br.com.alunoonline.api.infra;

import br.com.alunoonline.api.enums.MatriculaStatusEnum;
import br.com.alunoonline.api.model.Aluno;
import br.com.alunoonline.api.model.Disciplina;
import br.com.alunoonline.api.model.MatriculaAluno;
import br.com.alunoonline.api.model.Professor;
import br.com.alunoonline.api.model.Usuario;
import br.com.alunoonline.api.repository.AlunoRepository;
import br.com.alunoonline.api.repository.DisciplinaRepository;
import br.com.alunoonline.api.repository.MatriculaAlunoRepository;
import br.com.alunoonline.api.repository.ProfessorRepository;
import br.com.alunoonline.api.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Popula o banco com até 5 registros de cada model para testes.
 * Só insere quando o banco está vazio, portanto é seguro reiniciar a aplicação.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaAlunoRepository matriculaAlunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeeder(ProfessorRepository professorRepository,
                          AlunoRepository alunoRepository,
                          DisciplinaRepository disciplinaRepository,
                          MatriculaAlunoRepository matriculaAlunoRepository,
                          UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaAlunoRepository = matriculaAlunoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (alunoRepository.count() > 0) {
            log.info("Seeder: banco já possui dados, pulando a carga inicial.");
            return;
        }

        log.info("Seeder: banco vazio, inserindo dados de teste...");

        // ===== Usuários (senha = "123456" para todos) =====
        usuarioRepository.saveAll(List.of(
                new Usuario("roberto", passwordEncoder.encode("123456")),
                new Usuario("maria", passwordEncoder.encode("123456")),
                new Usuario("joao", passwordEncoder.encode("123456")),
                new Usuario("ana", passwordEncoder.encode("123456")),
                new Usuario("lucas", passwordEncoder.encode("123456"))
        ));

        // ===== Professores =====
        List<Professor> professores = professorRepository.saveAll(List.of(
                novoProfessor("Carlos Pereira", "carlos@email.com", "111.111.111-11"),
                novoProfessor("Fernanda Souza", "fernanda@email.com", "222.222.222-22"),
                novoProfessor("Ricardo Alves", "ricardo@email.com", "333.333.333-33"),
                novoProfessor("Patrícia Lima", "patricia@email.com", "444.444.444-44"),
                novoProfessor("Marcos Dias", "marcos@email.com", "555.555.555-55")
        ));

        // ===== Alunos =====
        List<Aluno> alunos = alunoRepository.saveAll(List.of(
                novoAluno("Maria Silva", "maria.aluna@email.com", "123.456.789-01"),
                novoAluno("João Santos", "joao.aluno@email.com", "123.456.789-02"),
                novoAluno("Ana Costa", "ana.aluna@email.com", "123.456.789-03"),
                novoAluno("Lucas Oliveira", "lucas.aluno@email.com", "123.456.789-04"),
                novoAluno("Beatriz Rocha", "beatriz.aluna@email.com", "123.456.789-05")
        ));

        // ===== Disciplinas (cada uma com um professor) =====
        List<Disciplina> disciplinas = disciplinaRepository.saveAll(List.of(
                novaDisciplina("Programação IV", professores.get(0)),
                novaDisciplina("Banco de Dados", professores.get(1)),
                novaDisciplina("Estrutura de Dados", professores.get(2)),
                novaDisciplina("Engenharia de Software", professores.get(3)),
                novaDisciplina("Redes de Computadores", professores.get(4))
        ));

        // ===== Matrículas (vinculam aluno + disciplina) =====
        matriculaAlunoRepository.saveAll(List.of(
                novaMatricula(alunos.get(0), disciplinas.get(0), 8.0, 7.5, MatriculaStatusEnum.APROVADO),
                novaMatricula(alunos.get(1), disciplinas.get(1), 5.0, 4.0, MatriculaStatusEnum.REPROVADO),
                novaMatricula(alunos.get(2), disciplinas.get(2), null, null, MatriculaStatusEnum.MATRICULADO),
                novaMatricula(alunos.get(3), disciplinas.get(3), 9.0, 6.0, MatriculaStatusEnum.APROVADO),
                novaMatricula(alunos.get(4), disciplinas.get(0), null, null, MatriculaStatusEnum.TRANCADO)
        ));

        log.info("Seeder: carga inicial concluída (5 de cada model).");
    }

    private Professor novoProfessor(String nome, String email, String cpf) {
        Professor p = new Professor();
        p.setNomeProfessor(nome);
        p.setEmail(email);
        p.setCpf(cpf);
        return p;
    }

    private Aluno novoAluno(String nome, String email, String cpf) {
        Aluno a = new Aluno();
        a.setNomeCompleto(nome);
        a.setEmail(email);
        a.setCpf(cpf);
        return a;
    }

    private Disciplina novaDisciplina(String nome, Professor professor) {
        Disciplina d = new Disciplina();
        d.setNomeDisciplina(nome);
        d.setProfessor(professor);
        return d;
    }

    private MatriculaAluno novaMatricula(Aluno aluno, Disciplina disciplina,
                                         Double nota1, Double nota2, MatriculaStatusEnum status) {
        MatriculaAluno m = new MatriculaAluno();
        m.setAluno(aluno);
        m.setDisciplina(disciplina);
        m.setNota1(nota1);
        m.setNota2(nota2);
        m.setStatus(status);
        return m;
    }
}
