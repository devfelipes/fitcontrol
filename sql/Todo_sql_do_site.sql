-- ALUNO

select * from aluno
 where nome_aluno ilike '%ana%' or cpf_aluno ilike '%ana%' or email_aluno ilike '%ana%'
 order by nome_aluno;

select * from aluno
 where cod_aluno = 1;

update aluno
 set nome_aluno = 'Ana Beatriz Santos', cpf_aluno = '123.456.789-01', dt_nasc_aluno = '1998-03-15',
     tel_aluno = '(71) 99123-4567', email_aluno = 'ana.santos@email.com'
 where cod_aluno = 1;

delete from aluno
 where cod_aluno = 99;


-- PROFESSOR

select * from professor
 where nome_professor ilike '%mar%' or cpf_professor ilike '%mar%' or tel_professor ilike '%mar%'
 order by nome_professor;

select * from professor
 where cod_professor = 1;

update professor
 set nome_professor = 'Marcos Pereira', cpf_professor = '901.111.111-01', tel_professor = '(71) 98111-0001'
 where cod_professor = 1;

delete from professor
 where cod_professor = 99;


-- PLANO

select * from plano
 order by valor_plano;


-- MATRICULA

select * from vw_matriculas_ativas
 where nome_aluno ilike '%%' or nome_plano ilike '%%'
 order by nome_aluno;

select m.cod_matricula, a.nome_aluno, a.tel_aluno, p.nome_plano, p.valor_plano,
       m.dt_inicio_matricula, m.dt_fim_matricula, m.status_matricula
 from matricula m
  inner join aluno a
   on a.cod_aluno = m.cod_aluno
  inner join plano p
   on p.cod_plano = m.cod_plano
 where (a.nome_aluno ilike '%%' or p.nome_plano ilike '%%')
 order by m.status_matricula desc, a.nome_aluno, m.dt_inicio_matricula desc;

select m.cod_matricula, a.nome_aluno, a.tel_aluno, p.nome_plano, p.valor_plano,
       m.dt_inicio_matricula, m.dt_fim_matricula, m.status_matricula
 from matricula m
  inner join aluno a
   on a.cod_aluno = m.cod_aluno
  inner join plano p
   on p.cod_plano = m.cod_plano
 where (a.nome_aluno ilike '%%' or p.nome_plano ilike '%%')
   and m.status_matricula = false
 order by m.status_matricula desc, a.nome_aluno, m.dt_inicio_matricula desc;

select coalesce(max(cod_matricula), 0) + 1
 from matricula;

update matricula
 set status_matricula = false
 where cod_matricula = 99;


-- EXERCICIO

select e.cod_exercicio, e.nome_exercicio, e.descricao_exercicio, g.nome_grupo
 from exercicio e
  inner join grupo_muscular g
   on g.cod_grupo = e.grupo_muscular
 order by g.nome_grupo, e.nome_exercicio;


-- TREINO

select t.*, a.nome_aluno, p.nome_professor, count(et.cod_exercicio) as qtd_exercicios
 from treino t
  inner join aluno a
   on a.cod_aluno = t.cod_aluno
  inner join professor p
   on p.cod_professor = t.cod_professor
  left join exercicio_treino et
   on et.cod_treino = t.cod_treino
 where a.nome_aluno ilike '%%' or p.nome_professor ilike '%%'
    or t.nome_treino ilike '%%' or t.objetivo_treino ilike '%%'
 group by t.cod_treino, a.nome_aluno, p.nome_professor
 order by a.nome_aluno, t.nome_treino;

select t.*, a.nome_aluno, p.nome_professor
 from treino t
  inner join aluno a
   on a.cod_aluno = t.cod_aluno
  inner join professor p
   on p.cod_professor = t.cod_professor
 where t.cod_treino = 1;

select coalesce(max(cod_treino), 0) + 1
 from treino;

update treino
 set cod_professor = 1, cod_aluno = 1, nome_treino = 'Treino A - Superiores',
     objetivo_treino = 'Hipertrofia', dt_criacao_treino = '2026-10-03'
 where cod_treino = 1;

delete from exercicio_treino
 where cod_treino = 99;

delete from treino
 where cod_treino = 99;


-- EXERCICIOS DO TREINO

select et.*, e.nome_exercicio, g.nome_grupo
 from exercicio_treino et
  inner join exercicio e
   on e.cod_exercicio = et.cod_exercicio
  inner join grupo_muscular g
   on g.cod_grupo = e.grupo_muscular
 where et.cod_treino = 1
 order by et.ordem_exercicio;

delete from exercicio_treino
 where cod_treino = 99
   and cod_exercicio = 99;


-- AVALIACOES

select av.*, a.nome_aluno, p.nome_professor,
       func_calcular_imc(av.cod_avaliacao) as imc
 from avaliacao_fisica av
  inner join aluno a
   on a.cod_aluno = av.cod_aluno
  inner join professor p
   on p.cod_professor = av.cod_professor
 where a.nome_aluno ilike '%ana%'
    or p.nome_professor ilike '%ana%'
 order by av.dt_avaliacao desc, a.nome_aluno;

select av.*, a.nome_aluno, p.nome_professor
 from avaliacao_fisica av
  inner join aluno a
   on a.cod_aluno = av.cod_aluno
  inner join professor p
   on p.cod_professor = av.cod_professor
 where av.cod_avaliacao = 1;

select coalesce(max(cod_avaliacao), 0) + 1 from avaliacao_fisica;

update avaliacao_fisica
 set cod_aluno = 1, cod_professor = 2, dt_avaliacao = '2026-11-30',
     peso_avaliacao = 70.00, altura_avaliacao = 1.70,
     percentual_gordura = 17.00, obs_avaliacao = 'Reavaliação'
 where cod_avaliacao = 99;

delete from avaliacao_fisica
 where cod_avaliacao = 99;


-- RELATORIOS

select p.nome_plano, count(m.cod_matricula) as qtd_alunos_ativos,
       sum(p.valor_plano) as receita_total
 from plano p
  inner join matricula m
   on m.cod_plano = p.cod_plano
 where m.status_matricula = true
 group by p.cod_plano, p.nome_plano
 having count(m.cod_matricula) >= 2
 order by qtd_alunos_ativos desc;

select pr.nome_professor, count(t.cod_treino) as qtd_treinos
 from professor pr
  inner join treino t
   on t.cod_professor = pr.cod_professor
 group by pr.cod_professor, pr.nome_professor
 having count(t.cod_treino) >= 3
 order by qtd_treinos desc;

select a.nome_aluno, p.nome_professor, av.dt_avaliacao, av.peso_avaliacao,
       av.altura_avaliacao, av.percentual_gordura,
       func_calcular_imc(av.cod_avaliacao) as imc
 from avaliacao_fisica av
  inner join aluno a
   on a.cod_aluno = av.cod_aluno
  inner join professor p
   on p.cod_professor = av.cod_professor
 order by imc desc;
